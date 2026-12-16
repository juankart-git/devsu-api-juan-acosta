package com.devsu.cliente.infrastructure.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResilienceConfigTest {
    @Test
    void createsDistinctCircuitsAndHandlesTransitions() {
        var config = new ResilienceConfig();
        var db = config.databaseCircuitBreaker();
        var rabbit = config.messagingCircuitBreaker();
        assertEquals(ResilienceConfig.DATABASE_CIRCUIT_BREAKER, db.getName());
        assertEquals(ResilienceConfig.MESSAGING_CIRCUIT_BREAKER, rabbit.getName());
        db.transitionToOpenState(); rabbit.transitionToOpenState();
        assertEquals(CircuitBreaker.State.OPEN, db.getState());
        assertEquals(CircuitBreaker.State.OPEN, rabbit.getState());
    }
}
