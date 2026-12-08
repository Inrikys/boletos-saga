package com.example.demo.boleto.adapters.in.web.response;

import com.example.demo.boleto.application.domain.Boleto;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ConsultaBoletoResponse(
        String codigoNormalizado,
        DadosExtraidosResponse dadosExtraidos,
        DadosSimuladosResponse dadosSimulados
) {

    public static ConsultaBoletoResponse fromBoleto(Boleto boleto) {
        return ConsultaBoletoResponse.builder()
                .codigoNormalizado(boleto.getCodigoNormalizado())
                .dadosExtraidos(boleto.getValor(), boleto.getVencimento())
                .dadosSimulados(boleto.getBeneficiario())
                .build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String codigoNormalizado;
        private DadosExtraidosResponse dadosExtraidos;
        private DadosSimuladosResponse dadosSimulados;

        private Builder() {}

        public Builder codigoNormalizado(String codigoNormalizado) {
            this.codigoNormalizado = codigoNormalizado;
            return this;
        }

        public Builder dadosExtraidos(DadosExtraidosResponse dadosExtraidos) {
            this.dadosExtraidos = dadosExtraidos;
            return this;
        }

        public Builder dadosExtraidos(BigDecimal valor, LocalDate vencimento) {
            this.dadosExtraidos = new DadosExtraidosResponse(valor, vencimento);
            return this;
        }

        public Builder dadosSimulados(DadosSimuladosResponse dadosSimulados) {
            this.dadosSimulados = dadosSimulados;
            return this;
        }

        public Builder dadosSimulados(String beneficiario) {
            this.dadosSimulados = new DadosSimuladosResponse(beneficiario);
            return this;
        }

        public ConsultaBoletoResponse build() {
            return new ConsultaBoletoResponse(
                    codigoNormalizado,
                    dadosExtraidos,
                    dadosSimulados
            );
        }
    }
}