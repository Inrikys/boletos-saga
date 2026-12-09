package com.example.demo.boleto.adapters.out.kafka;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.ports.SagaPagamentoPort;
import com.example.demo.shared.dto.Evento;
import com.example.demo.shared.factory.EventoFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PagamentoProducer implements SagaPagamentoPort {

    private static final Logger log = LoggerFactory.getLogger(PagamentoProducer.class);
    private final KafkaTemplate<String, Evento> kafkaTemplate;

    @Value("${app.kafka.topics.start-saga}")
    private String startSagaTopic;

    public PagamentoProducer(KafkaTemplate<String, Evento> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public UUID iniciar(Pagamento pagamento) {
        UUID correlationId = UUID.randomUUID();
        Evento evento = EventoFactory.criarEventoInicial(pagamento, correlationId);
        String key = correlationId.toString();

        try {
            log.info("Enviando evento para o topico {}, com pagamento {}", startSagaTopic, pagamento);
            kafkaTemplate.send(startSagaTopic, key, evento);
            return correlationId;
        } catch (Exception ex) {
            log.error("Erro ao enviar evento para topico {}, com pagamento {}", startSagaTopic, pagamento, ex);
            throw new IllegalStateException("Falha ao publicar evento de início da Saga no Kafka", ex);
        }
    }

}
