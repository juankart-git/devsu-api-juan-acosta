package com.devsu.cliente.infrastructure.resilience;

import com.devsu.cliente.domain.constants.DomainMessages;
import com.devsu.cliente.domain.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Protege las llamadas a la base de datos con timeout + circuit breaker.
 * Fallback: cualquier caida o circuito abierto se traduce a {@link ServiceUnavailableException} (HTTP 503).
 */
@Component
public class DatabaseGuard {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final CircuitBreaker circuitBreaker;

    public DatabaseGuard(@Qualifier(ResilienceConfig.DATABASE_CIRCUIT_BREAKER) CircuitBreaker circuitBreaker) {
        this.circuitBreaker = circuitBreaker;
    }

    public <T> Mono<T> protect(Mono<T> source) {
        return source
                .timeout(TIMEOUT)
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .onErrorMap(this::translate);
    }

    public <T> Flux<T> protect(Flux<T> source) {
        return source
                .timeout(TIMEOUT)
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .onErrorMap(this::translate);
    }

    private Throwable translate(Throwable error) {
        if (error instanceof CallNotPermittedException || ConnectivityFailures.isConnectivityFailure(error)) {
            return new ServiceUnavailableException(DomainMessages.DATABASE_UNAVAILABLE, error);
        }
        return error;
    }
}