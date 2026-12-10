package com.example.demo.boleto.config;

import com.example.demo.boleto.application.ports.SagaPagamentoPort;
import com.example.demo.boleto.application.usecase.ContinuarPagamentoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ContinuarPagamentoUseCaseConfig {

    @Bean
    public ContinuarPagamentoUseCase continuarPagamentoUseCase(SagaPagamentoPort fluxoPagamento) {
        return new ContinuarPagamentoUseCase(fluxoPagamento);
    }

}
