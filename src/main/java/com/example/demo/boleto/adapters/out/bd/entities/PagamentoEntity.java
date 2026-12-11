package com.example.demo.boleto.adapters.out.bd.entities;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.domain.StatusPagamento;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tb_pagamentos")
public class PagamentoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Embedded
    private BoletoEmbeddable boleto;

    @Column(name = "id_conta_pagador", nullable = false)
    private String idContaPagador;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_pagamento", nullable = false, length = 30)
    private StatusPagamento statusPagamento;

    @Column(name = "data_hora_pagamento", nullable = false)
    private LocalDateTime dataHoraPagamento;

    // TODO data_hora_pagamento_finalizado

    protected PagamentoEntity() {
    }

    public static PagamentoEntity from(Pagamento pagamento) {
        PagamentoEntity entity = new PagamentoEntity();
        entity.id = pagamento.getId();
        entity.boleto = BoletoEmbeddable.from(pagamento.getBoleto());
        entity.idContaPagador = pagamento.getIdContaPagador();
        entity.idempotencyKey = pagamento.getIdempotencyKey();
        entity.dataHoraPagamento = pagamento.getDataHoraPagamento();
        entity.statusPagamento = pagamento.getStatusPagamento();
        return entity;
    }

    public Pagamento toDomain() {
        return new Pagamento(
                id,
                boleto.toDomain(),
                idContaPagador,
                idempotencyKey,
                statusPagamento,
                dataHoraPagamento
        );
    }

    public UUID getId() {
        return id;
    }

    public BoletoEmbeddable getBoleto() {
        return boleto;
    }

    public String getIdContaPagador() {
        return idContaPagador;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public StatusPagamento getStatusPagamento() {
        return statusPagamento;
    }

    public void finalizarComSucesso() {
        this.statusPagamento = StatusPagamento.FINALIZADO;
    }

    public void finalizarComFalha() {
        this.statusPagamento = StatusPagamento.FALHOU;
    }


    public void finalizarComPendencias() {
        this.statusPagamento = StatusPagamento.CONFIRMACAO_PENDENTE;
    }


    public LocalDateTime getDataHoraPagamento() {
        return dataHoraPagamento;
    }
}