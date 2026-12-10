package com.example.demo.boleto.application.usecase;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.ports.SagaPagamentoPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class ContinuarPagamentoUseCase {

    private static final Logger log = LoggerFactory.getLogger(ContinuarPagamentoUseCase.class);

    private final SagaPagamentoPort fluxoPagamento;

    public ContinuarPagamentoUseCase(SagaPagamentoPort fluxoPagamento) {
        this.fluxoPagamento = fluxoPagamento;
    }

    public UUID executar(Pagamento pagamento) {
        log.info("Continuando fluxo de pagamento. pagamentoId={}, idempotencyKey={}",
                pagamento.getId(), pagamento.getIdempotencyKey());

        return fluxoPagamento.continuar(pagamento);
    }
}
