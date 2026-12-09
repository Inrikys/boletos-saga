package com.example.demo.orquestrador.model;

import com.example.demo.shared.enums.OrigemEvento;
import com.example.demo.shared.enums.SagaStatus;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Event {

    private String id;
    private String transactionId;
    private OrigemEvento source;
    private SagaStatus status;


    public String getId() {
        return id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public OrigemEvento getSource() {
        return source;
    }

    public SagaStatus getStatus() {
        return status;
    }

    public String toJson() {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.writeValueAsString(this);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao serializar evento da Saga", e);
        }
    }

    public static Event toEvent(String json) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(json, Event.class);
        } catch (Exception ex) {
            return null;
        }
    }
}
