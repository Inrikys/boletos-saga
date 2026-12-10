package com.example.demo.saldo.producer;

import com.example.demo.shared.dto.SagaEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ReservarSaldoProducer {

    private static final Logger log = LoggerFactory.getLogger(ReservarSaldoProducer.class);

    private final KafkaTemplate<String, SagaEvento> kafkaTemplate;

    @Value("${app.kafka.topics.base-orchestrator}")
    private String orquestradorTopic;

    public ReservarSaldoProducer(KafkaTemplate<String, SagaEvento> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void enviar(SagaEvento sagaEvento) {
        String key = sagaEvento.sagaId().toString();

        try {
            log.info("Enviando evento para o topico {}, com sagaId {}", orquestradorTopic, key);
            kafkaTemplate.send(orquestradorTopic, key, sagaEvento);
        } catch (Exception ex) {
            log.error("Erro ao enviar evento para topico {}, com sagaId {}", orquestradorTopic, key, ex);
            throw new IllegalStateException("Falha ao publicar evento de sucesso em validação de pagamento", ex);
        }
    }

}
