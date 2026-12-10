package com.example.demo.validacao.producer;

import com.example.demo.orquestrador.saga.OrquestradorSaga;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.factory.SagaEventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.UUID;

public class ValidacaoProducer {

    private static final Logger log = LoggerFactory.getLogger(ValidacaoProducer.class);

    private final KafkaTemplate<String, SagaEvento> kafkaTemplate;

    @Value("${app.kafka.topics.base-orchestrator}")
    private String orquestradorTopic;

    public ValidacaoProducer(KafkaTemplate<String, SagaEvento> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sucesso(SagaEvento sagaEvento) {
        SagaEvento eventoBoletoValidado = SagaEventoFactory.criarEventoBoletoValidado(sagaEvento);
        String key = sagaEvento.sagaId().toString();

        try {
            log.info("Enviando evento para o topico {}, com sagaId {}", orquestradorTopic, key);
            kafkaTemplate.send(orquestradorTopic, key, eventoBoletoValidado);
        } catch (Exception ex) {
            log.error("Erro ao enviar evento para topico {}, com sagaId {}", orquestradorTopic, key, ex);

            this.falha(sagaEvento, "Falha ao publicar evento de sucesso em validação de pagamento");
            throw new IllegalStateException("Falha ao publicar evento de sucesso em validação de pagamento", ex);
        }

    }

    public void falha(SagaEvento sagaEvento, String mensagemErro) {
        SagaEvento eventoBoletoValidado = SagaEventoFactory.criarEventoBoletoInvalido(sagaEvento, "Erro validação", mensagemErro);
        String key = sagaEvento.sagaId().toString();

        try {
            log.info("Enviando evento para o topico {}, com sagaId {}", orquestradorTopic, key);
            kafkaTemplate.send(orquestradorTopic, key, eventoBoletoValidado);
        } catch (Exception ex) {
            log.error("Erro ao enviar evento para topico {}, com sagaId {}", orquestradorTopic, key, ex);
            throw new IllegalStateException("Falha ao publicar evento de início da Saga no Kafka", ex);
        }

    }

}
