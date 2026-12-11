# Setup

#  Requisitos funcionais obrigatórios

<b> RF01. Receber código de barras (44 dígitos) ou linha digitável (47/48 dígitos), normalizando a entrada e rejeitando formatos inválidos.</b>
<b>RF02. Validar no back-end os dígitos verificadores e as regras aplicáveis ao tipo de boleto (Módulo 10/11 conforme o padrão correspondente); contemplar testes com entradas válidas e inválidas</b>

Foi criado uma annotation para checkar se o tamanho está coerente e realizar a validação do código do boleto

![RF01-RF02](docs/assets/RF01-RF02.png)

Evidências:


.
• RF03. Expor API para consultar dados simulados do boleto (beneficiário, valor e vencimento), deixando
claro o que é extraído do código e o que é retornado por simulação.
• RF04. Expor API de confirmação de pagamento com header Idempotency-Key, retornando identificador
de operação para acompanhamento assíncrono.
• RF05. Expor API de consulta do estado da operação, com status e motivo de falha quando aplicável.
1
Case técnico | Back-end Sênior | Boletos + Saga
• RF06. Implementar Saga orquestrada com validação, reserva de saldo, envio à liquidação e
compensação de reserva em falha confirmada.