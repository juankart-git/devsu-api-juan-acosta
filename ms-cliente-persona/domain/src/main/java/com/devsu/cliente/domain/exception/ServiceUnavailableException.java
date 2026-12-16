package com.devsu.cliente.domain.exception;

/**
 * Una dependencia necesaria (base de datos, broker, ...) no esta disponible
 * o su circuit breaker esta abierto. Se traduce a HTTP 503.
 */
public class ServiceUnavailableException extends DomainException {
    public ServiceUnavailableException(String message) {
        super(message);
    }

    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}

