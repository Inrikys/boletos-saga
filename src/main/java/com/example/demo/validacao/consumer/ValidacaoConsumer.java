package com.example.demo.validacao.consumer;

import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.example.demo.shared.factory.SagaEventoFactory;
import com.example.demo.validacao.producer.ValidacaoProducer;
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
public class ValidacaoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ValidacaoConsumer.class);

    private final ValidacaoProducer producer;
    private final RestClient wireMockRestClient;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String dltTopic;

    public ValidacaoConsumer(
            ValidacaoProducer producer,
            RestClient wireMockRestClient,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.validacao-pagamento}") String topic
    ) {
        this.producer = producer;
        this.wireMockRestClient = wireMockRestClient;
        this.kafkaTemplate = kafkaTemplate;
        this.dltTopic = topic + ".dlt";
    }

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 2.0),
            include = {HttpServerErrorException.class}
    )
    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.validacao-pagamento}"
    )
    public void consumeValidacaoEvent(String payload, Acknowledgment ack) {
        SagaEvento sagaEvento;
        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
        } catch (EventoDesserializacaoException | IllegalArgumentException e) {
            log.error("Poison pill detectada na validação. Enviando para DLT={}: {}", dltTopic, e.getMessage());
            kafkaTemplate.send(dltTopic, payload);
            ack.acknowledge();
            return;
        }

        try {
            
            wireMockRestClient.post()
                    .uri("/validacoes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(sagaEvento.pagamento())
                    .retrieve()
                    .toBodilessEntity();

            SagaEvento eventoBoletoValidado = SagaEventoFactory.criarEventoBoletoValidado(sagaEvento);
            this.producer.enviar(eventoBoletoValidado);
            ack.acknowledge();
        } catch (HttpClientErrorException e) {
            log.warn("Falha de validação para sagaId={}: {}", sagaEvento.sagaId(), e.getMessage());
            SagaEvento eventoBoletoInvalido = SagaEventoFactory.criarEventoBoletoInvalido(sagaEvento,
                    "ERRO_VALIDACAO_PAGAMENTO", e.getMessage());

            this.producer.enviar(eventoBoletoInvalido);
            ack.acknowledge();
        }
    }

    @DltHandler
    public void handleDlt(String payload, Acknowledgment ack) {
        log.error("Todas as tentativas de validação falharam. Enviando para DLT={}", dltTopic);
        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);
        SagaEvento eventoIndisponivel = SagaEventoFactory.criarEventoBoletoInvalido(
                sagaEvento,
                "SERVICO_VALIDACAO_PAGAMENTO_INDISPONIVEL",
                "Serviço de validação indisponível após todas as tentativas de retry"
        );
        kafkaTemplate.send(dltTopic, SagaEventoFactory.toJson(eventoIndisponivel));
        ack.acknowledge();
    }

}
