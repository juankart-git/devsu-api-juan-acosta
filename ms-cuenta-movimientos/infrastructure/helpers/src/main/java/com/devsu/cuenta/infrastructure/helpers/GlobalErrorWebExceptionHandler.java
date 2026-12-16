package com.devsu.cuenta.infrastructure.helpers;

import com.devsu.cuenta.domain.constants.DomainMessages;
import com.devsu.cuenta.domain.exception.BusinessValidationException;
import com.devsu.cuenta.domain.exception.DomainException;
import com.devsu.cuenta.domain.exception.DuplicateResourceException;
import com.devsu.cuenta.domain.exception.NotFoundException;
import com.devsu.cuenta.domain.exception.SaldoNoDisponibleException;
import com.devsu.cuenta.domain.exception.ServiceUnavailableException;
import com.devsu.cuenta.infrastructure.constants.ApiConstants;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.Instant;
import java.util.Map;

@Slf4j
@Component
@Order(-2)
public class GlobalErrorWebExceptionHandler implements WebExceptionHandler {

    private final ObjectMapper objectMapper;

    public GlobalErrorWebExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.error(ex);
        }
        String path = exchange.getRequest().getPath().value();
        ErrorInfo info = resolve(ex);
        if (info.status().value() == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            log.warn("Dependencia no disponible en {}: {} ({})", path, info.message(), ex.getClass().getSimpleName());
            response.getHeaders().set(HttpHeaders.RETRY_AFTER, ApiConstants.RETRY_AFTER_SECONDS);
        } else if (info.status().is5xxServerError()) {
            log.error("Unhandled error on {}", path, ex);
        } else {
            log.warn("Request error on {}: {} ({})", path, info.message(), ex.getClass().getSimpleName());
        }

        response.setStatusCode(info.status());
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = Map.of(
                ApiConstants.ERROR_TIMESTAMP, Instant.now().toString(),
                ApiConstants.ERROR_STATUS, info.status().value(),
                ApiConstants.ERROR_ERROR, reasonPhrase(info.status()),
                ApiConstants.ERROR_MESSAGE, info.message(),
                ApiConstants.ERROR_PATH, path
        );
        byte[] bytes = objectMapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }
    private ErrorInfo resolve(Throwable ex) {
        if (ex instanceof NotFoundException) {
            return new ErrorInfo(HttpStatus.NOT_FOUND, messageOrDefault(ex, HttpStatus.NOT_FOUND));
        }
        if (ex instanceof DuplicateResourceException) {
            return new ErrorInfo(HttpStatus.CONFLICT, messageOrDefault(ex, HttpStatus.CONFLICT));
        }
        if (ex instanceof SaldoNoDisponibleException) {
            return new ErrorInfo(HttpStatus.UNPROCESSABLE_ENTITY, DomainMessages.SALDO_NO_DISPONIBLE);
        }
        if (ex instanceof BusinessValidationException || ex instanceof IllegalArgumentException || ex instanceof DateTimeException) {
            return new ErrorInfo(HttpStatus.BAD_REQUEST, messageOrDefault(ex, HttpStatus.BAD_REQUEST));
        }
        if (ex instanceof ServiceUnavailableException) {
            return new ErrorInfo(HttpStatus.SERVICE_UNAVAILABLE, messageOrDefault(ex, HttpStatus.SERVICE_UNAVAILABLE));
        }
        if (ex instanceof DomainException) {
            return new ErrorInfo(HttpStatus.UNPROCESSABLE_ENTITY, messageOrDefault(ex, HttpStatus.UNPROCESSABLE_ENTITY));
        }
        if (ex instanceof ServerWebInputException) {
            return new ErrorInfo(HttpStatus.BAD_REQUEST, ApiConstants.INVALID_REQUEST_MESSAGE);
        }
        if (ex instanceof ResponseStatusException rse) {
            HttpStatusCode code = rse.getStatusCode();
            String reason = rse.getReason();
            return new ErrorInfo(code, reason == null || reason.isBlank() ? reasonPhrase(code) : reason);
        }
        if (ex instanceof DataAccessResourceFailureException || ex instanceof TransientDataAccessResourceException) {
            return new ErrorInfo(HttpStatus.SERVICE_UNAVAILABLE, DomainMessages.DATABASE_UNAVAILABLE);
        }
        if (ex instanceof DataIntegrityViolationException) {
            return new ErrorInfo(HttpStatus.CONFLICT, ApiConstants.DATA_INTEGRITY_MESSAGE);
        }
        return new ErrorInfo(HttpStatus.INTERNAL_SERVER_ERROR, ApiConstants.INTERNAL_ERROR_MESSAGE);
    }

    private String messageOrDefault(Throwable ex, HttpStatus status) {
        return ex.getMessage() == null || ex.getMessage().isBlank() ? status.getReasonPhrase() : ex.getMessage();
    }

    private String reasonPhrase(HttpStatusCode code) {
        HttpStatus resolved = HttpStatus.resolve(code.value());
        return resolved == null ? ApiConstants.UNKNOWN_ERROR : resolved.getReasonPhrase();
    }

    private record ErrorInfo(HttpStatusCode status, String message) {
    }
}