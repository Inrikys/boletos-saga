package com.example.demo.boleto.adapters.in.web;


import com.example.demo.boleto.adapters.in.web.request.CriarPagamentoBoletoRequest;
import com.example.demo.boleto.adapters.out.bd.PagamentoRepository;
import com.example.demo.boleto.adapters.out.bd.entities.PagamentoEntity;
import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.domain.StatusPagamento;
import com.example.demo.boleto.application.usecase.ContinuarPagamentoUseCase;
import com.example.demo.boleto.application.usecase.CriarPagamentoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/pagamentos")
public class CriarPagamentoController {

    private final CriarPagamentoUseCase criarPagamentoUseCase;
    private final ContinuarPagamentoUseCase continuarPagamentoUseCase;
    private final PagamentoRepository pagamentoRepository;

    public CriarPagamentoController(CriarPagamentoUseCase criarPagamentoUseCase, ContinuarPagamentoUseCase continuarPagamentoUseCase, PagamentoRepository pagamentoRepository) {
        this.criarPagamentoUseCase = criarPagamentoUseCase;
        this.continuarPagamentoUseCase = continuarPagamentoUseCase;
        this.pagamentoRepository = pagamentoRepository;
    }

    @PostMapping
    public ResponseEntity<Void> pagar(
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey,
            @Valid @RequestBody CriarPagamentoBoletoRequest request) {

        Optional<PagamentoEntity> possivelPagamento = pagamentoRepository.findByIdempotencyKey(idempotencyKey);

        if (possivelPagamento.isPresent()) {
            PagamentoEntity pagamentoEntity = possivelPagamento.get();

            Pagamento pagamento = request.toPagamento(idempotencyKey);

            boolean mesmoPayload = ehMesmoPayload(pagamentoEntity, pagamento);
            if (mesmoPayload && pagamentoEntity.getStatusPagamento() == StatusPagamento.PROCESSANDO) {

                Pagamento pagamentoEmProcesso = pagamentoEntity.toDomain();
                UUID sagaId = continuarPagamentoUseCase.executar(pagamentoEmProcesso);
                return createResponseEntity(sagaId);
            }

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um pagamento registrado para a chave de idempotência: " + idempotencyKey
            );
        }

        UUID sagaId = criarPagamentoUseCase.executar(request.toPagamento(idempotencyKey));
        return createResponseEntity(sagaId);
    }

    private ResponseEntity<Void> createResponseEntity(UUID sagaId) {
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{sagaId}")
                .buildAndExpand(sagaId)
                .toUri();

        return ResponseEntity.accepted()
                .location(location)
                .build();
    }

    private boolean ehMesmoPayload(PagamentoEntity pagamentoExistente, Pagamento pagamento) {
        return pagamentoExistente.getIdContaPagador().equals(pagamento.getIdContaPagador())
                && pagamentoExistente.getBoleto().getCodigoNormalizado().equals(pagamento.getCodigoNormalizado());
    }
}