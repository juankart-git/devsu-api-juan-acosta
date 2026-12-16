package com.devsu.cuenta.infrastructure.resilience;

import lombok.extern.slf4j.Slf4j;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Slf4j
public class ResilienceConfig {

    public static final String DATABASE_CIRCUIT_BREAKER = "databaseCircuitBreaker";


    @Bean(DATABASE_CIRCUIT_BREAKER)
    CircuitBreaker databaseCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(15))
                .permittedNumberOfCallsInHalfOpenState(3)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                // Solo los fallos de conectividad cuentan: saldo insuficiente, 404, etc. no abren el circuito.
                .recordException(ConnectivityFailures::isConnectivityFailure)
                .build();
        CircuitBreaker circuitBreaker = CircuitBreaker.of(DATABASE_CIRCUIT_BREAKER, config);
        circuitBreaker.getEventPublisher().onStateTransition(event ->
                log.warn("CircuitBreaker '{}' cambio de estado: {}", event.getCircuitBreakerName(), event.getStateTransition()));
        return circuitBreaker;
    }
}

