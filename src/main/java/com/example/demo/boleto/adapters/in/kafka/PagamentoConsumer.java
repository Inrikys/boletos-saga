package com.example.demo.boleto.adapters.in.kafka;

import com.example.demo.boleto.adapters.out.bd.PagamentoRepository;
import com.example.demo.boleto.adapters.out.bd.entities.PagamentoEntity;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class PagamentoConsumer {

    private static final Logger log = LoggerFactory.getLogger(PagamentoConsumer.class);

    private final PagamentoRepository pagamentoRepository;

    public PagamentoConsumer(PagamentoRepository pagamentoRepository) {
        this.pagamentoRepository = pagamentoRepository;
    }

    @KafkaListener(
            groupId = "${spring.kafka.consumer.group-id}",
            topics = "${app.kafka.topics.finalizar}"
    )
    public void finalizarPagamento(String payload, Acknowledgment ack) {
        SagaEvento sagaEvento = SagaEventoFactory.fromJson(payload);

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

        pagamentoRepository.save(pagamento);
        ack.acknowledge();
    }

}
