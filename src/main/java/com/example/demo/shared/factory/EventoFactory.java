package com.example.demo.shared.factory;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.shared.dto.Evento;
import com.example.demo.shared.dto.Evento.DadosPagamentoPayload;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;

import java.util.Objects;
import java.util.UUID;

public final class EventoFactory {

    private EventoFactory() {
    }

    public static Evento criarEventoInicial(Pagamento pagamento) {
        return criarEventoInicial(pagamento, UUID.randomUUID());
    }

    public static Evento criarEventoInicial(Pagamento pagamento, UUID correlationId) {
        Objects.requireNonNull(pagamento, "pagamento é obrigatório");
        Objects.requireNonNull(correlationId, "correlationId é obrigatório");

        DadosPagamentoPayload payload = DadosPagamentoPayload.builder()
                .pagamentoId(pagamento.getId())
                .idContaPagador(pagamento.getIdContaPagador())
                .codigoNormalizado(pagamento.getBoleto().getCodigoNormalizado())
                .beneficiario(pagamento.getBoleto().getBeneficiario())
                .valor(pagamento.getBoleto().getValor())
                .vencimento(pagamento.getBoleto().getVencimento())
                .dataHoraPagamento(pagamento.getDataHoraPagamento())
                .build();

        return Evento.builder()
                .correlationId(correlationId)
                .idempotencyKey(pagamento.getIdempotencyKey())
                .estadoSaga(EstadoSaga.RECEBIDO)
                .status(SagaStatus.PROCESSING)
                .origemEvento(OrigemEvento.BOLETO_SERVICE)
                .pagamento(payload)
                .build();
    }
}