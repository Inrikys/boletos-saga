package com.example.demo.boleto.application.ports;

import com.example.demo.boleto.application.domain.Pagamento;

public interface SalvarPagamentoPort {

    void executar(Pagamento pagamento);

}
