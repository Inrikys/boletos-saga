package com.example.demo.boleto.application.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DadosCodigo {

    private BigDecimal valor;
    private LocalDate vencimento;

    public DadosCodigo(BigDecimal valor, LocalDate vencimento) {
        this.valor = valor;
        this.vencimento = vencimento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }
}
