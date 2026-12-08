package com.example.demo.boleto.adapters.in.web.request;

import com.example.demo.boleto.adapters.in.web.annotations.CodigoBoleto;
import com.example.demo.boleto.application.utils.BoletoUtil;

import java.util.Optional;

public record ConsultaBoletoRequest(
        @CodigoBoleto
        String codigo
) {

    public Optional<String> getCodigoNormalizado() {
        return BoletoUtil.normalizarCodigo(codigo);
    }
}
