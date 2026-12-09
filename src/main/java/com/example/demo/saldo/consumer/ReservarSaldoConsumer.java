package com.example.demo.saldo.consumer;

import com.example.demo.orquestrador.consumer.OrquestradorSagaConsumer;
import com.example.demo.orquestrador.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;

public class ReservarSaldoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReservarSaldoConsumer.class);

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.saldo-reservar}"
    )
    public void reservarSaldo(String payload) {
        log.info("Evento recebido {} no tópico saldo-reservar", payload);
        Event event = Event.toEvent(payload);
    }


}
