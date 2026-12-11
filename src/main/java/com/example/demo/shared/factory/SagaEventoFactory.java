package com.example.demo.shared.factory;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.dto.SagaEvento.DadosPagamentoPayload;
import com.example.demo.shared.dto.SagaEvento.ErroEventoPayload;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.exception.EventoDesserializacaoException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.stereotype.Component;

import java.time.Instant;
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

    // --- 1. INÍCIO DA SAGA (BOLETO_SERVICE -> boleto.pagamento.iniciado) ---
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
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .idempotencyKey(sagaId + ":" + EstadoSaga.RECEBIDO)
                .estadoSaga(EstadoSaga.RECEBIDO)
                .status(SagaStatus.PROCESSING)
                .origemEvento(OrigemEvento.BOLETO_SERVICE)
                .pagamento(payload)
                .criadoEm(Instant.now())
                .build();
    }

    public static SagaEvento criarEventoBoletoValidado(SagaEvento anterior) {
        return transicaoSucesso(anterior, EstadoSaga.VALIDADO, SagaStatus.PROCESSING, OrigemEvento.VALIDACAO_PAGAMENTO);
    }

    public static SagaEvento criarEventoBoletoInvalido(SagaEvento anterior, String codigoErro, String mensagemErro) {
        return transicaoComMensagem(anterior, EstadoSaga.REJEITADO, SagaStatus.FAIL, OrigemEvento.VALIDACAO_PAGAMENTO, codigoErro, mensagemErro);
    }

    // --- 3. RESERVA DE SALDO ---
    public static SagaEvento criarEventoSaldoReservado(SagaEvento anterior) {
        return transicaoSucesso(anterior, EstadoSaga.SALDO_RESERVADO, SagaStatus.PROCESSING, OrigemEvento.SALDO_SERVICE);
    }

    public static SagaEvento criarEventoFalhaReservaSaldo(SagaEvento anterior, String codigoErro, String mensagemErro) {
        return transicaoComMensagem(anterior, EstadoSaga.REJEITADO, SagaStatus.FAIL, OrigemEvento.SALDO_SERVICE, codigoErro, mensagemErro);
    }

    public static SagaEvento criarEventoSaldoCompensado(SagaEvento anterior) {

        String codigoErro = null;
        String mensagemErro = null;

        if (!Objects.isNull(anterior.erro())) {
            codigoErro = anterior.erro().codigoErro();
            mensagemErro = anterior.erro().mensagem();
        }

        return transicaoComMensagem(anterior, EstadoSaga.SALDO_COMPENSADO, SagaStatus.COMPENSATED, OrigemEvento.SALDO_SERVICE,  codigoErro, mensagemErro);
    }

    public static SagaEvento criarEventoFalhaSaldoCompensado(SagaEvento anterior, String codigoErro, String mensagemErro) {
        return transicaoComMensagem(anterior, EstadoSaga.SALDO_COMPENSADO_FALHOU, SagaStatus.FAIL, OrigemEvento.SALDO_SERVICE, codigoErro, mensagemErro);
    }

    // --- 4. LIQUIDAÇÃO BANCÁRIA ---
    public static SagaEvento criarEventoBoletoLiquidado(SagaEvento anterior) {
        return transicaoSucesso(anterior, EstadoSaga.LIQUIDACAO_ENVIADA, SagaStatus.SUCCESS, OrigemEvento.LIQUIDACAO_SERVICE);
    }

    public static SagaEvento criarEventoFalhaLiquidacao(SagaEvento anterior, String codigoErro, String mensagemErro) {
        return transicaoComMensagem(anterior, EstadoSaga.LIQUIDACAO_FALHOU, SagaStatus.FAIL, OrigemEvento.LIQUIDACAO_SERVICE, codigoErro, mensagemErro);
    }

    public static SagaEvento criarEventoBoletoLiquidadoConfirmadoReconciliacao(SagaEvento anterior) {
        return transicaoSucesso(anterior, EstadoSaga.RECONCILIACAO_CONFIMADA_LIQUIDADO, SagaStatus.SUCCESS, OrigemEvento.LIQUIDACAO_SERVICE);
    }

    public static SagaEvento criarEventoBoletoFalhaLiquidadoConfirmadoReconciliacao(SagaEvento anterior, String codigoErro, String mensagemErro) {
        return transicaoComMensagem(anterior, EstadoSaga.RECONCILIACAO_CONFIMADA_FALHA_LIQUIDACAO, SagaStatus.FAIL, OrigemEvento.LIQUIDACAO_SERVICE, codigoErro, mensagemErro);
    }

    // --- 6. ENCERRAMENTO DA SAGA ---
    public static SagaEvento finalizarSaga(SagaEvento anterior) {

        String codigoErro = null;
        String mensagemErro = null;

        if (!Objects.isNull(anterior.erro())) {
            codigoErro = anterior.erro().codigoErro();
            mensagemErro = anterior.erro().mensagem();
        }

        return transicaoComMensagem(anterior, EstadoSaga.CONCLUIDO, anterior.status(), OrigemEvento.ORCHESTRATOR, codigoErro, mensagemErro);
    }

    // --- 7. RECONCILIAÇÃO / TIMEOUT (saga.reconciliacao) ---
    public static SagaEvento criarEventoLiquidacaoTimeout(SagaEvento anterior) {
        return transicaoComMensagem(
                anterior,
                EstadoSaga.LIQUIDACAO_INDETERMINADA,
                SagaStatus.TIMEOUT,
                OrigemEvento.LIQUIDACAO_SERVICE,
                "TIMEOUT_LIQUIDACAO",
                "Tempo limite excedido aguardando retorno da etapa: " + anterior.estadoSaga()
        );
    }

    public static SagaEvento criarEventoAguardandoReconciliacao(SagaEvento anterior) {
        return transicaoComMensagem(
                anterior,
                EstadoSaga.AGUARDANDO_RECONCILIACAO,
                SagaStatus.TO_RECONCILE,
                OrigemEvento.LIQUIDACAO_SERVICE,
                "TIMEOUT_LIQUIDACAO",
                "Tempo limite excedido aguardando retorno da etapa: " + anterior.estadoSaga()
        );
    }

    // --- HELPERS INTERNOS ---
    private static SagaEvento transicaoSucesso(SagaEvento anterior,
                                               EstadoSaga proximoEstado,
                                               SagaStatus status,
                                               OrigemEvento origem) {
        Objects.requireNonNull(anterior, "evento anterior é obrigatório");

        return SagaEvento.builder()
                .id(UUID.randomUUID())
                .sagaId(anterior.sagaId())
                .idempotencyKey(gerarChaveEtapa(anterior.sagaId(), proximoEstado))
                .estadoSaga(proximoEstado)
                .status(status)
                .origemEvento(origem)
                .pagamento(anterior.pagamento())
                .criadoEm(Instant.now())
                .build();
    }

    private static SagaEvento transicaoComMensagem(SagaEvento anterior,
                                                   EstadoSaga proximoEstado,
                                                   SagaStatus status,
                                                   OrigemEvento origem,
                                                   String codigoErro,
                                                   String mensagemErro) {
        Objects.requireNonNull(anterior, "evento anterior é obrigatório");
        ErroEventoPayload erroPayload = new ErroEventoPayload(codigoErro, mensagemErro);

        return SagaEvento.builder()
                .id(UUID.randomUUID())
                .sagaId(anterior.sagaId())
                .idempotencyKey(gerarChaveEtapa(anterior.sagaId(), proximoEstado))
                .estadoSaga(proximoEstado)
                .status(status)
                .origemEvento(origem)
                .pagamento(anterior.pagamento())
                .erro(erroPayload)
                .criadoEm(Instant.now())
                .build();
    }

    private static String gerarChaveEtapa(UUID sagaId, EstadoSaga estado) {
        return sagaId + ":" + estado.name();
    }
}