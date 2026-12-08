package com.example.demo.application.usecase;

import com.example.demo.application.domain.Boleto;

public class ConsultarBoletoUseCase {

    public Boleto executar(String codigo) {
        System.out.println(codigo );

        return new Boleto(codigo, "Henrique Pereira de Sousa");
    }

}
