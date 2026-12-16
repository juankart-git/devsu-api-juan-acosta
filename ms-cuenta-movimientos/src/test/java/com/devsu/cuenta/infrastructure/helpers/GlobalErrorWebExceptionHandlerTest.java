package com.devsu.cuenta.infrastructure.helpers;

import com.devsu.cuenta.domain.exception.*;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class GlobalErrorWebExceptionHandlerTest {
    private final GlobalErrorWebExceptionHandler handler = new GlobalErrorWebExceptionHandler(new ObjectMapper());

    private void check(Throwable error, HttpStatus expected, String message) {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/cuentas"));
        handler.handle(exchange, error).block();
        assertEquals(expected, exchange.getResponse().getStatusCode());
        String body = exchange.getResponse().getBodyAsString().block();
        assertNotNull(body);
        assertTrue(body.contains(message), body);
        assertFalse(body.contains("secreto"), body);
        if (expected == HttpStatus.SERVICE_UNAVAILABLE) {
            assertEquals("15", exchange.getResponse().getHeaders().getFirst("Retry-After"));
        }
    }

    @Test
    void mapsKnownErrors() {
        check(new NotFoundException("no existe"), HttpStatus.NOT_FOUND, "no existe");
        check(new DuplicateResourceException("duplicado"), HttpStatus.CONFLICT, "duplicado");
        check(new BusinessValidationException("invalido"), HttpStatus.BAD_REQUEST, "invalido");
        check(new SaldoNoDisponibleException(), HttpStatus.UNPROCESSABLE_ENTITY, "Saldo no disponible");
        check(new ServiceUnavailableException("no disponible"), HttpStatus.SERVICE_UNAVAILABLE, "no disponible");
        check(new ServerWebInputException("bad json"), HttpStatus.BAD_REQUEST, "Solicitud invalida");
        check(new ResponseStatusException(HttpStatus.METHOD_NOT_ALLOWED), HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed");
        check(new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado"), HttpStatus.FORBIDDEN, "Acceso denegado");
        check(new IllegalArgumentException("parametro invalido"), HttpStatus.BAD_REQUEST, "parametro invalido");
        check(new java.time.DateTimeException("fecha invalida"), HttpStatus.BAD_REQUEST, "fecha invalida");
        check(new DomainException("regla") {}, HttpStatus.UNPROCESSABLE_ENTITY, "regla");
        check(new NotFoundException(""), HttpStatus.NOT_FOUND, "Not Found");
        check(new DataAccessResourceFailureException("db"), HttpStatus.SERVICE_UNAVAILABLE, "Base de datos");
        check(new org.springframework.dao.TransientDataAccessResourceException("db"), HttpStatus.SERVICE_UNAVAILABLE, "Base de datos");
        check(new DuplicateKeyException("SQL secreto"), HttpStatus.CONFLICT, "integridad");
    }

    @Test
    void hidesUnexpectedInternalDetails() {
        check(new IllegalStateException("secreto SQL"), HttpStatus.INTERNAL_SERVER_ERROR, "Error interno");
    }
}
