package com.example.demo.boleto.adapters.in.web.validators;

import static com.example.demo.boleto.application.utils.BoletoUtil.*;

public final class CodigoBoletoValidator {

    private CodigoBoletoValidator() {
    }

    public static boolean isValido(String entrada) {
        return normalizarCodigo(entrada)
                .map(CodigoBoletoValidator::validarNormalizado)
                .orElse(false);
    }

    private static boolean validarNormalizado(String codigo) {
        return switch (codigo.length()) {
            case 47 -> validarLinhaDigitavelBancaria(codigo);
            case 48 -> validarLinhaDigitavelArrecadacao(codigo);
            case 44 -> codigo.startsWith("8")
                    ? validarCodigoBarrasArrecadacao(codigo)
                    : validarCodigoBarrasBancario(codigo);
            default -> false;
        };
    }

    // --- TÍTULO BANCÁRIO (47 -> 44 dígitos) ---

    private static boolean validarLinhaDigitavelBancaria(String ld) {
        // Valida os 3 campos com Módulo 10
        if (calcularModulo10(ld.substring(0, 9)) != digitAt(ld, 9)) return false;
        if (calcularModulo10(ld.substring(10, 20)) != digitAt(ld, 20)) return false;
        if (calcularModulo10(ld.substring(21, 31)) != digitAt(ld, 31)) return false;

        // Converte linha digitável (47) para código de barras (44) e valida DV geral (Módulo 11)
        String codigoBarras = converterLinha47ParaBarras44(ld);
        return validarCodigoBarrasBancario(codigoBarras);
    }

    private static boolean validarCodigoBarrasBancario(String cb) {
        int dvInformado = digitAt(cb, 4);
        String semDv = cb.substring(0, 4) + cb.substring(5);
        int dvCalculado = calcularModulo11Bancario(semDv);
        return dvInformado == dvCalculado;
    }

    // --- ARRECADAÇÃO / CONCESSIONÁRIA (48 -> 44 dígitos, prefixo '8') ---

    private static boolean validarLinhaDigitavelArrecadacao(String ld) {
        if (!ld.startsWith("8")) return false;

        char identificadorValor = ld.charAt(2);
        boolean usaMod10 = (identificadorValor == '6' || identificadorValor == '7');
        boolean usaMod11 = (identificadorValor == '8' || identificadorValor == '9');
        if (!usaMod10 && !usaMod11) return false;

        // Valida os 4 blocos de 11 dígitos + 1 DV
        for (int i = 0; i < 4; i++) {
            int inicio = i * 12;
            String bloco = ld.substring(inicio, inicio + 11);
            int dvBloco = digitAt(ld, inicio + 11);
            int esperado = usaMod10 ? calcularModulo10(bloco) : calcularModulo11Arrecadacao(bloco);
            if (dvBloco != esperado) return false;
        }

        String codigoBarras = converterLinha48ParaBarras44(ld);
        return validarCodigoBarrasArrecadacao(codigoBarras);
    }


    private static boolean validarCodigoBarrasArrecadacao(String cb) {
        if (!cb.startsWith("8")) return false;

        char identificadorValor = cb.charAt(2);
        int dvInformado = digitAt(cb, 3);
        String semDv = cb.substring(0, 3) + cb.substring(4);

        int dvCalculado;
        if (identificadorValor == '6' || identificadorValor == '7') {
            dvCalculado = calcularModulo10(semDv);
        } else if (identificadorValor == '8' || identificadorValor == '9') {
            dvCalculado = calcularModulo11Arrecadacao(semDv);
        } else {
            return false;
        }
        return dvInformado == dvCalculado;
    }

    private static int digitAt(String s, int index) {
        return s.charAt(index) - '0';
    }
}

