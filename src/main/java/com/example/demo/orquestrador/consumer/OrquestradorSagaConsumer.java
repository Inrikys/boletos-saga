package com.example.demo.orquestrador.consumer;

import com.example.demo.orquestrador.saga.OrquestradorSaga;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class OrquestradorSagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrquestradorSagaConsumer.class);

    private final OrquestradorSaga orquestradorSaga;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String startSagaDltTopic;
    private final String baseOrquestradorDltTopic;
    private final String fimOrquestradorDltTopic;

    public OrquestradorSagaConsumer(
            OrquestradorSaga orquestradorSaga,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.start-saga}") String startSagaTopic,
            @Value("${app.kafka.topics.base-orchestrator}") String baseOrquestradorDltTopic,
            @Value("${app.kafka.topics.fim-orchestrator}") String fimOrquestradorDltTopic
    ) {
        this.orquestradorSaga = orquestradorSaga;
        this.kafkaTemplate = kafkaTemplate;
        this.startSagaDltTopic = startSagaTopic + ".dlt";
        this.baseOrquestradorDltTopic = baseOrquestradorDltTopic + ".dlt";
        this.fimOrquestradorDltTopic = fimOrquestradorDltTopic + ".dlt";
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.start-saga}"
    )
    public void consumeStartSagaEvent(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento;

        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
            log.info("Evento recebido no tópico start-saga, sagaId: {}", sagaEvento.sagaId());
        } catch (EventoDesserializacaoException ex) {
            log.error("Poison pill descartada no start-saga. Enviando para DLT ({}).",
                    startSagaDltTopic, ex);
            kafkaTemplate.send(startSagaDltTopic, payload);
            ack.acknowledge();
            return;
        }

        try {
            orquestradorSaga.orquestrarSaga(sagaEvento);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Erro inesperado, sagaId:{}", sagaEvento.sagaId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.base-orchestrator}"
    )
    public void consumeOrchestratorEvent(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento;

        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
            log.info("Evento recebido no tópico start-saga, sagaId: {}", sagaEvento.sagaId());
        } catch (EventoDesserializacaoException ex) {
            log.error("Poison pill descartada no start-saga. Enviando para DLT ({}). Payload: {}",
                    baseOrquestradorDltTopic, payload, ex);
            kafkaTemplate.send(baseOrquestradorDltTopic, payload);
            ack.acknowledge();
            return;
        }

        try {
            orquestradorSaga.orquestrarSaga(sagaEvento);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Erro inesperado, sagaId:{}", sagaEvento.sagaId(), e);
            throw new RuntimeException(e);
        }
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.fim-orchestrator}"
    )
    public void finalizarOrquestrador(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento;

        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
            log.info("Evento recebido no tópico start-saga, sagaId: {}", sagaEvento.sagaId());
        } catch (EventoDesserializacaoException ex) {
            log.error("Poison pill descartada no start-saga. Enviando para DLT ({}). Payload: {}",
                    fimOrquestradorDltTopic, payload, ex);
            kafkaTemplate.send(fimOrquestradorDltTopic, payload);
            ack.acknowledge();
            return;
        }

        SagaEvento sagaFinalizado = SagaEventoFactory.finalizarSaga(sagaEvento);

        try {
            orquestradorSaga.orquestrarSaga(sagaFinalizado);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Erro inesperado, sagaId:{}", sagaEvento.sagaId(), e);
            throw new RuntimeException(e);
        }
    }

}
