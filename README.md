## Fluxo da Saga

![CENARIO-FELIZ-1](docs/assets/cenario-feliz.drawio.png)

![CENARIO-FALHA-1](docs/assets/cenario-falha-validacao.drawio.png)

![CENARIO-FALHA-2](docs/assets/cenario-falha-reserva-saldo.drawio.png)

![CENARIO-FALHA-3](docs/assets/cenario-falha-liquidacao.drawio.png)

![CENARIO-FELIZ-2](docs/assets/cenario-timeout-liquidacao-reconciliacao-confirmada.drawio.png)

![MATRIZ-SAGA](docs/assets/matriz-fluxo-saga.drawio.png)

##  Requisitos funcionais obrigatórios

<i><b> RF01 </b>. Receber código de barras (44 dígitos) ou linha digitável (47/48 dígitos), normalizando a entrada e rejeitando formatos inválidos.<br></i>
<i><b>RF02</b> Validar no back-end os dígitos verificadores e as regras aplicáveis ao tipo de boleto (Módulo 10/11 conforme o padrão correspondente); contemplar testes com entradas válidas e inválidas</i>

Foi criado uma annotation para checkar se o tamanho está coerente e realizar a validação do código do boleto

![RF01-RF02](docs/assets/RF01-RF02.png)

### Cenários de teste RF01 e RF02
Módulo 10 — último dígito do 1º bloco alterado de 7 para 8
![MODULO-10](docs/assets/modulo-10.png) <br>

Módulo 11 — 33º dígito alterado de 5 para 6
![MODULO-11](docs/assets/modulo-11.png) <br>

44 dígitos inválido (5º dígito alterado de 5 para 9)
![44-DIGITOS-INVALIDOS](docs/assets/44-digitos-invalidos.png) <br>

Boleto de arrecadação (48 dígitos — último DV do 1º bloco alterado de 8 para 9)
![1-BLOCO-ALTERADO](docs/assets/1-bloco-alterado-de-8-para-9.png) <br>

Tamanho inválido (46 dígitos — apenas 44, 47 ou 48 são permitidos)
![TAMANHO-INVALIDO-46](docs/assets/tamanho-invalido-46.png) <br>

Caracteres não numéricos após normalização (letras no meio do código)
![COM-LETRAS](docs/assets/tamanho-invalido-46.png) <br>

Campo em branco
![CAMPO-EM-BRANCO](docs/assets/campo-em-branco.png) <br><br>

<hr>

<i><b>RF03</b> Expor API para consultar dados simulados do boleto (beneficiário, valor e vencimento), deixando claro o que é extraído do código e o que é retornado por simulação.</i><br><br>
### Cenários de teste RF03
Consulta realizada com sucesso
![CONSULTA-SUCESSO-1](docs/assets/consulta-sucesso-1.png) <br>

Linha digitável - Tam 48 - prefixo 8 módulo 10
![CONSULTA-SUCESSO-2](docs/assets/consulta-sucesso-2.png) <br>

Linha digitável - Formatada com pontos (teste RF01)
![CONSULTA-SUCESSO-3](docs/assets/consulta-sucesso-3.png) <br>

Linha digitável - Tam 47
![CONSULTA-SUCESSO-4](docs/assets/consulta-sucesso-4.png) <br>

Consultar Boleto - Tam 44
![CONSULTA-SUCESSO-5](docs/assets/consulta-sucesso-5.png) <br><br>

<hr>

<i><b>RF04</b> Expor API de confirmação de pagamento com header Idempotency-Key, retornando identificador de operação para acompanhamento assíncrono. </i>
### Cenários de teste RF04

![RF04](docs/assets/RF04.png)

<hr>
<i><b>RF05</b> Expor API de consulta do estado da operação, com status e motivo de falha quando aplicável.</i>

### Cenários de teste RF05
Com sucesso:

![RF05](docs/assets/RF05.png)

Com falha:
![RF05-FALHA](docs/assets/RF05-falha.png)

<hr>

