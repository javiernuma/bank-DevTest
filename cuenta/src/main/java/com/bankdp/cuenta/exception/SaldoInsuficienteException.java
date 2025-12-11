package com.bankdp.cuenta.exception;

/**
 * Excepción cuando el saldo es insuficiente para un retiro
 */
public class SaldoInsuficienteException extends RuntimeException {
  public SaldoInsuficienteException(String message) {
    super(message);
  }
}
