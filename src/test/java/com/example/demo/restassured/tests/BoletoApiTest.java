package com.example.demo.restassured.tests;

import com.example.demo.restassured.builders.BoletoBuilder;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class BoletoApiTest {

    private static final String ENDPOINT_CONSULTA = "/boletos/consulta";

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = System.getProperty("api.base-url", "http://localhost");
        RestAssured.port = Integer.parseInt(System.getProperty("api.port", "8080"));
    }

    @Nested
    @DisplayName("Cenários de sucesso")
    class CenariosDeSucesso {

        @Test
        @DisplayName("Consultar Boleto - Tam 44")
        void deveConsultarBoletoTam44ComSucesso() {
            BoletoBuilder.consultarBoletoTam44()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(200)
                        .body("codigoNormalizado", equalTo("34195265300001000007206933477120545331666280"))
                        .body("dadosExtraidos", notNullValue())
                        .body("dadosSimulados", notNullValue());
        }

        @Test
        @DisplayName("Linha digitável - Tam 47")
        void deveConsultarLinhaDigitavelTam47ComSucesso() {
            BoletoBuilder.linhaDigitavelTam47()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(200)
                        .body("codigoNormalizado", equalTo("34197206973347712054853316662807526530000100000"))
                        .body("dadosExtraidos", notNullValue())
                        .body("dadosSimulados", notNullValue());
        }

        @Test
        @DisplayName("Linha digitável - Formatada com pontos (teste RF01)")
        void deveNormalizarEConsultarLinhaDigitavelFormatadaComPontos() {
            BoletoBuilder.linhaDigitavelFormatadaComPontosTesteRf01()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(200)
                        .body("codigoNormalizado", equalTo("34197206973347712054853316662807526530000100000"))
                        .body("dadosExtraidos", notNullValue())
                        .body("dadosSimulados", notNullValue());
        }

        @Test
        @DisplayName("Linha digitável - Tam 48 - prefixo 8 módulo 10")
        void deveConsultarLinhaDigitavelTam48Prefixo8Modulo10() {
            BoletoBuilder.linhaDigitavelTam48Prefixo8Modulo10()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(200)
                        .body("codigoNormalizado", equalTo("836600000019000000000000000000000000000000000000"))
                        .body("dadosExtraidos", notNullValue())
                        .body("dadosSimulados", notNullValue());
        }

        @Test
        @DisplayName("Arrecadação correspondente (44 dígitos — extraído da linha de 48 acima)")
        void deveConsultarArrecadacaoCorrespondente44Digitos() {
            BoletoBuilder.arrecadacaoCorrespondente44DigitosExtraidoDaLinhaDe48Acima()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(200)
                        .body("codigoNormalizado", equalTo("83600000015000048100000000001000000000001000"))
                        .body("dadosExtraidos", notNullValue())
                        .body("dadosSimulados", notNullValue());
        }
    }

    @Nested
    @DisplayName("Cenários de erro")
    class CenariosDeErro {

        @Test
        @DisplayName("Módulo 10 — último dígito do 1º bloco alterado de 7 para 8")
        void deveRejeitarQuandoDvModulo10EstiverInvalido() {
            BoletoBuilder.modulo10UltimoDigitoDo1BlocoAlteradoDe7Para8()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }

        @Test
        @DisplayName("Módulo 11 — 33º dígito alterado de 5 para 6")
        void deveRejeitarQuandoDvModulo11EstiverInvalido() {
            BoletoBuilder.modulo1133DigitoAlteradoDe5Para6()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }

        @Test
        @DisplayName("44 dígitos inválido (5º dígito alterado de 5 para 9)")
        void deveRejeitarCodigo44DigitosComDvGeralInvalido() {
            BoletoBuilder.codigo44DigitosInvalido5DigitoAlteradoDe5Para9()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }

        @Test
        @DisplayName("Boleto de arrecadação (48 dígitos — último DV do 1º bloco alterado de 8 para 9)")
        void deveRejeitarBoletoDeArrecadacao48DigitosComDvInvalido() {
            BoletoBuilder.boletoDeArrecadacao48DigitosUltimoDvDo1BlocoAlteradoDe8Para9()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }

        @Test
        @DisplayName("Tamanho inválido (46 dígitos — fora de 44, 47 ou 48)")
        void deveRejeitarCodigoComTamanhoInvalido46Digitos() {
            BoletoBuilder.tamanhoInvalido46DigitosForaDe4447Ou48()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }

        @Test
        @DisplayName("Caracteres não numéricos após normalização (letras no meio do código)")
        void deveRejeitarCodigoComCaracteresNaoNumericos() {
            BoletoBuilder.caracteresNaoNumericosAposNormalizacaoLetrasNoMeioDoCodigo()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }

        @Test
        @DisplayName("Campo em branco / vazio")
        void deveRejeitarCampoEmBrancoOuVazio() {
            BoletoBuilder.campoEmBrancoVazio()
                    .when()
                        .post(ENDPOINT_CONSULTA)
                    .then()
                        .statusCode(400);
        }
    }
}