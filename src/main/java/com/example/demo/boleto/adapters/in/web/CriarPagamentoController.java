package com.example.demo.boleto.adapters.in.web;


import com.example.demo.boleto.adapters.in.web.request.CriarPagamentoBoletoRequest;
import com.example.demo.boleto.adapters.out.bd.PagamentoRepository;
import com.example.demo.boleto.application.domain.Pagamento;
import com.example.demo.boleto.application.usecase.CriarPagamentoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/pagamentos")
public class CriarPagamentoController {

    private final CriarPagamentoUseCase criarPagamentoUseCase;

    private final PagamentoRepository pagamentoRepository;

    public CriarPagamentoController(CriarPagamentoUseCase criarPagamentoUseCase, PagamentoRepository pagamentoRepository) {
        this.criarPagamentoUseCase = criarPagamentoUseCase;
        this.pagamentoRepository = pagamentoRepository;
    }

    @PostMapping
    public ResponseEntity<Void> pagar(
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey,
            @Valid @RequestBody CriarPagamentoBoletoRequest request) {

        pagamentoRepository.findByIdempotencyKey(idempotencyKey)
                .ifPresent(pagamento -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Já existe um pagamento registrado para a chave de idempotência: " + idempotencyKey
                    );
                });

        UUID sagaId = criarPagamentoUseCase.executar(request.toPagamento(idempotencyKey));

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{sagaId}")
                .buildAndExpand(sagaId)
                .toUri();

        return ResponseEntity.accepted()
                .location(location)
                .build();
    }
}