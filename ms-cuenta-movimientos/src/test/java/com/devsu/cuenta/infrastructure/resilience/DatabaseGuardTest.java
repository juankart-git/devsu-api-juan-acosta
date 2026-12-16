package com.devsu.cuenta.infrastructure.resilience;

import com.devsu.cuenta.domain.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseGuardTest {
    @Test
    void translatesConnectivityFailureButNotDuplicate() {
        var circuit = new ResilienceConfig().databaseCircuitBreaker();
        var guard = new DatabaseGuard(circuit);
        StepVerifier.create(guard.protect(Mono.error(new DataAccessResourceFailureException("down"))))
                .expectError(ServiceUnavailableException.class).verify();
        StepVerifier.create(guard.protect(Flux.error(new DuplicateKeyException("duplicate"))))
                .expectError(DuplicateKeyException.class).verify();
        assertTrue(ConnectivityFailures.isConnectivityFailure(new RuntimeException(new java.io.IOException("down"))));
        assertFalse(ConnectivityFailures.isConnectivityFailure(new IllegalArgumentException("bad")));
        assertEquals(ResilienceConfig.DATABASE_CIRCUIT_BREAKER, circuit.getName());
    }

    @Test
    void openCircuitFailsFastForMonoAndFlux() {
        var circuit = new ResilienceConfig().databaseCircuitBreaker();
        var guard = new DatabaseGuard(circuit);
        circuit.transitionToOpenState();
        assertEquals(CircuitBreaker.State.OPEN, circuit.getState());
        StepVerifier.create(guard.protect(Mono.just("ok"))).expectError(ServiceUnavailableException.class).verify();
        StepVerifier.create(guard.protect(Flux.just("ok"))).expectError(ServiceUnavailableException.class).verify();
    }
}
