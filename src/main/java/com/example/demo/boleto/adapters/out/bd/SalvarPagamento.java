package com.example.demo.boleto.adapters.out.bd;

import com.example.demo.boleto.adapters.out.bd.entities.PagamentoEntity;
import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.exception.ErroPersistenciaPagamentoException;
import com.example.demo.boleto.application.exception.PagamentoDuplicadoException;
import com.example.demo.boleto.application.ports.SalvarPagamentoPort;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class SalvarPagamento implements SalvarPagamentoPort {

    private final PagamentoRepository pagamentoRepository;

    public SalvarPagamento(PagamentoRepository pagamentoRepository) {
        this.pagamentoRepository = pagamentoRepository;
    }

    @Override
    public void executar(Pagamento pagamento) {
        try {
            PagamentoEntity entity = PagamentoEntity.from(pagamento);
            pagamentoRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException ex) {
            throw new PagamentoDuplicadoException(
                    "Pagamento já registrado para a idempotencyKey: " + pagamento.getIdempotencyKey(),
                    ex
            );
        } catch (DataAccessException ex) {
            throw new ErroPersistenciaPagamentoException(
                    "Falha ao persistir pagamento no banco de dados",
                    ex
            );
        }
    }
}