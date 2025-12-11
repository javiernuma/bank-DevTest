package com.bankdp.client.exception;

/**
 * Excepción de validación de negocio
 */
public class BusinessValidationException extends RuntimeException {
    public BusinessValidationException(String message) {
        super(message);
    }
}
