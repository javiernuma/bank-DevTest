package com.bankdp.client.exception;

/**
 * Excepción cuando se intenta crear un cliente duplicado
 */
public class DuplicateClienteException extends RuntimeException {
    public DuplicateClienteException(String message) {
        super(message);
    }
}