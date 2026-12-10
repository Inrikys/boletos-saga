package com.example.demo.liquidacao.consumer;

import com.example.demo.liquidacao.producer.LiquidacaoProducer;
import com.example.demo.saldo.consumer.ReservarSaldoConsumer;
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
public class LiquidacaoConsumer {

    private static final Logger log = LoggerFactory.getLogger(LiquidacaoConsumer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final LiquidacaoProducer producer;

    public LiquidacaoConsumer(KafkaTemplate<String, String> kafkaTemplate, LiquidacaoProducer producer) {
        this.kafkaTemplate = kafkaTemplate;
        this.producer = producer;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.liquidacao-executar}"
    )
    public void liquidar(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);

        try {
            SagaEvento eventoBoletoLiquidado = SagaEventoFactory.criarEventoBoletoLiquidado(sagaEvento);
            this.producer.enviar(eventoBoletoLiquidado);
            ack.acknowledge();
        } catch (Exception e) {
            SagaEvento eventoBoletoInvalido = SagaEventoFactory.criarEventoFalhaLiquidacao(sagaEvento,
                    "ERRO_RESERVAR_SALDO", e.getMessage());

            this.producer.enviar(eventoBoletoInvalido);
            ack.acknowledge();
        }
    }

}
