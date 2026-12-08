package com.example.demo.config;

import com.example.demo.application.usecase.ConsultarBoletoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConsultarBoletoUseCaseConfig {

    @Bean
    public ConsultarBoletoUseCase consultarBoletoUseCase(){
        return new ConsultarBoletoUseCase();
    }

}
