package com.example.demo.boleto.config;

import com.example.demo.boleto.application.ports.SagaPagamentoPort;
import com.example.demo.boleto.application.ports.SalvarPagamentoPort;
import com.example.demo.boleto.application.usecase.CriarPagamentoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CriarPagamentoUseCaseConfig {

    @Bean
    public CriarPagamentoUseCase criarPagamentoUseCase(SagaPagamentoPort fluxoPagamento, SalvarPagamentoPort salvarPagamento) {
        return new CriarPagamentoUseCase(fluxoPagamento, salvarPagamento);
    }

}
