package com.bankdp.cuenta.exception;

/**
 * Excepción cuando se intenta crear una cuenta duplicada
 */
public class DuplicateCuentaException extends RuntimeException {
  public DuplicateCuentaException(String message) {
    super(message);
  }
}
