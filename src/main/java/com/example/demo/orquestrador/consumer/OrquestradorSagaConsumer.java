package com.example.demo.orquestrador.consumer;

import com.example.demo.orquestrador.model.Event;
import com.example.demo.orquestrador.saga.OrquestradorSaga;
import com.example.demo.shared.dto.Evento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrquestradorSagaConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrquestradorSagaConsumer.class);

    private final OrquestradorSaga orquestradorSaga;

    public OrquestradorSagaConsumer(OrquestradorSaga orquestradorSaga) {
        this.orquestradorSaga = orquestradorSaga;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.start-saga}"
    )
    public void consumeStartSagaEvent(String payload) {
        log.info("Evento recebido {} no tópico start-saga", payload);
        Evento evento = Evento.fromJson(payload);
        orquestradorSaga.startSaga(evento);
    }


}