<i><b>RF06</b> Implementar Saga orquestrada com validação, reserva de saldo, envio à liquidação e
compensação de reserva em falha confirmada.</i><br>
### Cenários de teste RF06
### <i>Saga com sucesso:</i>  
Requisição:
![SAGA-SUCESSO-1](docs/assets/saga-sucesso-1.png)
Headers da requisição com chave de idempotencia
![SAGA-SUCESSO-1-headers](docs/assets/saga-sucesso-1-headers.png)<br>

Confirmação do status do pagamento:
![SAGA-SUCESSO-2](docs/assets/saga-sucesso-2.png)<br>

Event Sourcing
![SAGA-SUCESSO-3](docs/assets/saga-sucesso-3.png)<br>

Pagamento
![SAGA-SUCESSO-4](docs/assets/saga-sucesso-4.png)<br><br>


### Saga com falha:
### <i>Saga com falha na validação de pagamento</i><br>
Requisição pagamento:
![SAGA-FALHA-VALIDACAO-1](docs/assets/saga-falha-validacao-1.png)<br>

Requisição buscar status:
![SAGA-FALHA-VALIDACAO-2](docs/assets/saga-falha-validacao-2.png)<br>

Event sourcing:
![SAGA-FALHA-VALIDACAO-3](docs/assets/saga-falha-validacao-3.png)<br>

Pagamento:
![SAGA-FALHA-VALIDACAO-4](docs/assets/saga-falha-validacao-4.png)<br>

### <i>Saga com falha na validação de reserva de saldo</i>
Requisição pagamento:
![SAGA-FALHA-RESERVA-SALDO-1](docs/assets/saga-falha-reserva-saldo-1.png)<br>

Requisição buscar status:
![SAGA-FALHA-RESERVA-SALDO-2](docs/assets/saga-falha-reserva-saldo-2.png)<br>

Event sourcing:
![SAGA-FALHA-RESERVA-SALDO-3](docs/assets/saga-falha-reserva-saldo-3.png)<br>

Pagamento:
![SAGA-FALHA-RESERVA-SALDO-4](docs/assets/saga-falha-reserva-saldo-4.png)<br>

### <i>Saga com falha na validação de liquidacao</i>
Requisição pagamento:
![SAGA-FALHA-LIQUIDACAO-1](docs/assets/saga-falha-liquidacao-1.png)<br>

Requisição buscar status:
![SAGA-FALHA-LIQUIDACAO-2](docs/assets/saga-falha-liquidacao-2.png)<br>

Event sourcing:
![SAGA-FALHA-LIQUIDACAO-3](docs/assets/saga-falha-liquidacao-3.png)<br>

Pagamento:
![SAGA-FALHA-LIQUIDACAO-4](docs/assets/saga-falha-liquidacao-4.png)<br>

### <i>Saga com timout na liquidação, mas com confirmação de conciliação</i>
Requisição pagamento:
![SAGA-TIMOUT-LIQUIDACAO-1](docs/assets/saga-timeout-liquidacao-1.png)<br>

Requisição buscar status:
![SAGA-TIMOUT-LIQUIDACAO-2](docs/assets/saga-timeout-liquidacao-2.png)<br>

Event sourcing:
![SAGA-TIMOUT-LIQUIDACAO-3](docs/assets/saga-timeout-liquidacao-3.png)<br>

Pagamento:
![SAGA-TIMOUT-LIQUIDACAO-4](docs/assets/saga-timeout-liquidacao-4.png)<br>

### <i>Saga com timout na liquidação, mas com confirmação pendente de reconciliação</i>
Requisição pagamento:
![SAGA-TIMOUT-LIQUIDACAO-PENDENTE-1](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-1.png)<br>

Requisição buscar status:
![SAGA-TIMOUT-LIQUIDACAO-PENDENTE-2](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-2.png)<br>

Event sourcing:
![SAGA-TIMOUT-LIQUIDACAO-PENDENTE-3](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-3.png)<br>

Pagamento:
![SAGA-TIMOUT-LIQUIDACAO-PENDENTE-4](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-4.png)<br>

