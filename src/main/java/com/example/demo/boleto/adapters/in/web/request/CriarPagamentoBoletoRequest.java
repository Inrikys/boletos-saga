package com.example.demo.boleto.adapters.in.web.request;

import com.example.demo.boleto.adapters.in.web.annotations.CodigoBoleto;
import com.example.demo.boleto.application.domain.Boleto;
import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.utils.BoletoUtil;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public record CriarPagamentoBoletoRequest(
        @NotBlank
        String idContaPagador,

        @CodigoBoleto
        String codigo
) {

    public Pagamento toPagamento(String idempotencyKey) {
        String codigoNormalizado = BoletoUtil.normalizarCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código é obrigatório"));
        Boleto boleto = new Boleto(codigoNormalizado, "Henrique Pereira de Sousa");

        return new Pagamento(boleto, idContaPagador, idempotencyKey);
    }

    public Pagamento toPagamento(String idempotencyKey, String pagamentoId) {
        String codigoNormalizado = BoletoUtil.normalizarCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código é obrigatório"));
        Boleto boleto = new Boleto(codigoNormalizado, "Henrique Pereira de Sousa");

        return new Pagamento(boleto, idContaPagador, idempotencyKey);
    }
}
