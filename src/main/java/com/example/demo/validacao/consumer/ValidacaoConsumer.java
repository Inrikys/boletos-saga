package com.example.demo.validacao.consumer;

import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.factory.SagaEventoFactory;
import com.example.demo.validacao.producer.ValidacaoProducer;
import org.springframework.kafka.annotation.KafkaListener;

public class ValidacaoConsumer {

    private final ValidacaoProducer producer;

    public ValidacaoConsumer(ValidacaoProducer producer) {
        this.producer = producer;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.validacao-pagamento}"
    )
    public void consumeStartSagaEvent(String payload) {

        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);

        try {
            this.producer.sucesso(sagaEvento);
        } catch (Exception e) {
            this.producer.falha(sagaEvento, e.getMessage());
        }
    }

}
