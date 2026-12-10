package com.example.demo.orquestrador.saga;

import com.example.demo.orquestrador.enums.Topics;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.entities.SagaEventoEntity;
import com.example.demo.shared.repositories.SagaEventoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrquestradorSaga {

    private static final Logger log = LoggerFactory.getLogger(OrquestradorSaga.class);

    private final KafkaTemplate<String, SagaEvento> kafkaTemplate;
    private final SagaEventoRepository sagaEventoRepository;
    private final SagaExecutionController sagaExecutionController;

    public OrquestradorSaga(KafkaTemplate<String, SagaEvento> kafkaTemplate, SagaEventoRepository sagaEventoRepository, SagaExecutionController sagaExecutionController) {
        this.kafkaTemplate = kafkaTemplate;
        this.sagaEventoRepository = sagaEventoRepository;
        this.sagaExecutionController = sagaExecutionController;
    }

    public void orquestrarSaga(SagaEvento sagaEvento) {

        if(!sagaEventoRepository.existsByIdempotencyKey(sagaEvento.idempotencyKey())){
            SagaEventoEntity sagaEventoEntity = SagaEventoEntity.fromSagaEvento(sagaEvento);
            sagaEventoRepository.save(sagaEventoEntity);
        }

        Topics topics = sagaExecutionController.obterProximoTopico(sagaEvento);
        kafkaTemplate.send(topics.getTopic(), sagaEvento.sagaId().toString(), sagaEvento);
    }
}