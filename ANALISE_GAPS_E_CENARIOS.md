# Análise de Gaps e Estratégia de Simulação — Case Técnico Boletos + Saga

Este documento compara o estado atual do projeto com os requisitos do **Case Técnico Back-end Sênior (Boletos + Saga)** e apresenta sugestões práticas para simular e testar os cenários exigidos.

---

## 1. O que já está implementado

- **RF01 / RF02 / RF03 (`POST /boletos/consulta`)**: Normalização, validação de código de barras (44 dígitos) e linha digitável (47/48 dígitos) com Módulo 10/11, e retorno de dados extraídos + simulados.
- **RF04 (`POST /pagamentos`)**: Recebe `Idempotency-Key`, verifica duplicidade na tabela `tb_pagamentos`, persiste e inicia a Saga de forma assíncrona via Kafka (`202 Accepted` com header `Location`).
- **RF05 (`GET /pagamentos/{sagaId}`)**: Implementado em `ConsultarStatusController`, consultando o último evento em `saga_eventos` por `sagaId` e retornando `status`, `etapa` e `motivo`.
- **Estrutura da Saga Orquestrada**:
  - `OrquestradorSaga`, `MatrizSaga` e `SagaExecutionController` com transições mapeadas (`RECEBIDO` -> `VALIDADO` -> `SALDO_RESERVADO` -> `LIQUIDACAO_ENVIADA` -> `FINALIZAR` / `COMPENSANDO_SALDO` / `AGUARDANDO_RECONCILIACAO`).
  - Persistência de eventos na tabela `saga_eventos` (`SagaEventoEntity` / `SagaEventoRepository`).
- **Simulação HTTP com WireMock + Resiliência**:
  - `docker-compose.yml` com serviço `wiremock` (porta `8089`) e mappings em `wiremock/mappings/` (`validacao.json`, `saldo.json`, `liquidacao.json`).
  - `WireMockClientConfig` com `RestClient` configurado com `connectTimeout` e `readTimeout` de `2000ms`.
  - `ValidacaoConsumer`, `ReservarSaldoConsumer` e `LiquidacaoConsumer` integrados ao WireMock com:
    - Tratamento de *poison pill* (`EventoDesserializacaoException` / `IllegalArgumentException`) enviando para `<topico>.dlt` + `ack`.
    - Separação entre erro definitivo (`HttpClientErrorException` — range 4xx) e erro transitório (`HttpServerErrorException` — range 5xx).
    - Retry não bloqueante com backoff exponencial (`@RetryableTopic`, 4 tentativas, `1s -> 2s -> 4s`) e `@DltHandler` em validação (`SERVICO_VALIDACAO_PAGAMENTO_INDISPONIVEL`) e saldo (`SERVICO_SALDO_INDISPONIVEL`).
    - Tratamento de timeout (`ResourceAccessException`) na liquidação encaminhando para `AGUARDANDO_RECONCILIACAO`.
- **Collection Insomnia (`collection/saga-boleto`)**: Atualizada com a pasta `Pagamentos (Saga)` cobrindo sucesso, `GET /pagamentos/{sagaId}` e cenários A, B, C e D.

---

## 2. O que está faltando (Gaps)

### 2.1. Requisitos Funcionais e Endpoints
- **RF06 (Compensação e Reconciliação reais)**:
  - `MatrizSaga` já prevê `COMPENSANDO_SALDO -> SALDO_COMPENSAR` e `AGUARDANDO_RECONCILIACAO -> RECONCILIACAO_PENDENTE`, mas os consumers específicos de **compensação de saldo** e **reconciliação de liquidação** ainda não executam a lógica de negócio nem atualizam o estado final (`COMPENSADO` / `CONCLUIDO`).
  - `LiquidacaoConsumer` ainda possui um `TODO` para implementar o `@DltHandler` específico de liquidação (encaminhar para `AGUARDANDO_RECONCILIACAO` sem compensação prematura).
  - `OrquestradorSaga.orquestrarSaga` atualmente só salva o evento se `!sagaEventoRepository.existsByIdempotencyKey(...)`, o que impede o registro de **todas as transições** da Saga na tabela `saga_eventos` (cada etapa deveria gerar um novo registro de evento para rastreabilidade completa).

