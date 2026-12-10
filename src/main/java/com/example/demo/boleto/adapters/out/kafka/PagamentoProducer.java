package com.example.demo.boleto.adapters.out.kafka;

import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.ports.SagaPagamentoPort;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.entities.SagaEventoEntity;
import com.example.demo.shared.factory.SagaEventoFactory;
import com.example.demo.shared.repositories.SagaEventoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

@Component
public class PagamentoProducer implements SagaPagamentoPort {

    private static final Logger log = LoggerFactory.getLogger(PagamentoProducer.class);
    private final KafkaTemplate<String, SagaEvento> kafkaTemplate;
    private final SagaEventoRepository sagaEventoRepository;

    @Value("${app.kafka.topics.start-saga}")
    private String startSagaTopic;

    @Value("${app.kafka.topics.base-orchestrator}")
    private String orquestradorTopic;

    public PagamentoProducer(KafkaTemplate<String, SagaEvento> kafkaTemplate, SagaEventoRepository sagaEventoRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.sagaEventoRepository = sagaEventoRepository;
    }

    @Override
    public UUID iniciar(Pagamento pagamento) {
        UUID sagaId = pagamento.getId();
        SagaEvento sagaEvento = SagaEventoFactory.criarEventoInicial(pagamento, sagaId);
        String key = sagaId.toString();

        try {
            log.info("Enviando evento para o topico {}, com pagamento {}", startSagaTopic, pagamento);
            kafkaTemplate.send(startSagaTopic, key, sagaEvento);
            return sagaId;
        } catch (Exception ex) {
            log.error("Erro ao enviar evento para topico {}, com pagamento {}", startSagaTopic, pagamento, ex);
            throw new IllegalStateException("Falha ao publicar evento de início da Saga no Kafka", ex);
        }
    }

    @Override
    public UUID continuar(Pagamento pagamento) {

        SagaEventoEntity ultimoEvento = sagaEventoRepository
                .findFirstBySagaIdOrderByCriadoEmDesc(pagamento.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Nenhum evento da Saga encontrado para o ID: " + pagamento.getId()
                ));

        SagaEvento sagaEvento = ultimoEvento.toSagaEvento();

        try {
            log.info("Enviando evento para o topico {}, com sagaId {}", orquestradorTopic, sagaEvento.sagaId());
            kafkaTemplate.send(orquestradorTopic, sagaEvento.sagaId().toString(), sagaEvento);
            return sagaEvento.sagaId();
        } catch (Exception ex) {
            log.error("Erro ao enviar evento para topico {}, com sagaId {}", startSagaTopic, sagaEvento.sagaId(), ex);
            throw new IllegalStateException("Falha ao publicar evento de início da Saga no Kafka", ex);
        }
    }

}
