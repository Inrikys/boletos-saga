package com.example.demo.liquidacao.consumer;

import com.example.demo.liquidacao.producer.LiquidacaoProducer;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.UUID;

@Component
public class ReconciliacaoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReconciliacaoConsumer.class);

    private final LiquidacaoProducer producer;
    private final RestClient wireMockRestClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String dltTopic;

    public ReconciliacaoConsumer(
            LiquidacaoProducer producer,
            RestClient wireMockRestClient,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.reconciliacao-pendente:saga.reconciliacao}") String topic
    ) {
        this.producer = producer;
        this.wireMockRestClient = wireMockRestClient;
        this.kafkaTemplate = kafkaTemplate;
        this.dltTopic = topic + ".dlt";
    }

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 2.0),
            include = {HttpServerErrorException.class, ResourceAccessException.class}
    )
    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.reconciliacao-pendente}"
    )
    public void reconciliar(String payload, Acknowledgment ack) {
        SagaEvento sagaEvento;
        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
        } catch (EventoDesserializacaoException | IllegalArgumentException e) {
            log.error("Poison pill detectada na reconciliação. Enviando para DLT={}: {}", dltTopic, e.getMessage());
            kafkaTemplate.send(dltTopic, payload);
            ack.acknowledge();
            return;
        }

        try {
            LiquidacaoStatusResponse response = wireMockRestClient.get()
                    .uri("/liquidacoes/{sagaId}", sagaEvento.sagaId())
                    .retrieve()
                    .body(LiquidacaoStatusResponse.class);

            String status = response != null ? response.status() : null;

            if ("LIQUIDADO".equalsIgnoreCase(status)) {
                log.info("Reconciliação confirmou liquidação para sagaId={}.", sagaEvento.sagaId());
                SagaEvento eventoLiquidado = SagaEventoFactory.criarEventoBoletoLiquidadoConfirmadoReconciliacao(sagaEvento);
                this.producer.enviar(eventoLiquidado);
            } else if ("PROCESSANDO".equalsIgnoreCase(status)) {

                log.info("Reconciliação retornou PROCESSANDO para sagaId={}. Finalizando com status TO_RECONCILE.",
                        sagaEvento.sagaId());

                SagaEvento eventoParaReconciliar = SagaEventoFactory.criarEventoAguardandoReconciliacao(sagaEvento);
                this.producer.enviar(eventoParaReconciliar);

            } else {
                // Cenário confirmação da não liquidação
                log.warn("Reconciliação retornou {} para sagaId={}. Encaminhando para compensação de saldo.",
                        status, sagaEvento.sagaId());
                SagaEvento eventoFalha = SagaEventoFactory.criarEventoBoletoFalhaLiquidadoConfirmadoReconciliacao(
                        sagaEvento,
                        "LIQUIDACAO_INVALIDA",
                        "Liquidação inválida ou não confirmada na reconciliação: " + status
                );
                this.producer.enviar(eventoFalha);
            }
            ack.acknowledge();
        } catch (HttpClientErrorException e) {
            log.warn("Reconciliação retornou falha definitiva ({}) para sagaId={}. Encaminhando para compensação.",
                    e.getStatusCode(), sagaEvento.sagaId());
            SagaEvento eventoFalha = SagaEventoFactory.criarEventoFalhaLiquidacao(
                    sagaEvento,
                    "ERRO_RECONCILIACAO",
                    e.getMessage()
            );
            this.producer.enviar(eventoFalha);
            ack.acknowledge();
        }
    }

    @DltHandler
    public void handleDlt(String payload, Acknowledgment ack) {
        log.error("Todas as tentativas de reconciliação falharam. Enviando para DLT={}", dltTopic);
        kafkaTemplate.send(dltTopic, payload);
        ack.acknowledge();
    }

    public record LiquidacaoStatusResponse(String status) {}
}
