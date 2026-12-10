package com.example.demo.shared.dto;

import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record SagaEvento(
        UUID id,
        UUID sagaId,
        String idempotencyKey,
        EstadoSaga estadoSaga,
        SagaStatus status,
        OrigemEvento origemEvento,
        DadosPagamentoPayload pagamento,
        ErroEventoPayload erro,
        Instant criadoEm
) {

    public static Builder builder() {
        return new Builder();
    }

    public Builder toBuilder() {
        return new Builder()
                .id(this.id)
                .sagaId(this.sagaId)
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
        private UUID sagaId;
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

        public Builder sagaId(UUID sagaId) {
            this.sagaId = sagaId;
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

        public Builder erro(String codigoErro, String mensagem) {
            this.erro = new ErroEventoPayload(codigoErro, mensagem);
            return this;
        }

        public Builder criadoEm(Instant criadoEm) {
            this.criadoEm = criadoEm;
            return this;
        }

        public SagaEvento build() {
            Objects.requireNonNull(id, "id é obrigatório");
            Objects.requireNonNull(sagaId, "sagaId é obrigatório");
            Objects.requireNonNull(idempotencyKey, "idempotencyKey é obrigatório");
            Objects.requireNonNull(estadoSaga, "estadoSaga é obrigatório");
            Objects.requireNonNull(status, "status é obrigatório");
            Objects.requireNonNull(origemEvento, "origemEvento é obrigatório");
            Objects.requireNonNull(criadoEm, "criadoEm é obrigatório");

            return new SagaEvento(
                    id,
                    sagaId,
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
            String codigoErro,
            String mensagem
    ) {}
}