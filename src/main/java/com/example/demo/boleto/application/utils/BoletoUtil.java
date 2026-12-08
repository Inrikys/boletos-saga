package com.example.demo.boleto.application.utils;

import com.example.demo.boleto.application.domain.DadosCodigo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

public class BoletoUtil {

    private static final LocalDate DATA_BASE_ANTIGA = LocalDate.of(1997, 10, 7);
    private static final LocalDate DATA_BASE_RESET_2025 = LocalDate.of(2025, 2, 22);

    /**
     * Normaliza removendo pontuações comuns de linha digitável (pontos, espaços, hífens).
     * Retorna vazio se contiver letras/símbolos inesperados ou tamanho fora de 44, 47 ou 48.
     */
    public static Optional<String> normalizarCodigo(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            return Optional.empty();
        }
        String semSeparadores = entrada.replaceAll("[.\\s-]", "");
        if (!semSeparadores.matches("\\d+")) {
            return Optional.empty();
        }
        int len = semSeparadores.length();
        if (len != 44 && len != 47 && len != 48) {
            return Optional.empty();
        }
        return Optional.of(semSeparadores);
    }

    public static String converterPara44(String codigoNormalizado) {
        return switch (codigoNormalizado.length()) {
            case 44 -> codigoNormalizado;
            case 47 -> converterLinha47ParaBarras44(codigoNormalizado);
            case 48 -> converterLinha48ParaBarras44(codigoNormalizado);
            default -> throw new IllegalArgumentException("Tamanho inválido: " + codigoNormalizado.length());
        };
    }

    public static String converterLinha47ParaBarras44(String ld) {
        // Banco(0..3) + Moeda(3..4) + DV(32..33) + FatorVenc/Valor(33..47) + CampoLivre1(4..9) + CampoLivre2(10..20) + CampoLivre3(21..31)
        return ld.substring(0, 4)
                + ld.substring(32, 33)
                + ld.substring(33, 47)
                + ld.substring(4, 9)
                + ld.substring(10, 20)
                + ld.substring(21, 31);
    }

    public static String converterLinha48ParaBarras44(String ld) {
        return ld.substring(0, 11)
                + ld.substring(12, 23)
                + ld.substring(24, 35)
                + ld.substring(36, 47);
    }

    // --- ALGORITMOS MÓDULO 10 E MÓDULO 11 ---

    public static int calcularModulo10(String numero) {
        int soma = 0;
        int peso = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int mult = (numero.charAt(i) - '0') * peso;
            soma += (mult > 9) ? (mult / 10) + (mult % 10) : mult;
            peso = (peso == 2) ? 1 : 2;
        }
        int resto = soma % 10;
        return (resto == 0) ? 0 : (10 - resto);
    }

    public static int calcularModulo11Bancario(String numero) {
        int soma = 0;
        int peso = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            soma += (numero.charAt(i) - '0') * peso;
            peso = (peso == 9) ? 2 : peso + 1;
        }
        int resto = soma % 11;
        int dv = 11 - resto;
        return (dv == 0 || dv == 10 || dv == 11) ? 1 : dv;
    }

    public static int calcularModulo11Arrecadacao(String numero) {
        int soma = 0;
        int peso = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            soma += (numero.charAt(i) - '0') * peso;
            peso = (peso == 9) ? 2 : peso + 1;
        }
        int resto = soma % 11;
        if (resto == 0 || resto == 1) return 0;
        if (resto == 10) return 1;
        return 11 - resto;
    }

    private static LocalDate calcularVencimento(int fator) {
        if (fator <= 0) {
            return null;
        }
        return (fator >= 1000)
                ? DATA_BASE_RESET_2025.plusDays(fator - 1000L)
                : DATA_BASE_ANTIGA.plusDays(fator);
    }

    public static DadosCodigo extrairDadosCodigo(String codigoNormalizado) {

        // Converte 47 ou 48 dígitos para o padrão de 44 dígitos
        String cb44 = BoletoUtil.converterPara44(codigoNormalizado);

        // Arrecadação / Concessionária (começa com '8')
        if (cb44.startsWith("8")) {
            long centavos = Long.parseLong(cb44.substring(4, 15));
            BigDecimal valor = centavos > 0
                    ? BigDecimal.valueOf(centavos, 2).setScale(2, RoundingMode.UNNECESSARY)
                    : null;

            return new DadosCodigo(valor, null);
        }

        // Título Bancário (não começa com '8')
        int fatorVencimento = Integer.parseInt(cb44.substring(5, 9));
        long centavos = Long.parseLong(cb44.substring(9, 19));

        LocalDate vencimento = calcularVencimento(fatorVencimento);
        BigDecimal valor = centavos > 0
                ? BigDecimal.valueOf(centavos, 2).setScale(2, RoundingMode.UNNECESSARY)
                : null;

        return new DadosCodigo(valor, vencimento);
    }

}
