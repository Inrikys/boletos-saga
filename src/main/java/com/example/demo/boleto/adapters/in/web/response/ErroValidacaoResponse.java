package com.example.demo.boleto.adapters.in.web.response;

import java.util.List;

public record ErroValidacaoResponse(
        int status,
        String mensagem,
        List<String> erros
) {}
