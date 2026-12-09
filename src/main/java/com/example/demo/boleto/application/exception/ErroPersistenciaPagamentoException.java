package com.example.demo.boleto.application.exception;

public class ErroPersistenciaPagamentoException extends RuntimeException {
    public ErroPersistenciaPagamentoException(String message, Throwable cause) {
        super(message, cause);
    }
}