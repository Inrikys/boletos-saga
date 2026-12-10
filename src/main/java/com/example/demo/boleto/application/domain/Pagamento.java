package com.example.demo.boleto.application.domain;

import java.time.LocalDateTime;
import java.util.UUID;

public class Pagamento {

    private UUID id;
    private Boleto boleto;
    private String idContaPagador;
    private String idempotencyKey;
    private StatusPagamento statusPagamento;
    private LocalDateTime dataHoraPagamento;

    public Pagamento(Boleto boleto, String idContaPagador, String idempotencyKey) {
        this.id = UUID.randomUUID();
        this.boleto = boleto;
        this.idempotencyKey = idempotencyKey;
        this.idContaPagador = idContaPagador;
        this.statusPagamento = StatusPagamento.PROCESSANDO;
        this.dataHoraPagamento = LocalDateTime.now();
    }

    public Pagamento(UUID id, Boleto boleto, String idContaPagador, String idempotencyKey, StatusPagamento statusPagamento, LocalDateTime dataHoraPagamento) {
        this.id = id;
        this.boleto = boleto;
        this.idContaPagador = idContaPagador;
        this.idempotencyKey = idempotencyKey;
        this.statusPagamento = statusPagamento;
        this.dataHoraPagamento = dataHoraPagamento;
    }

    public UUID getId() {
        return id;
    }

    public Boleto getBoleto() {
        return boleto;
    }

    public String getIdContaPagador() {
        return idContaPagador;
    }

    public LocalDateTime getDataHoraPagamento() {
        return dataHoraPagamento;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public StatusPagamento getStatusPagamento() {
        return statusPagamento;
    }
    public String getCodigoNormalizado(){
        return boleto.getCodigoNormalizado();
    }
}
