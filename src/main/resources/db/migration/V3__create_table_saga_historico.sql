CREATE TABLE saga_eventos (
    id UUID PRIMARY KEY,
    saga_id UUID NOT NULL,
    pagamento_id UUID NOT NULL,
    idempotency_key VARCHAR(255) NOT NULL,
    estado_saga VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    origem_evento VARCHAR(50) NOT NULL,
    payload JSONB NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT uk_saga_eventos_idempotency_key UNIQUE (idempotency_key)
);

CREATE INDEX idx_saga_eventos_saga_id ON saga_eventos (saga_id, criado_em DESC);
CREATE INDEX idx_saga_eventos_pagamento_id ON saga_eventos (pagamento_id);