package com.example.demo.shared.factory;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.dto.SagaEvento.DadosPagamentoPayload;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public final class SagaEventoFactory {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            // evita que datas sejam serializadas como timestamps numéricos
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);


    private SagaEventoFactory() {
    }

    public static SagaEvento fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new EventoDesserializacaoException("Payload JSON vazio ou nulo", null);
        }
        try {
            return OBJECT_MAPPER.readValue(json, SagaEvento.class);
        } catch (JsonProcessingException e) {
            throw new EventoDesserializacaoException("Erro ao desserializar Evento a partir do JSON", e);
        }
    }

    public static String toJson(SagaEvento evento) {
        try {
            return OBJECT_MAPPER.writeValueAsString(evento);
        } catch (JsonProcessingException e) {
            throw new EventoDesserializacaoException("Erro ao serializar Evento para JSON", e);
        }
    }

    public static SagaEvento criarEventoInicial(Pagamento pagamento, UUID sagaId) {
        Objects.requireNonNull(pagamento, "pagamento é obrigatório");
        Objects.requireNonNull(sagaId, "sagaId é obrigatório");

        DadosPagamentoPayload payload = DadosPagamentoPayload.builder()
                .pagamentoId(pagamento.getId())
                .idContaPagador(pagamento.getIdContaPagador())
                .codigoNormalizado(pagamento.getBoleto().getCodigoNormalizado())
                .beneficiario(pagamento.getBoleto().getBeneficiario())
                .valor(pagamento.getBoleto().getValor())
                .vencimento(pagamento.getBoleto().getVencimento())
                .dataHoraPagamento(pagamento.getDataHoraPagamento())
                .build();

        return SagaEvento.builder()
                .sagaId(sagaId)
                .idempotencyKey(pagamento.getIdempotencyKey())
                .estadoSaga(EstadoSaga.RECEBIDO)
                .status(SagaStatus.PROCESSING)
                .origemEvento(OrigemEvento.BOLETO_SERVICE)
                .pagamento(payload)
                .build();
    }
}