package com.bankdp.cuenta.exception;

/**
 * Excepción cuando una cuenta no es encontrada
 */
public class CuentaNotFoundException extends RuntimeException {
    public CuentaNotFoundException(String message) {
        super(message);
    }
}