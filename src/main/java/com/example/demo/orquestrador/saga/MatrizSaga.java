package com.example.demo.orquestrador.saga;

import com.example.demo.orquestrador.enums.Topics;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.OrigemEvento;

import java.util.Arrays;

import static com.example.demo.orquestrador.enums.Topics.*;
import static com.example.demo.orquestrador.enums.Topics.CONCLUIR_SAGA;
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

            new TransicaoSaga(BOLETO_SERVICE, RECEBIDO, PAGAMENTO_VALIDAR),
            new TransicaoSaga(BOLETO_SERVICE, REJEITADO, FINALIZAR),

            new TransicaoSaga(VALIDACAO_PAGAMENTO, VALIDADO, SALDO_RESERVAR),
            new TransicaoSaga(VALIDACAO_PAGAMENTO, REJEITADO, FINALIZAR),

            new TransicaoSaga(SALDO_SERVICE, SALDO_RESERVADO, LIQUIDACAO_EXECUTAR),
            new TransicaoSaga(SALDO_SERVICE, REJEITADO, FINALIZAR),
            new TransicaoSaga(SALDO_SERVICE, SALDO_COMPENSADO, FINALIZAR),
            new TransicaoSaga(SALDO_SERVICE, SALDO_COMPENSADO_FALHOU, RECONCILIACAO_PENDENTE),

            new TransicaoSaga(LIQUIDACAO_SERVICE, LIQUIDACAO_ENVIADA, FINALIZAR),
            new TransicaoSaga(LIQUIDACAO_SERVICE, LIQUIDACAO_FALHOU, SALDO_COMPENSAR),
            new TransicaoSaga(LIQUIDACAO_SERVICE, LIQUIDACAO_INDETERMINADA, RECONCILIACAO_PENDENTE),
            new TransicaoSaga(LIQUIDACAO_SERVICE, AGUARDANDO_RECONCILIACAO, FINALIZAR),

            new TransicaoSaga(ORCHESTRATOR, CONCLUIDO, CONCLUIR_SAGA),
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