package com.example.demo.orquestrador.saga;

import com.example.demo.orquestrador.enums.Topics;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;

import java.util.Arrays;

import static com.example.demo.orquestrador.enums.Topics.*;
import static com.example.demo.shared.enums.EstadoSaga.*;
import static com.example.demo.shared.enums.OrigemEvento.*;

public final class MatrizSaga {

    private MatrizSaga() {}

    public record TransicaoSaga(
            OrigemEvento origem,
            EstadoSaga estado,
            Topics proximoTopicoKafka
    ) {}

    // Tabela completa da máquina de estados do case (origem, estadoSaga -> tópico destino)
    public static final TransicaoSaga[] REGRAS_TRANSICAO = {
            // 0. Entrada vinda do Boleto Service (boleto.pagamento.iniciado -> Orquestrador)
            new TransicaoSaga(BOLETO_SERVICE, RECEBIDO, PAGAMENTO_VALIDAR),
            new TransicaoSaga(BOLETO_SERVICE, REJEITADO, NOTIFY_ENDING),

            // 1. Validação do Boleto -> Reserva de Saldo ou Rejeição
            new TransicaoSaga(VALIDACAO_PAGAMENTO, VALIDADO, SALDO_RESERVAR),
            new TransicaoSaga(VALIDACAO_PAGAMENTO, REJEITADO, NOTIFY_ENDING),
            new TransicaoSaga(ORCHESTRATOR, VALIDADO, SALDO_RESERVAR),
            new TransicaoSaga(ORCHESTRATOR, REJEITADO, NOTIFY_ENDING),

            // 2. Resposta do Saldo -> Envio para Liquidação, Rejeição, Reconciliação ou Compensação concluída
            new TransicaoSaga(SALDO_SERVICE, LIQUIDACAO_ENVIADA, LIQUIDACAO_EXECUTAR),
            new TransicaoSaga(SALDO_SERVICE, REJEITADO, NOTIFY_ENDING),
            new TransicaoSaga(SALDO_SERVICE, AGUARDANDO_RECONCILIACAO, RECONCILIACAO_PENDENTE),
            new TransicaoSaga(SALDO_SERVICE, COMPENSADO, NOTIFY_ENDING),

            // 3. Resposta da Liquidação -> Conclusão, Compensação (Cenário A) ou Reconciliação (Cenário B)
            new TransicaoSaga(LIQUIDACAO_SERVICE, CONCLUIDO, NOTIFY_ENDING),
            new TransicaoSaga(LIQUIDACAO_SERVICE, COMPENSANDO_SALDO, SALDO_COMPENSAR),
            new TransicaoSaga(LIQUIDACAO_SERVICE, AGUARDANDO_RECONCILIACAO, RECONCILIACAO_PENDENTE),

            // 4. Retorno do Job/Consumer de Reconciliação (Cenário B resolvido posteriormente)
            new TransicaoSaga(ORCHESTRATOR, COMPENSADO, NOTIFY_ENDING),
            new TransicaoSaga(ORCHESTRATOR, AGUARDANDO_RECONCILIACAO, RECONCILIACAO_PENDENTE)
    };

    public static TransicaoSaga buscarTransicao(OrigemEvento origem, EstadoSaga estado) {
        if (origem == null || estado == null) {
            throw new IllegalArgumentException("OrigemEvento e EstadoSaga são obrigatórios para consultar a MatrizSaga.");
        }

        return Arrays.stream(REGRAS_TRANSICAO)
                .filter(regra -> regra.origem() == origem && regra.estado() == estado)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Transição de Saga não mapeada na MatrizSaga para origem=%s e estado=%s",
                                origem, estado)
                ));
    }
}