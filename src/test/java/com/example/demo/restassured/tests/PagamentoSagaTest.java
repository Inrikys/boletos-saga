package com.example.demo.restassured.tests;

import com.example.demo.restassured.builders.PagamentoBuilder;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class PagamentoSagaTest {

    private static final String ENDPOINT_PAGAMENTOS = "/pagamentos";
    private static final String ENDPOINT_STATUS_SAGA = "/pagamentos/{sagaId}";
    private static final String WIREMOCK_ADMIN_URL = System.getProperty("wiremock.admin-url", "http://localhost:8089/__admin");

    private static final String UUID_REGEX = ".*/pagamentos/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = System.getProperty("api.base-url", "http://localhost");
        RestAssured.port = Integer.parseInt(System.getProperty("api.port", "8080"));
    }

    @AfterEach
    void resetWireMockMappings() {
        RestAssured.given()
                .post(WIREMOCK_ADMIN_URL + "/mappings/reset");
    }

    @Test
    @DisplayName("1. Criar pagamento (Sucesso)")
    void deveCriarPagamentoEConcluirSagaComSucesso() throws InterruptedException {
        Response createResponse = PagamentoBuilder.criarPagamentoSucesso()
                .when()
                .post(ENDPOINT_PAGAMENTOS)
                .then()
                .statusCode(202)
                .header("Location", matchesPattern(UUID_REGEX))
                .extract()
                .response();

        UUID sagaId = extrairSagaIdDoLocation(createResponse);

        Response statusResponse = aguardarStatusFinal(sagaId, Set.of("CONCLUIDO"), Duration.ofSeconds(15));
        assertEquals("SUCCESS", statusResponse.jsonPath().getString("status"));
        assertEquals("CONCLUIDO", statusResponse.jsonPath().getString("etapa"));
        assertNull(statusResponse.jsonPath().getString("motivo"));
    }

    @Test
    @DisplayName("Consultar status da Saga (GET /pagamentos/{sagaId})")
    void deveConsultarStatusDaSagaCriada() throws InterruptedException {
        Response createResponse = PagamentoBuilder.criarPagamentoSucesso()
                .when()
                .post(ENDPOINT_PAGAMENTOS)
                .then()
                .statusCode(202)
                .extract()
                .response();

        UUID sagaId = extrairSagaIdDoLocation(createResponse);

        Thread.sleep(1000);
        PagamentoBuilder.consultarStatusDaSaga(sagaId)
                .when()
                .get(ENDPOINT_STATUS_SAGA)
                .then()
                .statusCode(200)
                .body("status", notNullValue())
                .body("etapa", notNullValue())
                .body("motivo", nullValue());
    }

    @Test
    @DisplayName("2. Pagamento com falha de validação")
    void deveRejeitarPagamentoQuandoValidacaoFalhar() throws InterruptedException {
        Response createResponse = PagamentoBuilder.pagamentoComFalhaDeValidacao()
                .when()
                .post(ENDPOINT_PAGAMENTOS)
                .then()
                .statusCode(202)
                .header("Location", matchesPattern(UUID_REGEX))
                .extract()
                .response();

        UUID sagaId = extrairSagaIdDoLocation(createResponse);

        Response statusResponse = aguardarStatusFinal(sagaId, Set.of("CONCLUIDO"), Duration.ofSeconds(15));
        assertEquals("FAIL", statusResponse.jsonPath().getString("status"));
        assertEquals("CONCLUIDO", statusResponse.jsonPath().getString("etapa"));
        assertEquals("422 Unprocessable Entity: \"{\"valido\":false,\"motivo\":\"Boleto rejeitado na validação externa (simulação)\"}\"",
                statusResponse.jsonPath().getString("motivo"));
    }

    @Test
    @DisplayName("3. Pagamento com falha de reserva de saldo")
    void deveRejeitarPagamentoQuandoReservaDeSaldoFalhar() throws InterruptedException {
        Response createResponse = PagamentoBuilder.pagamentoComFalhaDeReservaDeSaldo()
                .when()
                .post(ENDPOINT_PAGAMENTOS)
                .then()
                .statusCode(202)
                .header("Location", matchesPattern(UUID_REGEX))
                .extract()
                .response();

        UUID sagaId = extrairSagaIdDoLocation(createResponse);

        Response statusResponse = aguardarStatusFinal(sagaId, Set.of("CONCLUIDO"), Duration.ofSeconds(15));
        assertEquals("FAIL", statusResponse.jsonPath().getString("status"));
        assertEquals("CONCLUIDO", statusResponse.jsonPath().getString("etapa"));
        assertEquals("422 Unprocessable Entity: \"{\"reservado\":false,\"motivo\":\"Saldo insuficiente para reserva (simulação)\"}\"",
                statusResponse.jsonPath().getString("motivo"));
    }

    @Test
    @DisplayName("4. Pagamento com falha de liquidacao")
    void deveCompensarSaldoQuandoLiquidacaoFalhar() throws InterruptedException {
        Response createResponse = PagamentoBuilder.pagamentoComFalhaDeLiquidacao()
                .when()
                .post(ENDPOINT_PAGAMENTOS)
                .then()
                .statusCode(202)
                .header("Location", matchesPattern(UUID_REGEX))
                .extract()
                .response();

        UUID sagaId = extrairSagaIdDoLocation(createResponse);

        Response statusResponse = aguardarStatusFinal(sagaId, Set.of("CONCLUIDO"), Duration.ofSeconds(15));
        assertEquals("COMPENSATED", statusResponse.jsonPath().getString("status"));
        assertEquals("CONCLUIDO", statusResponse.jsonPath().getString("etapa"));
        assertEquals("422 Unprocessable Entity: \"{\"status\":\"FALHA_CONFIRMADA\",\"motivo\":\"Liquidação recusada pelo banco destino (Cenário A)\"}\"",
                statusResponse.jsonPath().getString("motivo"));
    }

    @Test
    @DisplayName("5. Timeout / resposta perdida na liquidação (Reconciliação sucesso)")
    void deveReconciliarComSucessoAposTimeoutNaLiquidacao() throws InterruptedException {
        Response createResponse = PagamentoBuilder.timeoutRespostaPerdidaNaLiquidacaoReconciliacaoSucesso()
                .when()
                .post(ENDPOINT_PAGAMENTOS)
                .then()
                .statusCode(202)
                .header("Location", matchesPattern(UUID_REGEX))
                .extract()
                .response();

        UUID sagaId = extrairSagaIdDoLocation(createResponse);

        Response statusResponse = aguardarStatusFinal(sagaId, Set.of("CONCLUIDO"), Duration.ofSeconds(20));
        assertEquals("SUCCESS", statusResponse.jsonPath().getString("status"));
        assertEquals("CONCLUIDO", statusResponse.jsonPath().getString("etapa"));
    }

    // =========================================================================
    // Métodos auxiliares
    // =========================================================================

    private UUID extrairSagaIdDoLocation(Response response) {
        String location = response.getHeader("Location");
        assertNotNull(location, "Header Location não deve ser nulo");
        String id = location.substring(location.lastIndexOf('/') + 1);
        return UUID.fromString(id);
    }

    private Response aguardarStatusFinal(UUID sagaId, Set<String> statusEsperados, Duration timeout) throws InterruptedException {
        Instant limite = Instant.now().plus(timeout);
        Response ultimaResposta = null;

        Thread.sleep(1000);

        while (Instant.now().isBefore(limite)) {
            ultimaResposta = PagamentoBuilder.consultarStatusDaSaga(sagaId)
                    .when()
                    .get(ENDPOINT_STATUS_SAGA)
                    .then()
                    .statusCode(200)
                    .extract()
                    .response();

            String statusAtual = ultimaResposta.jsonPath().getString("status");
            if (statusEsperados.contains(statusAtual)) {
                return ultimaResposta;
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Thread interrompida enquanto aguardava conclusão da Saga", e);
            }
        }

        return ultimaResposta;
    }
}
