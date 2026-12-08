package com.example.demo.boleto.adapters.in.web.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DadosExtraidosResponse(BigDecimal valor, LocalDate vencimento) {
}
