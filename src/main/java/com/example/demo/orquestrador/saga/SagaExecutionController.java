package com.example.demo.orquestrador.saga;

import com.example.demo.orquestrador.enums.Topics;
import com.example.demo.orquestrador.saga.MatrizSaga.TransicaoSaga;
import com.example.demo.shared.dto.SagaEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

import static com.example.demo.orquestrador.saga.MatrizSaga.REGRAS_TRANSICAO;

@Component
public class SagaExecutionController {

    private static final Logger log = LoggerFactory.getLogger(SagaExecutionController.class);

    public TransicaoSaga resolverTransicao(SagaEvento evento) {
        if (evento == null || evento.origemEvento() == null || evento.estadoSaga() == null) {
            throw new IllegalArgumentException("Evento, OrigemEvento e EstadoSaga são obrigatórios para a orquestração.");
        }

        TransicaoSaga transicao = buscarTransicaoPorOrigemEEstado(evento);
        registrarEstadoAtualSaga(evento, transicao);
        return transicao;
    }

    public Topics obterProximoTopico(SagaEvento evento) {
        return resolverTransicao(evento).proximoTopicoKafka();
    }

    private TransicaoSaga buscarTransicaoPorOrigemEEstado(SagaEvento evento) {
        return Arrays.stream(REGRAS_TRANSICAO)
                .filter(regra -> corresponde(evento, regra))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        String.format("Transição de Saga não mapeada para origemEvento=%s e estadoSaga=%s",
                                evento.origemEvento(), evento.estadoSaga())
                ));
    }

    private boolean corresponde(SagaEvento evento, TransicaoSaga regra) {
        return evento.origemEvento() == regra.origem()
                && evento.estadoSaga() == regra.estado();
    }

    private void registrarEstadoAtualSaga(SagaEvento evento, TransicaoSaga transicao) {
        switch (evento.estadoSaga()) {
            case RECEBIDO, VALIDADO, LIQUIDACAO_ENVIADA, CONCLUIDO -> log.info(
                    "### SAGA [{}] AVANÇANDO: origem={}, estado={} -> Próximo tópico: {}",
                    evento.sagaId(), evento.origemEvento(), evento.estadoSaga(),
                    transicao.proximoTopicoKafka().getTopic()
            );
            case COMPENSANDO_SALDO, COMPENSADO -> log.warn(
                    "### SAGA [{}] COMPENSANDO: origem={}, estado={} -> Próximo tópico: {}",
                    evento.sagaId(), evento.origemEvento(), evento.estadoSaga(),
                    transicao.proximoTopicoKafka().getTopic()
            );
            case REJEITADO, AGUARDANDO_RECONCILIACAO -> log.error(
                    "### SAGA [{}] REJEITADA/RECONCILIAÇÃO: origem={}, estado={} -> Próximo tópico: {}",
                    evento.sagaId(), evento.origemEvento(), evento.estadoSaga(),
                    transicao.proximoTopicoKafka().getTopic()
            );
        }
    }
}