package com.example.demo.boleto.application.usecase;

import com.example.demo.boleto.application.domain.Boleto;

public class ConsultarBoletoUseCase {

    public Boleto executar(String codigo) {
        System.out.println(codigo );

        return new Boleto(codigo, "Henrique Pereira de Sousa");
    }

}
