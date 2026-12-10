package com.example.demo.saldo.consumer;

import com.example.demo.saldo.producer.ReservarSaldoProducer;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class ReservarSaldoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReservarSaldoConsumer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ReservarSaldoProducer producer;

    public ReservarSaldoConsumer(KafkaTemplate<String, String> kafkaTemplate, ReservarSaldoProducer producer) {
        this.kafkaTemplate = kafkaTemplate;
        this.producer = producer;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.saldo-reservar}"
    )
    public void reservarSaldo(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);

        try {
            SagaEvento eventoSaldoReservado = SagaEventoFactory.criarEventoSaldoReservado(sagaEvento);
            this.producer.enviar(eventoSaldoReservado);
            ack.acknowledge();
        } catch (Exception e) {
            SagaEvento eventoFalhaReservaSaldo = SagaEventoFactory.criarEventoFalhaReservaSaldo(sagaEvento,
                    "ERRO_RESERVAR_SALDO", e.getMessage());

            this.producer.enviar(eventoFalhaReservaSaldo);
            ack.acknowledge();
        }
    }

}
