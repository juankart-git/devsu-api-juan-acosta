package com.devsu.cliente.infrastructure.resilience;

import lombok.extern.slf4j.Slf4j;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Duration;

@Configuration
@EnableScheduling
@Slf4j
public class ResilienceConfig {

    public static final String DATABASE_CIRCUIT_BREAKER = "databaseCircuitBreaker";
    public static final String MESSAGING_CIRCUIT_BREAKER = "messagingCircuitBreaker";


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
                // Solo los fallos de conectividad cuentan: duplicados, 404, etc. no abren el circuito.
                .recordException(ConnectivityFailures::isConnectivityFailure)
                .build();
        return withLogging(CircuitBreaker.of(DATABASE_CIRCUIT_BREAKER, config));
    }

    @Bean(MESSAGING_CIRCUIT_BREAKER)
    CircuitBreaker messagingCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(20))
                .permittedNumberOfCallsInHalfOpenState(2)
                .automaticTransitionFromOpenToHalfOpenEnabled(true)
                .build();
        return withLogging(CircuitBreaker.of(MESSAGING_CIRCUIT_BREAKER, config));
    }

    private CircuitBreaker withLogging(CircuitBreaker circuitBreaker) {
        circuitBreaker.getEventPublisher().onStateTransition(event ->
                log.warn("CircuitBreaker '{}' cambio de estado: {}", event.getCircuitBreakerName(), event.getStateTransition()));
        return circuitBreaker;
    }
}

