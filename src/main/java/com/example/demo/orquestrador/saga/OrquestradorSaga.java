package com.example.demo.orquestrador.saga;

import com.example.demo.orquestrador.model.Event;
import com.example.demo.orquestrador.repository.SagaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
public class OrquestradorSaga {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OrquestradorSaga(KafkaTemplate<String, String> kafkaTemplate,
                            ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void startSaga(Event event) {
        System.out.println(event);
    }


    @Transactional
    public void avancarSaga(Event event) {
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
                .filter(r -> r.origem() == event.getSource() && r.statusEvento() == event.getStatus())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Transição inválida: source=" + event.getSource() + ", status=" + event.getStatus()));
//
//        // 1. Persiste o novo estado e motivo de falha no PostgreSQL (para o GET /pagamentos/{sagaId})
//        saga.atualizarEstado(regra.proximoEstadoBanco(), event.getMotivoFalha());
//        sagaRepository.save(saga);

        // 2. Publica no próximo tópico usando sagaId como key (garante ordem na partição)
        kafkaTemplate.send(regra.proximoTopicoKafka().getTopic(), event.getTransactionId().toString(), event.toJson());
    }

    private String toJson(Event event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao serializar evento da Saga", e);
        }
    }
}