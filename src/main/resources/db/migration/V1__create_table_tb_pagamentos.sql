CREATE TABLE tb_pagamentos (
    id                  UUID PRIMARY KEY,
    id_conta_pagador    VARCHAR(100) NOT NULL,
    idempotency_key     VARCHAR(128) NOT NULL,
    codigo_normalizado  VARCHAR(48) NOT NULL,
    beneficiario        VARCHAR(255) NOT NULL,
    valor               NUMERIC(19, 2) NOT NULL,
    vencimento          DATE NOT NULL,
    data_hora_pagamento TIMESTAMP NOT NULL,

    CONSTRAINT uk_pagamentos_idempotency_key UNIQUE (idempotency_key)
);