### <i>Saga com timout na liquidação, mas com confirmação de falha na reconciliação</i>
Requisição pagamento:
![SAGA-TIMOUT-LIQUIDACAO-FALHA-CONFIRMADA-1](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-1.png)<br>

Requisição buscar status:
![SAGA-TIMOUT-LIQUIDACAO-FALHA-CONFIRMADA-2](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-2.png)<br>

Event sourcing:
![SAGA-TIMOUT-LIQUIDACAO-FALHA-CONFIRMADA-3](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-3.png)<br>

Pagamento:
![SAGA-TIMOUT-LIQUIDACAO-FALHA-CONFIRMADA-4](docs/assets/saga-timeout-liquidacao-reconciliacao-com-liquidacao-pendente-4.png)<br>



##  Requisitos não funcionais obrigatórios

<i><b>Idempotência: mesma Idempotency-Key e mesmo payload devem recuperar a mesma operação; chave
repetida com payload divergente deve ser rejeitada. Proteger também os consumidores contra
mensagens duplicadas.</b></i>

![SAGA-CHAVE-REPETIDA](docs/assets/chave-repetida.png)<br>

Caso trave o Kafka, e necessita processar pagamentos de onde parou:  
Essa condição dentro de CriarPatamentoController protege
![SAGA-CONTINUAR-PAGAMENTO](docs/assets/continuar-pagamento.png)<br>

e essa condição dentro do OrquestradorSaga protege de duplicação de registros de evento saga registrado
![SAGA-NAO-DUPLICAR-REGISTRO-EVENTO](docs/assets/nao-duplicacao-de-eventos.png)<br>

<i><b>Concorrência</b>: duas solicitações simultâneas com a mesma chave não podem gerar dois pagamentos.
Explicar o mecanismo adotado (transação, constraint, lock ou equivalente).</i>

R: Foi usado o mecanismo de constraint na tabela tb_pagamentos e também na saga_eventos<br> 
<i>tb_pagamentos: src/main/resources/db/migration/V1__create_table_tb_pagamentos.sql</i><br>
<i>saga_eventos: src/main/resources/db/migration/V3__create_table_saga_historico.sql</i>

O postgres garante a consistencia na tabela, coisa que checkar antes de gravar não é capaz de garantir sozinho
pois pode ter concorrencia de threads no mesmo milisegundo executando a mesma coisa.

<i><b>Mensageria</b>: utilizar Kafka ou RabbitMQ e justificar a escolha; demonstrar processamento assíncrono,
tratamento de redelivery e confirmação segura de mensagens.</i>

Para esse tipo de padrão arquitetural, o uso de serviços assincronos é a melhor opção, pois são tolerantes a falha, e 
dependendo do negócio, é a melhor opção quando não é necessário esperar uma resposta imediata.<br><br>
Tem também a vantagem do envio de mensagens em relação a volumetria, onde fica mais difícil para serviços sincronos,
pois em serviços sincronos, só é possível receber a informação se houver recurso disponível para recebe-lá <br><br>
As mensagens ficam armazenadas em offset de partições e lidas quando aplicação estiver saudável.

Evidência de redelivery:
Breakpoint antes de enviar para o próximo tópico
![SAGA-RECEBIDO-PROCESSANDO](docs/assets/recebido-processando.png)<br>

Kafka pausado
![SAGA-KAFKA-PAUSADO](docs/assets/kafka-pausado.png)<br>
![SAGA-KAFKA-LIGADO-NOVAMENTE](docs/assets/retorno-kafka.png)<br>

Kafka conectado novamente à aplicação
![SAGA-KAFKA-PAUSADO](docs/assets/kafka-conectado-novamente.png)<br>


<i><b>Resiliência</b>: definir timeout e retry com limite/backoff para falhas transitórias, diferenciando-as de falhas
definitivas; evitar efeitos financeiros duplicados.</i>

<i><b>Persistência</b>: registrar estado e transições da Saga de modo que o status possa ser consultado após
reinicialização.</i>

