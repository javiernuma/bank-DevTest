package com.bankdp.client.exception;

/**
 * Excepción cuando un cliente no es encontrado
 */
public class ClienteNotFoundException extends RuntimeException {
    public ClienteNotFoundException(String message) {
        super(message);
    }
}
