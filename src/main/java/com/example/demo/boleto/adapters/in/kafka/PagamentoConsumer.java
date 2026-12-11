package com.example.demo.boleto.adapters.in.kafka;

import com.example.demo.boleto.adapters.out.bd.PagamentoRepository;
import com.example.demo.boleto.adapters.out.bd.entities.PagamentoEntity;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PagamentoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PagamentoConsumer.class);

    private final PagamentoRepository pagamentoRepository;
    private final String finalizarPagamentoDlt;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public PagamentoConsumer(PagamentoRepository pagamentoRepository, @Value("${app.kafka.topics.finalizar}") String finalizarPagamentoDlt, KafkaTemplate<String, String> kafkaTemplate) {
        this.pagamentoRepository = pagamentoRepository;
        this.finalizarPagamentoDlt = finalizarPagamentoDlt + ".dlt";
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.finalizar}"
    )
    public void finalizarPagamento(String payload, Acknowledgment ack) {

        SagaEvento sagaEvento;

        try {
            sagaEvento = SagaEventoFactory.fromJson(payload);
            log.info("Evento recebido no tópico start-saga, sagaId: {}", sagaEvento.sagaId());
        } catch (EventoDesserializacaoException ex) {
            log.error("Poison pill descartada no finalizar Enviando para DLT ({}). Payload: {}",
                    finalizarPagamentoDlt, payload, ex);
            kafkaTemplate.send(finalizarPagamentoDlt, payload);
            ack.acknowledge();
            return;
        }

        Optional<PagamentoEntity> possivelPagamento = pagamentoRepository.findById(sagaEvento.sagaId());

        if (possivelPagamento.isEmpty()) {
            log.error("Pagamento não encontrado para finalização. sagaId={}, status={}",
                    sagaEvento.sagaId(), sagaEvento.status());
            ack.acknowledge();
            return;
        }

        PagamentoEntity pagamento = possivelPagamento.get();

        if (sagaEvento.status() == SagaStatus.SUCCESS) {
            pagamento.finalizarComSucesso();
        } else if (sagaEvento.status() == SagaStatus.FAIL || sagaEvento.status() == SagaStatus.COMPENSATED) {
            pagamento.finalizarComFalha();
        } else {
            pagamento.finalizarComPendencias();
        }

        log.error("Pagamento finalizado. pagamentoId={}, status={}", pagamento.getId(), pagamento.getStatusPagamento());

        try{
            pagamentoRepository.save(pagamento);
            ack.acknowledge();
        } catch (Exception ex){
            log.error("Erro inesperado, sagaId:{}", sagaEvento.sagaId(), ex);
            throw new RuntimeException(ex);
        }

    }

}
