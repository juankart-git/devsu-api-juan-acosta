package com.devsu.cliente.infrastructure.resilience;

import com.devsu.cliente.domain.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseGuardTest {

    private CircuitBreaker circuitBreaker;
    private DatabaseGuard guard;

    @BeforeEach
    void setUp() {
        circuitBreaker = CircuitBreaker.of("test", CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMinutes(1))
                .recordException(ConnectivityFailures::isConnectivityFailure)
                .build());
        guard = new DatabaseGuard(circuitBreaker);
    }

    @Test
    void shouldTranslateConnectivityFailureToServiceUnavailable() {
        StepVerifier.create(guard.protect(Mono.<String>error(new DataAccessResourceFailureException("down"))))
                .expectError(ServiceUnavailableException.class)
                .verify();
    }

    @Test
    void shouldNotOpenCircuitForBusinessOrDataErrors() {
        for (int i = 0; i < 6; i++) {
            StepVerifier.create(guard.protect(Mono.<String>error(new DuplicateKeyException("dup"))))
                    .expectError(DuplicateKeyException.class)
                    .verify();
        }
        assertEquals(CircuitBreaker.State.CLOSED, circuitBreaker.getState());
    }

    @Test
    void shouldOpenCircuitAndFailFastWhenDatabaseKeepsFailing() {
        for (int i = 0; i < 2; i++) {
            StepVerifier.create(guard.protect(Mono.<String>error(new DataAccessResourceFailureException("down"))))
                    .expectError(ServiceUnavailableException.class)
                    .verify();
        }
        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());

        AtomicInteger subscriptions = new AtomicInteger();
        StepVerifier.create(guard.protect(Mono.fromSupplier(() -> {
                    subscriptions.incrementAndGet();
                    return "ok";
                })))
                .expectError(ServiceUnavailableException.class)
                .verify();
        assertEquals(0, subscriptions.get());
    }
}

