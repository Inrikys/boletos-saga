package com.example.demo.boleto.adapters.in.web;

import com.example.demo.boleto.adapters.in.web.request.ConsultaBoletoRequest;
import com.example.demo.boleto.adapters.in.web.response.ConsultaBoletoResponse;
import com.example.demo.boleto.application.domain.Boleto;
import com.example.demo.boleto.application.usecase.ConsultarBoletoUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@RestController
@RequestMapping("/boletos")
@Tag(name = "Boletos", description = "Validação matemática (Módulo 10/11) e consulta de dados do boleto")
public class ConsultarBoletoController {

    private final ConsultarBoletoUseCase consultarBoletoUseCase;

    public ConsultarBoletoController(ConsultarBoletoUseCase consultarBoletoUseCase) {
        this.consultarBoletoUseCase = consultarBoletoUseCase;
    }

    @PostMapping("/consulta")
    public ResponseEntity<ConsultaBoletoResponse> consultar(@Valid @RequestBody ConsultaBoletoRequest request) {

        Optional<String> possivelCodigoNormalizado = request.getCodigoNormalizado();
        String codigoNormalizado = possivelCodigoNormalizado.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Código é obrigatório"));

        Boleto boletoConsultado = consultarBoletoUseCase.executar(codigoNormalizado);

        ConsultaBoletoResponse consultaBoletoResponse = ConsultaBoletoResponse.fromBoleto(boletoConsultado);

        return ResponseEntity.ok(consultaBoletoResponse);
    }

}