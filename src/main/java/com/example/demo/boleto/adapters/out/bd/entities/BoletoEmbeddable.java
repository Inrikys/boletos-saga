package com.example.demo.boleto.adapters.out.bd.entities;

import com.example.demo.boleto.application.domain.Boleto;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public class BoletoEmbeddable {

    @Column(name = "codigo_normalizado", length = 48, nullable = false)
    private String codigoNormalizado;

    @Column(name = "beneficiario", nullable = false)
    private String beneficiario;

    @Embedded
    private DadosCodigoEmbeddable dadosCodigo;

    protected BoletoEmbeddable() {
    }

    public BoletoEmbeddable(String codigoNormalizado, String beneficiario, DadosCodigoEmbeddable dadosCodigo) {
        this.codigoNormalizado = codigoNormalizado;
        this.beneficiario = beneficiario;
        this.dadosCodigo = dadosCodigo;
    }

    public static BoletoEmbeddable from(Boleto boleto) {
        if (boleto == null) {
            return null;
        }
        return new BoletoEmbeddable(
                boleto.getCodigoNormalizado(),
                boleto.getBeneficiario(),
                DadosCodigoEmbeddable.from(boleto.getDadosCodigo())
        );
    }

    public Boleto toDomain() {
        return new Boleto(codigoNormalizado, beneficiario);
    }

    public String getCodigoNormalizado() {
        return codigoNormalizado;
    }

    public String getBeneficiario() {
        return beneficiario;
    }

    public DadosCodigoEmbeddable getDadosCodigo() {
        return dadosCodigo;
    }
}