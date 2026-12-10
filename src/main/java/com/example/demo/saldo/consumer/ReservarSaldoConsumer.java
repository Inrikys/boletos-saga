package com.example.demo.saldo.consumer;

import com.example.demo.shared.dto.SagaEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;

public class ReservarSaldoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReservarSaldoConsumer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public ReservarSaldoConsumer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${spring.kafka.topic.saldo-reservar}"
    )
    public void reservarSaldo(SagaEvento evento) {

        log.info("Reservando saldo. SagaId: {}", evento.sagaId());

//        // 3. Devolve resposta para boleto.orchestrator
//        SagaEvento resposta = reservado
//                ? sagaEventoFactory.sucesso(evento, OrigemEvento.SALDO, EstadoSaga.SALDO_RESERVADO)
//                : sagaEventoFactory.erro(evento, OrigemEvento.SALDO, EstadoSaga.FALHA_RESERVA_SALDO, "SALDO_INSUFICIENTE");
//
//        kafkaTemplate.send(Topics.ORCHESTRATOR.getNome(), evento.sagaId().toString(), resposta);
    }

}
