CREATE INDEX IF NOT EXISTS idx_pagamentos_conta ON tb_pagamentos (id_conta_pagador);
CREATE INDEX IF NOT EXISTS idx_pagamentos_codigo ON tb_pagamentos (codigo_normalizado);
CREATE INDEX IF NOT EXISTS idx_pagamentos_idempotency_key ON tb_pagamentos (idempotency_key);