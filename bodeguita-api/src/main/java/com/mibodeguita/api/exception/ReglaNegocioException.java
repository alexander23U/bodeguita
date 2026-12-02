package com.mibodeguita.api.exception;

/** Violación de una regla del negocio (stock insuficiente, duplicados, etc.). Se traduce a HTTP 409. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
