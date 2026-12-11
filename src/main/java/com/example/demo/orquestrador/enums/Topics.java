package com.example.demo.orquestrador.enums;

public enum Topics {

    START_SAGA("boleto.pagamento.iniciado"),
    BASE_ORCHESTRATOR("boleto.orchestrator"),
    PAGAMENTO_VALIDAR("pagamento.validar"),
    SALDO_RESERVAR("saldo.reservar"),
    SALDO_COMPENSAR("saldo.compensar"),
    LIQUIDACAO_EXECUTAR("liquidacao.executar"),
    RECONCILIACAO_PENDENTE("saga.reconciliacao"),
    FINALIZAR("boleto.orchestrator.finalizado"),
    CONCLUIR_SAGA("boleto.pagamento.finalizado");

    private final String topic;

    Topics(String topic) {
        this.topic = topic;
    }

    public String getTopic() {
        return topic;
    }

}