### 2.2. Requisitos Não Funcionais
- **Idempotência completa**:
  - Em `CriarPagamentoController`, quando a `Idempotency-Key` já existe com o mesmo payload e status diferente de `PROCESSANDO` (ex.: `CONCLUIDO` ou `REJEITADO`), está retornando `409 CONFLICT` em vez de recuperar a operação existente (o case pede: *"mesma Idempotency-Key e mesmo payload devem recuperar a mesma operação; chave repetida com payload divergente deve ser rejeitada"*).
  - Nos consumers Kafka (`ValidacaoConsumer`, `ReservarSaldoConsumer`, `LiquidacaoConsumer`), ainda não há verificação de idempotência para evitar reprocessamento em caso de *redelivery* (Cenário C).
- **Concorrência (Cenário D)**:
  - Embora exista `existsByIdempotencyKey` / `findByIdempotencyKey`, duas requisições simultâneas podem passar pela leitura antes do `save`. É necessário garantir exclusividade via **constraint UNIQUE** no banco (`idempotency_key`) tratando `DataIntegrityViolationException` (ou lock pessimista/distribuído).
- **Resiliência (parcialmente implementado)**:
  - `@RetryableTopic`, backoff exponencial, timeout no `RestClient` e DLT para *poison pills* já estão configurados nos consumers de validação, saldo e liquidação. Falta apenas o `@DltHandler` específico na liquidação e validar o comportamento em testes automatizados.
- **Observabilidade**:
  - Padronizar logs estruturados com `sagaId` e `correlationId` (ex.: via MDC) sem expor dados sensíveis.
- **Testes Automatizados**:
  - Incluir testes unitários e de integração cobrindo validação, transições da Saga, compensação, idempotência/duplicidade e falha/timeout.
- **Documentação (README.md)**:
  - Documentar instruções de execução (`docker-compose up`, Maven), exemplos de chamadas, premissas da simulação e as **decisões arquiteturais** pedidas na Seção 8 do case (Transactional Outbox, Circuit Breaker, Recuperação após reinicialização, Cloud/AWS e Orquestração vs. Coreografia).

---

## 3. Ideias para Simular Validação, Saldo e Liquidação (Sem Mudar Schemas)

Para conseguir testar os **Cenários A, B, C e D** de forma determinística usando os próprios dados da requisição (sem precisar alterar os schemas atuais), você pode adotar regras simples nos consumers:

### A. Simulação por `idContaPagador` ou `codigo` (Determinística)
Nos consumers (`ValidacaoConsumer`, `ReservarSaldoConsumer`, `LiquidacaoConsumer`), inspecione campos já existentes no `SagaEvento` (como `idContaPagador` ou os últimos dígitos do `codigoNormalizado`):

1. **Falha na Validação (`ValidacaoConsumer`)**:
   - Se `codigoNormalizado` terminar em `999` -> lançar exceção de validação -> gera evento `REJEITADO` (`VALIDACAO_PAGAMENTO`).
2. **Saldo Insuficiente (`ReservarSaldoConsumer`)**:
   - Se `idContaPagador` for `"conta-sem-saldo"` (ou valor > R$ 10.000,00) -> gera evento `REJEITADO` (`SALDO_SERVICE`).
3. **Cenário A — Falha Confirmada na Liquidação (`LiquidacaoConsumer`)**:
   - Se `idContaPagador` for `"conta-falha-liquidacao"` (ou código terminar em `001`) -> simula erro definitivo do liquidador -> gera evento `COMPENSANDO_SALDO` (`LIQUIDACAO_SERVICE`) para disparar a compensação do saldo reservado uma única vez.
4. **Cenário B — Timeout / Resposta Perdida na Liquidação (`LiquidacaoConsumer`)**:
   - Se `idContaPagador` for `"conta-timeout-liquidacao"` (ou código terminar em `002`) -> simula `SocketTimeoutException` / ausência de resposta -> **não compensar!** Gera evento `AGUARDANDO_RECONCILIACAO` (`LIQUIDACAO_SERVICE`) e envia para `reconciliacao.pendente`.
   - Um job ou endpoint/consumer de reconciliação consulta o status simulado do liquidador e só então decide entre `CONCLUIDO` ou `COMPENSANDO_SALDO`.

### B. Como testar Cenário C e Cenário D
- **Cenário C (Redelivery / Mensagem Duplicada)**:
  - Reenviar a mesma mensagem no tópico Kafka (ou chamar `POST /pagamentos` novamente com a mesma `Idempotency-Key` e mesmo payload após conclusão) e verificar nos logs/banco que não houve nova reserva, liquidação ou compensação.
- **Cenário D (Requisições Simultâneas)**:
  - Disparar 2+ requisições paralelas (ex.: via `curl` em paralelo ou script/collection runner) com a mesma `Idempotency-Key` e mesmo payload, validando que apenas **1 registro** é criado em `tb_pagamentos` e apenas **1 `sagaId`** é retornado.
