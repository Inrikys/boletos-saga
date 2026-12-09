package com.example.demo.orquestrador.saga;

import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.orquestrador.enums.Topics;

import static com.example.demo.shared.enums.EstadoSaga.*;
import static com.example.demo.shared.enums.OrigemEvento.*;
import static com.example.demo.shared.enums.SagaStatus.*;
import static com.example.demo.orquestrador.enums.Topics.*;


public final class MatrizSaga {

    private MatrizSaga() {}

    public record TransicaoSaga(
            OrigemEvento origem,
            SagaStatus statusEvento,
            EstadoSaga proximoEstadoBanco,
            Topics proximoTopicoKafka
    ) {}

    // Tabela completa da máquina de estados do case (Seção 4 + Cenários A e B)
    public static final TransicaoSaga[] REGRAS_TRANSICAO = {
            // 1. Início -> Validação do Boleto
            new TransicaoSaga(ORCHESTRATOR, SUCCESS, VALIDADO, SALDO_RESERVAR),
            new TransicaoSaga(ORCHESTRATOR, FAIL, REJEITADO, NOTIFY_ENDING),

            // 2. Resposta do Saldo -> Envio para Liquidação (ou Rejeição se sem saldo)
            new TransicaoSaga(SALDO_SERVICE, SUCCESS, LIQUIDACAO_ENVIADA, LIQUIDACAO_EXECUTAR),
            new TransicaoSaga(SALDO_SERVICE, FAIL, REJEITADO, NOTIFY_ENDING),
            new TransicaoSaga(SALDO_SERVICE, COMPENSATED, COMPENSADO, NOTIFY_ENDING),

            // 3. Resposta da Liquidação -> Conclusão, Compensação (Cenário A) ou Reconciliação (Cenário B)
            new TransicaoSaga(LIQUIDACAO_SERVICE, SUCCESS, CONCLUIDO, NOTIFY_ENDING),
            new TransicaoSaga(LIQUIDACAO_SERVICE, FAIL, COMPENSANDO_SALDO, SALDO_COMPENSAR),
            new TransicaoSaga(LIQUIDACAO_SERVICE, TIMEOUT, AGUARDANDO_RECONCILIACAO, RECONCILIACAO_PENDENTE)
    };

}
