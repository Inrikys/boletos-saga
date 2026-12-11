package com.example.demo.restassured.builders;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class BoletoBuilder {

    private BoletoBuilder() {
    }

    private static RequestSpecification baseRequest(String codigo) {
        String payload = """
                {
                  "codigo": "%s"
                }
                """.formatted(codigo);

        return RestAssured.given()
                .contentType(ContentType.JSON)
                .body(payload);
    }

    // =========================================================================
    // Cenários de sucesso
    // =========================================================================

    public static RequestSpecification consultarBoletoTam44() {
        return baseRequest("34195265300001000007206933477120545331666280");
    }

    public static RequestSpecification linhaDigitavelTam47() {
        return baseRequest("34197206973347712054853316662807526530000100000");
    }

    public static RequestSpecification linhaDigitavelFormatadaComPontosTesteRf01() {
        return baseRequest("34197.20697 33477.120548 53316.662807 5 26530000100000");
    }

    public static RequestSpecification linhaDigitavelTam48Prefixo8Modulo10() {
        return baseRequest("836600000019000000000000000000000000000000000000");
    }

    public static RequestSpecification arrecadacaoCorrespondente44DigitosExtraidoDaLinhaDe48Acima() {
        return baseRequest("83600000015000048100000000001000000000001000");
    }

    // =========================================================================
    // Cenários de erro
    // =========================================================================

    public static RequestSpecification modulo10UltimoDigitoDo1BlocoAlteradoDe7Para8() {
        return baseRequest("34197206983347712054853316662807526530000100000");
    }

    public static RequestSpecification modulo1133DigitoAlteradoDe5Para6() {
        return baseRequest("34197206973347712054853316662807626530000100000");
    }

    public static RequestSpecification codigo44DigitosInvalido5DigitoAlteradoDe5Para9() {
        return baseRequest("34199265300001000007206933477120545331666280");
    }

    public static RequestSpecification boletoDeArrecadacao48DigitosUltimoDvDo1BlocoAlteradoDe8Para9() {
        return baseRequest("836200000019500000481009000000000013000000000013");
    }

    public static RequestSpecification tamanhoInvalido46DigitosForaDe4447Ou48() {
        return baseRequest("3419720697334771205485331666280752653000010000");
    }

    public static RequestSpecification caracteresNaoNumericosAposNormalizacaoLetrasNoMeioDoCodigo() {
        return baseRequest("3419720697334771205485331666280752653000010000A");
    }

    public static RequestSpecification campoEmBrancoVazio() {
        return baseRequest("   ");
    }
}