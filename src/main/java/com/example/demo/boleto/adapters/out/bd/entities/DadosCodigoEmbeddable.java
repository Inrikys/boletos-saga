package com.example.demo.boleto.adapters.out.bd.entities;

import com.example.demo.boleto.application.domain.DadosCodigo;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
public class DadosCodigoEmbeddable {

    @Column(name = "valor", precision = 19, scale = 2, nullable = false)
    private BigDecimal valor;

    @Column(name = "vencimento", nullable = false)
    private LocalDate vencimento;

    protected DadosCodigoEmbeddable() {
    }

    public DadosCodigoEmbeddable(BigDecimal valor, LocalDate vencimento) {
        this.valor = valor;
        this.vencimento = vencimento;
    }

    public static DadosCodigoEmbeddable from(DadosCodigo dadosCodigo) {
        if (dadosCodigo == null) {
            return null;
        }
        return new DadosCodigoEmbeddable(
                dadosCodigo.getValor(),
                dadosCodigo.getVencimento()
        );
    }

    public DadosCodigo toDomain() {
        return new DadosCodigo(valor, vencimento);
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }
}