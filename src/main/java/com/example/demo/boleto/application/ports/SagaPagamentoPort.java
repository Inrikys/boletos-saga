package com.example.demo.boleto.application.ports;

import com.example.demo.boleto.application.domain.Pagamento;

import java.util.UUID;

public interface SagaPagamentoPort {

    UUID iniciar(Pagamento pagamento);
    UUID continuar(Pagamento pagamento);

}
