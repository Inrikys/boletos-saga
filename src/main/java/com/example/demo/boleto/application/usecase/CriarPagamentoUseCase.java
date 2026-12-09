package com.example.demo.boleto.application.usecase;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.exception.ErroPersistenciaPagamentoException;
import com.example.demo.boleto.application.exception.PagamentoDuplicadoException;
import com.example.demo.boleto.application.ports.SagaPagamentoPort;
import com.example.demo.boleto.application.ports.SalvarPagamentoPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public class CriarPagamentoUseCase {

    private static final Logger log = LoggerFactory.getLogger(CriarPagamentoUseCase.class);

    private final SagaPagamentoPort fluxoPagamento;
    private final SalvarPagamentoPort salvarPagamento;

    public CriarPagamentoUseCase(SagaPagamentoPort fluxoPagamento, SalvarPagamentoPort salvarPagamento) {
        this.fluxoPagamento = fluxoPagamento;
        this.salvarPagamento = salvarPagamento;
    }

    public UUID executar(Pagamento pagamento) {
        log.info("Iniciando fluxo de pagamento. pagamentoId={}, idempotencyKey={}",
                pagamento.getId(), pagamento.getIdempotencyKey());

        try {
            salvarPagamento.executar(pagamento);
        } catch (PagamentoDuplicadoException ex) {
            log.warn("Tentativa de pagamento duplicado bloqueada. idempotencyKey={}",
                    pagamento.getIdempotencyKey());
            throw ex;
        } catch (ErroPersistenciaPagamentoException ex) {
            log.error("Erro técnico ao salvar pagamento. pagamentoId={}, idempotencyKey={}",
                    pagamento.getId(), pagamento.getIdempotencyKey(), ex);
            throw ex;
        }

        return fluxoPagamento.iniciar(pagamento);
    }
}
