package com.example.demo.boleto.application.domain;

import com.example.demo.boleto.application.utils.BoletoUtil;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Boleto {

    private String codigoNormalizado;
    private String beneficiario;
    private DadosCodigo dadosCodigo;

    public Boleto(String codigoNormalizado, String beneficiario) {
        this.codigoNormalizado = codigoNormalizado;
        this.beneficiario = beneficiario;
        this.dadosCodigo = BoletoUtil.extrairDadosCodigo(codigoNormalizado);
    }

    public String getCodigoNormalizado() {
        return codigoNormalizado;
    }

    public String getBeneficiario() {
        return beneficiario;
    }

    public DadosCodigo getDadosCodigo() {
        return dadosCodigo;
    }

    public BigDecimal getValor() {
        return dadosCodigo.getValor();
    }

    public LocalDate getVencimento() {
        return dadosCodigo.getVencimento();
    }
}