<i><b>Testes</b>: incluir testes automatizados de validação, transições, compensação, duplicidade e ao menos um
cenário de falha/timeout.</i>

<i><b>Observabilidade mínima</b>: logs estruturados com identificador de correlação e de Saga, sem exposição
de dados sensíveis.</i>

### Debitos técnicos
- Retry + Backoff em APIs externas
- Circuit Breaker nas APIs
- Incluir métricas com estado
- Testar com ferramentas coerentes para Kafka (Testcontainers, Embbeded Kafka)
- Criar testes unitários
- Criar testes de performance e concorrencia
- Ver trechos de código em comum e evitar duplicidade (DRY)

## Setup
### 1. Requisitos de Linguagem e Ferramentas

Para compilar e executar o projeto, certifique-se de ter as seguintes ferramentas instaladas em seu ambiente:

* **Java (JDK):** Versão **21** (LTS)
* **Gerenciador de Dependências / Build:** **Apache Maven 3.9+** (ou utilize o wrapper `./mvnw` incluído no repositório)
* **Docker & Docker Compose:** Versão recente com suporte à sintaxe `compose` v2+

### Principais Tecnologias da Aplicação
* **Framework:** Spring Boot `3.4.5`
* **Persistência & Migrações:** Spring Data JPA, PostgreSQL Driver e Flyway
* **Mensageria:** Spring for Apache Kafka
* **Documentação da API:** SpringDoc OpenAPI / Swagger UI (`2.8.6`)

---

### 2. Infraestrutura Docker

O arquivo `docker-compose.yml` provisiona toda a infraestrutura de apoio necessária para a execução da Saga:

| Serviço / Container | Imagem | Porta Local | Descrição |
| :--- | :--- | :--- | :--- |
| **`orquestrador-db`** | `postgres:16-alpine` | `5433` | Banco de dados PostgreSQL para persistência de estado e controle do Flyway. |
| **`kafka`** | `apache/kafka:latest` | `9092` | Broker Apache Kafka configurado em modo KRaft (sem Zookeeper). |
| **`redpanda-console`** | `docker.redpanda.com/vectorized/console:latest` | `8081` | Interface web para monitoramento de tópicos, mensagens e consumer groups do Kafka. |
| **`wiremock`** | `wiremock/wiremock:3.9.1` | `8089` | Servidor de mock HTTP para simular integrações externas (mapeamentos em `./wiremock/mappings`). |

---

### 3. Comandos do Docker

Execute os comandos abaixo na raiz do projeto (onde está localizado o `docker-compose.yml`):

### Subir a infraestrutura em segundo plano (detached mode)
```bash
docker compose up -d
```

### Verificar o status e logs dos containers
```bash
# Listar containers em execução
docker compose ps

# Acompanhar logs de todos os serviços
docker compose logs -f

# Acompanhar logs de um serviço específico (ex: kafka ou wiremock)
docker compose logs -f kafka
```

### Parar os containers
```bash
# Para os containers mantendo os volumes (dados do Postgres)
docker compose stop

# Para e remove os containers e a rede
docker compose down

# Para, remove os containers E apaga os volumes (reset completo do banco de dados)
docker compose down -v
```

```bash
# Caso atualize o WireMock
docker compose restart wiremock
```

---

### 4. Como Executar a Aplicação

### Passo 1: Iniciar a infraestrutura
Suba os containers do Docker e aguarde alguns segundos até que o PostgreSQL e o Kafka estejam prontos para receber conexões:
```bash
docker compose up -d
```

### Passo 2: Compilar e rodar o projeto Spring Boot
Você pode iniciar a aplicação utilizando o Maven Wrapper (recomendado) ou sua instalação local do Maven:

**No Linux / macOS:**
```bash
./mvnw spring-boot:run
```

**No Windows (PowerShell / CMD):**
```cmd
mvnw.cmd spring-boot:run
```

*(Opcional)* Para apenas compilar e rodar os testes unitários/integração antes de subir:
```bash
./mvnw clean test
```