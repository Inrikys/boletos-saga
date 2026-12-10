-- Garantir exclusividade de etapa
ALTER TABLE saga_eventos
    ADD CONSTRAINT uk_saga_eventos_idempotency_key UNIQUE (idempotency_key);