package com.example.demo.validacao.consumer;

import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.factory.SagaEventoFactory;
import com.example.demo.validacao.producer.ValidacaoProducer;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class ValidacaoConsumer {

    private final ValidacaoProducer producer;

    public ValidacaoConsumer(ValidacaoProducer producer) {
        this.producer = producer;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.validacao-pagamento}"
    )
    public void consumeValidacaoEvent(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);

        try {
            SagaEvento eventoBoletoValidado = SagaEventoFactory.criarEventoBoletoValidado(sagaEvento);
            this.producer.enviar(eventoBoletoValidado);
            ack.acknowledge();
        } catch (Exception e) {
            SagaEvento eventoBoletoInvalido = SagaEventoFactory.criarEventoBoletoInvalido(sagaEvento,
                    "ERRO_VALIDACAO_PAGAMENTO", e.getMessage());

            this.producer.enviar(eventoBoletoInvalido);
            ack.acknowledge();
        }

    }

}
