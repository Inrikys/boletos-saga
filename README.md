# Setup

##  Requisitos funcionais obrigatórios

<i><b> RF01 </b>. Receber código de barras (44 dígitos) ou linha digitável (47/48 dígitos), normalizando a entrada e rejeitando formatos inválidos.<br></i>
<i><b>RF02</b> Validar no back-end os dígitos verificadores e as regras aplicáveis ao tipo de boleto (Módulo 10/11 conforme o padrão correspondente); contemplar testes com entradas válidas e inválidas</i>

Foi criado uma annotation para checkar se o tamanho está coerente e realizar a validação do código do boleto

![RF01-RF02](docs/assets/RF01-RF02.png)

<b>Evidências:</b> <br>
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
![CAMPO-EM-BRANCO](docs/assets/campo-em-branco.png) <br>



<i><b>RF03</b> Expor API para consultar dados simulados do boleto (beneficiário, valor e vencimento), deixando claro o que é extraído do código e o que é retornado por simulação.</i><br><br>
<i><b>RF04</b> Expor API de confirmação de pagamento com header Idempotency-Key, retornando identificador de operação para acompanhamento assíncrono. </i><br><br>
<i><b>RF05</b> Expor API de consulta do estado da operação, com status e motivo de falha quando aplicável.</i>


<i><b>RF06</b> Implementar Saga orquestrada com validação, reserva de saldo, envio à liquidação e
compensação de reserva em falha confirmada.</i><br>
Cenários de teste:  
Saga realizado com sucesso  

Requisição:
![SAGA-SUCESSO-1](docs/assets/saga-sucesso-1.png)

Confirmação do status do pagamento:
![SAGA-SUCESSO-2](docs/assets/saga-sucesso-2.png)

Event Sourcing
![SAGA-SUCESSO-3](docs/assets/saga-sucesso-3.png)

Pagamento
![SAGA-SUCESSO-4](docs/assets/saga-sucesso-4.png)

Saga com falha na confirmação de 