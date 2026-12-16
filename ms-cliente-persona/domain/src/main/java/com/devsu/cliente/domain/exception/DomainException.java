package com.devsu.cliente.domain.exception;

/**
 * Raiz de la jerarquia de excepciones controladas del dominio.
 * La capa de infraestructura traduce cada subtipo a su codigo HTTP.
 */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}

