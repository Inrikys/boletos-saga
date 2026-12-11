package com.example.demo.saldo.consumer;

import com.example.demo.saldo.producer.ReservarSaldoProducer;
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
import org.springframework.web.client.RestClient;

@Component
public class CompensarSaldoConsumer {

    private static final Logger log = LoggerFactory.getLogger(CompensarSaldoConsumer.class);

    private final ReservarSaldoProducer producer;
    private final RestClient wireMockRestClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String dltTopic;

    public CompensarSaldoConsumer(
            ReservarSaldoProducer producer,
            RestClient wireMockRestClient,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.saldo-compensar}") String topic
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
            topics = "${app.kafka.topics.saldo-compensar}"
    )
    public void compensarSaldo(String payload, Acknowledgment ack) {
        SagaEvento sagaEvento;
        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
        } catch (EventoDesserializacaoException | IllegalArgumentException e) {
            log.error("Poison pill detectada na reserva de saldo. Enviando para DLT={}: {}", dltTopic, e.getMessage());
            kafkaTemplate.send(dltTopic, payload);
            ack.acknowledge();
            return;
        }

        try {
            wireMockRestClient.post()
                    .uri("/saldo/compensar")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(sagaEvento.pagamento())
                    .retrieve()
                    .toBodilessEntity();

            SagaEvento eventoSaldoCompensado = SagaEventoFactory.criarEventoSaldoCompensado(sagaEvento);
            this.producer.enviar(eventoSaldoCompensado);
            ack.acknowledge();
        } catch (HttpClientErrorException e) {
            log.warn("Falha ao compensar saldo para sagaId={}: {}", sagaEvento.sagaId(), e.getMessage());
            SagaEvento eventoFalhaReservaSaldo = SagaEventoFactory.criarEventoFalhaSaldoCompensado(sagaEvento,
                    "ERRO_COMPENSAR_SALDO", e.getMessage());

            this.producer.enviar(eventoFalhaReservaSaldo);
            ack.acknowledge();
        }
    }

    @DltHandler
    public void handleDlt(String payload, Acknowledgment ack) {
        log.error("Todas as tentativas de compensação de saldo falharam. Enviando para DLT={}", dltTopic);
        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);
        SagaEvento eventoIndisponivel = SagaEventoFactory.criarEventoFalhaReservaSaldo(
                sagaEvento,
                "SERVICO_COMPENSACAO_SALDO_INDISPONIVEL",
                "Serviço de compensacao saldo indisponível após todas as tentativas de retry"
        );
        kafkaTemplate.send(dltTopic, SagaEventoFactory.toJson(eventoIndisponivel));
        ack.acknowledge();
    }

}
