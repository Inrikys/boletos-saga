package com.example.demo.boleto.application.exception;

public class PagamentoDuplicadoException extends RuntimeException {
    public PagamentoDuplicadoException(String message, Throwable cause) {
        super(message, cause);
    }
}
