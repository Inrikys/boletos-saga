package com.example.demo.shared.entities;

import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.factory.SagaEventoFactory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "saga_eventos")
public class SagaEventoEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "saga_id", nullable = false, updatable = false)
    private UUID sagaId;

    @Column(name = "pagamento_id", updatable = false)
    private UUID pagamentoId;

    @Column(name = "idempotency_key", updatable = false)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_saga", nullable = false, length = 50, updatable = false)
    private EstadoSaga estadoSaga;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30, updatable = false)
    private SagaStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "origem_evento", nullable = false, length = 50, updatable = false)
    private OrigemEvento origemEvento;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", columnDefinition = "jsonb", nullable = false, updatable = false)
    private String payload;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected SagaEventoEntity() {
        // Construtor padrão exigido pelo JPA
    }

    private SagaEventoEntity(
            UUID id,
            UUID sagaId,
            UUID pagamentoId,
            String idempotencyKey,
            EstadoSaga estadoSaga,
            SagaStatus status,
            OrigemEvento origemEvento,
            String payload,
            Instant criadoEm
    ) {
        this.id = id;
        this.sagaId = sagaId;
        this.pagamentoId = pagamentoId;
        this.idempotencyKey = idempotencyKey;
        this.estadoSaga = estadoSaga;
        this.status = status;
        this.origemEvento = origemEvento;
        this.payload = payload;
        this.criadoEm = criadoEm;
    }

    public static SagaEventoEntity fromSagaEvento(SagaEvento sagaEvento) {
        Objects.requireNonNull(sagaEvento, "evento não pode ser nulo");

        UUID pagamentoId = sagaEvento.pagamento() != null
                ? sagaEvento.pagamento().pagamentoId()
                : null;

        String payloadJson = SagaEventoFactory.toJson(sagaEvento);

        return new SagaEventoEntity(
                sagaEvento.id(),
                sagaEvento.sagaId(),
                pagamentoId,
                sagaEvento.idempotencyKey(),
                sagaEvento.estadoSaga(),
                sagaEvento.status(),
                sagaEvento.origemEvento(),
                payloadJson,
                sagaEvento.criadoEm()
        );
    }

    public SagaEvento toSagaEvento() {
        return SagaEventoFactory.fromJson(this.payload);
    }

    public UUID getId() {
        return id;
    }

    public UUID getSagaId() {
        return sagaId;
    }

    public UUID getPagamentoId() {
        return pagamentoId;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public EstadoSaga getEstadoSaga() {
        return estadoSaga;
    }

    public SagaStatus getStatus() {
        return status;
    }

    public OrigemEvento getOrigemEvento() {
        return origemEvento;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}