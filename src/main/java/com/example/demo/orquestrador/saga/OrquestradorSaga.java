package com.example.demo.orquestrador.saga;

import com.example.demo.shared.dto.SagaEvento;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
public class OrquestradorSaga {

    private final KafkaTemplate<String, SagaEvento> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrquestradorSaga(KafkaTemplate<String, SagaEvento> kafkaTemplate,
                            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void startSaga(SagaEvento sagaEvento) {
        System.out.println(sagaEvento);
    }


    @Transactional
    public void avancarSaga(SagaEvento sagaEvento) {
//        Saga saga = sagaRepository.findById(event.getSagaId())
//                .orElseThrow(() -> new IllegalStateException("Saga não encontrada: " + event.getSagaId()));
//
//        // Garantia terminal: nunca repetir efeitos financeiros
//        if (saga.isTerminal()) {
//            return;
//        }
//
//        // Busca a regra na matriz (equivalente ao SagaExecutionController do seu repo)
        MatrizSaga.TransicaoSaga regra = Arrays.stream(MatrizSaga.REGRAS_TRANSICAO)
                .filter(r -> r.origem() == sagaEvento.origemEvento() && r.statusEvento() == sagaEvento.status())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Transição inválida: source=" + sagaEvento.status() + ", status=" + sagaEvento.status()));
//
//        // 1. Persiste o novo estado e motivo de falha no PostgreSQL (para o GET /pagamentos/{sagaId})
//        saga.atualizarEstado(regra.proximoEstadoBanco(), event.getMotivoFalha());
//        sagaRepository.save(saga);

        // 2. Publica no próximo tópico usando sagaId como key (garante ordem na partição)
        kafkaTemplate.send(regra.proximoTopicoKafka().getTopic(), sagaEvento.sagaId().toString(), sagaEvento);
    }
}