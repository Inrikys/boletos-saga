package com.example.demo.restassured.builders;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.UUID;

public final class PagamentoBuilder {

    private static final String CODIGO_BOLETO_VALIDO = "34195265300001000007206933477120545331666280";

    private PagamentoBuilder() {
    }

    private static String gerarIdempotencyKeyDinamica() {
        return "idem-key-" + UUID.randomUUID();
    }

    private static RequestSpecification basePagamentoRequest(String idContaPagador, String codigo, String idempotencyKey) {
        String payload = """
                {
                  "idContaPagador": "%s",
                  "codigo": "%s"
                }
                """.formatted(idContaPagador, codigo);

        return RestAssured.given()
                .contentType(ContentType.JSON)
                .header("Idempotency-Key", idempotencyKey)
                .body(payload);
    }

    // =========================================================================
    // Cenários de Pagamentos (Saga)
    // =========================================================================

    public static RequestSpecification criarPagamentoSucesso() {
        return criarPagamentoSucesso(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification criarPagamentoSucesso(String idempotencyKey) {
        return basePagamentoRequest("conta-12345", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }

    public static RequestSpecification consultarStatusDaSaga(UUID sagaId) {
        return consultarStatusDaSaga(sagaId.toString());
    }

    public static RequestSpecification consultarStatusDaSaga(String sagaId) {
        return RestAssured.given()
                .pathParam("sagaId", sagaId);
    }

    public static RequestSpecification pagamentoComFalhaDeValidacao() {
        return pagamentoComFalhaDeValidacao(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification pagamentoComFalhaDeValidacao(String idempotencyKey) {
        return basePagamentoRequest("conta-falha-validacao", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }

    public static RequestSpecification pagamentoComFalhaDeReservaDeSaldo() {
        return pagamentoComFalhaDeReservaDeSaldo(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification pagamentoComFalhaDeReservaDeSaldo(String idempotencyKey) {
        return basePagamentoRequest("conta-sem-saldo", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }

    public static RequestSpecification pagamentoComFalhaDeLiquidacao() {
        return pagamentoComFalhaDeLiquidacao(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification pagamentoComFalhaDeLiquidacao(String idempotencyKey) {
        return basePagamentoRequest("conta-falha-liquidacao", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }

    public static RequestSpecification timeoutRespostaPerdidaNaLiquidacaoReconciliacaoSucesso() {
        return timeoutRespostaPerdidaNaLiquidacaoReconciliacaoSucesso(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification timeoutRespostaPerdidaNaLiquidacaoReconciliacaoSucesso(String idempotencyKey) {
        return basePagamentoRequest("conta-timeout-liquidacao", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }

    public static RequestSpecification timeoutRespostaPerdidaNaLiquidacaoReconciliacaoProcessando() {
        return timeoutRespostaPerdidaNaLiquidacaoReconciliacaoProcessando(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification timeoutRespostaPerdidaNaLiquidacaoReconciliacaoProcessando(String idempotencyKey) {
        return basePagamentoRequest("conta-timeout-liquidacao", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }

    public static RequestSpecification timeoutRespostaPerdidaNaLiquidacaoReconciliacaoFalhaConfirmada() {
        return timeoutRespostaPerdidaNaLiquidacaoReconciliacaoFalhaConfirmada(gerarIdempotencyKeyDinamica());
    }

    public static RequestSpecification timeoutRespostaPerdidaNaLiquidacaoReconciliacaoFalhaConfirmada(String idempotencyKey) {
        return basePagamentoRequest("conta-timeout-liquidacao", CODIGO_BOLETO_VALIDO, idempotencyKey);
    }
}
