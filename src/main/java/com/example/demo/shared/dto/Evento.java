package com.example.demo.shared.dto;

import com.example.demo.orquestrador.model.Event;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record Evento(
        UUID id,
        UUID correlationId,
        String idempotencyKey,
        EstadoSaga estadoSaga,
        SagaStatus status,
        OrigemEvento origemEvento,
        DadosPagamentoPayload pagamento,
        ErroEventoPayload erro,
        Instant criadoEm
) {

    // TODO: Tratar exception
    public static Evento fromJson(String json) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(json, Evento.class);
        } catch (Exception ex) {
            return null;
        }
    }

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .id(this.id)
                .correlationId(this.correlationId)
                .idempotencyKey(this.idempotencyKey)
                .estadoSaga(this.estadoSaga)
                .status(this.status)
                .origemEvento(this.origemEvento)
                .pagamento(this.pagamento)
                .erro(this.erro)
                .criadoEm(this.criadoEm);
    }

    public static final class Builder {
        private UUID id = UUID.randomUUID();
        private UUID correlationId;
        private String idempotencyKey;
        private EstadoSaga estadoSaga;
        private SagaStatus status;
        private OrigemEvento origemEvento;
        private DadosPagamentoPayload pagamento;
        private ErroEventoPayload erro;
        private Instant criadoEm = Instant.now();

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder correlationId(UUID correlationId) {
            this.correlationId = correlationId;
            return this;
        }

        public Builder idempotencyKey(String idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public Builder estadoSaga(EstadoSaga estadoSaga) {
            this.estadoSaga = estadoSaga;
            return this;
        }

        public Builder status(SagaStatus status) {
            this.status = status;
            return this;
        }

        public Builder origemEvento(OrigemEvento origemEvento) {
            this.origemEvento = origemEvento;
            return this;
        }

        public Builder pagamento(DadosPagamentoPayload pagamento) {
            this.pagamento = pagamento;
            return this;
        }

        public Builder erro(ErroEventoPayload erro) {
            this.erro = erro;
            return this;
        }

        public Builder erro(String codigo, String mensagem) {
            this.erro = new ErroEventoPayload(codigo, mensagem);
            return this;
        }

        public Builder criadoEm(Instant criadoEm) {
            this.criadoEm = criadoEm;
            return this;
        }

        public Evento build() {
            Objects.requireNonNull(id, "id é obrigatório");
            Objects.requireNonNull(correlationId, "correlationId é obrigatório");
            Objects.requireNonNull(estadoSaga, "estadoSaga é obrigatório");
            Objects.requireNonNull(status, "status é obrigatório");
            Objects.requireNonNull(origemEvento, "origemEvento é obrigatório");
            Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");

            return new Evento(
                    id,
                    correlationId,
                    idempotencyKey,
                    estadoSaga,
                    status,
                    origemEvento,
                    pagamento,
                    erro,
                    criadoEm
            );
        }
    }

    public record DadosPagamentoPayload(
            UUID pagamentoId,
            String idContaPagador,
            String codigoNormalizado,
            String beneficiario,
            BigDecimal valor,
            LocalDate vencimento,
            LocalDateTime dataHoraPagamento
    ) {
        public static Builder builder() {
            return new Builder();
        }

        public static final class Builder {
            private UUID pagamentoId;
            private String idContaPagador;
            private String codigoNormalizado;
            private String beneficiario;
            private BigDecimal valor;
            private LocalDate vencimento;
            private LocalDateTime dataHoraPagamento;

            private Builder() {
            }

            public Builder pagamentoId(UUID pagamentoId) {
                this.pagamentoId = pagamentoId;
                return this;
            }

            public Builder idContaPagador(String idContaPagador) {
                this.idContaPagador = idContaPagador;
                return this;
            }

            public Builder codigoNormalizado(String codigoNormalizado) {
                this.codigoNormalizado = codigoNormalizado;
                return this;
            }

            public Builder beneficiario(String beneficiario) {
                this.beneficiario = beneficiario;
                return this;
            }

            public Builder valor(BigDecimal valor) {
                this.valor = valor;
                return this;
            }

            public Builder vencimento(LocalDate vencimento) {
                this.vencimento = vencimento;
                return this;
            }

            public Builder dataHoraPagamento(LocalDateTime dataHoraPagamento) {
                this.dataHoraPagamento = dataHoraPagamento;
                return this;
            }

            public DadosPagamentoPayload build() {
                return new DadosPagamentoPayload(
                        pagamentoId,
                        idContaPagador,
                        codigoNormalizado,
                        beneficiario,
                        valor,
                        vencimento,
                        dataHoraPagamento
                );
            }
        }
    }

    public record ErroEventoPayload(
            String codigo,
            String mensagem
    ) {}
}