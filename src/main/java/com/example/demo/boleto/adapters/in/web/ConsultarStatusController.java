package com.example.demo.boleto.adapters.in.web;

import com.example.demo.boleto.adapters.in.web.response.ConsultarStatusResponse;
import com.example.demo.shared.dto.SagaEvento;
import com.example.demo.shared.entities.SagaEventoEntity;
import com.example.demo.shared.enums.EstadoSaga;
import com.example.demo.shared.enums.SagaStatus;
import com.example.demo.shared.repositories.SagaEventoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/pagamentos")
public class ConsultarStatusController {

    private final SagaEventoRepository sagaEventoRepository;

    public ConsultarStatusController(SagaEventoRepository sagaEventoRepository) {
        this.sagaEventoRepository = sagaEventoRepository;
    }

    @GetMapping("/{sagaId}")
    public ResponseEntity<ConsultarStatusResponse> consultarStatus(@PathVariable UUID sagaId) {

        SagaEventoEntity ultimoEvento = sagaEventoRepository.findFirstBySagaIdOrderByCriadoEmDesc(sagaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Saga não encontrada para o identificador: " + sagaId
                ));

        SagaEvento evento = ultimoEvento.toSagaEvento();
        String motivo = evento.erro() != null ? evento.erro().mensagem() : null;

        ConsultarStatusResponse response = new ConsultarStatusResponse(
                ultimoEvento.getStatus(),
                ultimoEvento.getEstadoSaga(),
                motivo
        );

        return ResponseEntity.ok(response);
    }
}
