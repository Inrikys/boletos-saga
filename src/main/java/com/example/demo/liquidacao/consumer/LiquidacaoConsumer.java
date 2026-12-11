package com.example.demo.liquidacao.consumer;

import com.example.demo.liquidacao.producer.LiquidacaoProducer;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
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

@Component
public class LiquidacaoConsumer {

    private static final Logger log = LoggerFactory.getLogger(LiquidacaoConsumer.class);

    private final LiquidacaoProducer producer;
    private final RestClient wireMockRestClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String dltTopic;

    public LiquidacaoConsumer(
            LiquidacaoProducer producer,
            RestClient wireMockRestClient,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.liquidacao-executar}") String topic
    ) {
        this.producer = producer;
        this.wireMockRestClient = wireMockRestClient;
        this.kafkaTemplate = kafkaTemplate;
        this.dltTopic = topic + ".dlt";
    }

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 1.2),
            include = {HttpServerErrorException.class}
    )
    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.liquidacao-executar}"
    )
    public void liquidar(String payload, Acknowledgment ack) {
        SagaEvento sagaEvento;
        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
        } catch (EventoDesserializacaoException | IllegalArgumentException e) {
            log.error("Poison pill detectada na liquidação. Enviando para DLT={}: {}", dltTopic, e.getMessage());
            kafkaTemplate.send(dltTopic, payload);
            ack.acknowledge();
            return;
        }

        try {
            wireMockRestClient.post()
                    .uri("/liquidacoes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(sagaEvento.pagamento())
                    .retrieve()
                    .toBodilessEntity();

            SagaEvento eventoBoletoLiquidado = SagaEventoFactory.criarEventoBoletoLiquidado(sagaEvento);
            this.producer.enviar(eventoBoletoLiquidado);
            ack.acknowledge();
        } catch (ResourceAccessException e) {
            log.warn("Timeout ou ausência de resposta do liquidador para sagaId={}. Encaminhando para reconciliação.",
                    sagaEvento.sagaId(), e);
            SagaEvento eventoTimeout = SagaEventoFactory.criarEventoLiquidacaoTimeout(sagaEvento);
            this.producer.enviar(eventoTimeout);
            ack.acknowledge();
        } catch (HttpClientErrorException e) {
            log.warn("Falha confirmada na liquidação para sagaId={}: {}", sagaEvento.sagaId(), e.getMessage());
            SagaEvento eventoFalhaLiquidacao = SagaEventoFactory.criarEventoFalhaLiquidacao(sagaEvento,
                    "ERRO_LIQUIDACAO", e.getMessage());

            this.producer.enviar(eventoFalhaLiquidacao);
            ack.acknowledge();
        }
    }

    @DltHandler
    public void handleDlt(String payload, Acknowledgment ack) {
        log.warn("Retries de liquidação esgotados. Encaminhando para reconciliação (sem compensação prematura).");
        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);
        SagaEvento eventoTimeout = SagaEventoFactory.criarEventoLiquidacaoTimeout(sagaEvento);
        this.producer.enviar(eventoTimeout);
        ack.acknowledge();
    }

}
