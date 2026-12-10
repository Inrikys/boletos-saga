package com.example.demo.boleto.adapters.in.web.response;

import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.SagaStatus;

public record ConsultarStatusResponse(
        SagaStatus status,
        EstadoSaga etapa,
        String motivo
) {}
