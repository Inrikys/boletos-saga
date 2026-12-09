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
import org.springframework.stereotype.Component;

@Component
public class OrquestradorSagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrquestradorSagaConsumer.class);

    private final OrquestradorSaga orquestradorSaga;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String startSagaDltTopic;

    public OrquestradorSagaConsumer(
            OrquestradorSaga orquestradorSaga,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.start-saga}") String startSagaTopic
    ) {
        this.orquestradorSaga = orquestradorSaga;
        this.kafkaTemplate = kafkaTemplate;
        this.startSagaDltTopic = startSagaTopic + ".dlt";
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.start-saga}"
    )
    public void consumeStartSagaEvent(String payload) {
        log.info("Evento recebido no tópico start-saga: {}", payload);

        SagaEvento sagaEvento;
        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
        } catch (EventoDesserializacaoException ex) {
            log.error("Poison pill descartada no start-saga. Enviando para DLT ({}). Payload: {}",
                    startSagaDltTopic, payload, ex);
            kafkaTemplate.send(startSagaDltTopic, payload);
            return;
        }

        orquestradorSaga.startSaga(sagaEvento);
    }
}
