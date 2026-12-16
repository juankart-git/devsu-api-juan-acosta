package com.devsu.cliente.infrastructure.resilience;

import io.r2dbc.spi.R2dbcNonTransientResourceException;
import io.r2dbc.spi.R2dbcTimeoutException;
import io.r2dbc.spi.R2dbcTransientResourceException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessResourceException;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ConnectivityFailuresTest {
    @Test
    void recognizesInfrastructureFailuresAndNestedCauses() {
        Throwable[] errors = {
                new DataAccessResourceFailureException("down"),
                new TransientDataAccessResourceException("down"),
                mock(R2dbcNonTransientResourceException.class),
                mock(R2dbcTransientResourceException.class),
                mock(R2dbcTimeoutException.class),
                new TimeoutException(), new IOException()
        };
        for (Throwable error : errors) {
            assertTrue(ConnectivityFailures.isConnectivityFailure(error), error.getClass().getName());
            assertTrue(ConnectivityFailures.isConnectivityFailure(new RuntimeException(error)));
        }
        assertFalse(ConnectivityFailures.isConnectivityFailure(null));
        assertFalse(ConnectivityFailures.isConnectivityFailure(new IllegalArgumentException("datos")));
    }

    @Test
    void stopsOnCyclicOrExcessivelyDeepCauses() {
        Throwable cycle = new Throwable() {
            @Override public synchronized Throwable getCause() { return this; }
        };
        assertFalse(ConnectivityFailures.isConnectivityFailure(cycle));
        Throwable deep = new IOException();
        for (int i = 0; i < 10; i++) deep = new RuntimeException(deep);
        assertFalse(ConnectivityFailures.isConnectivityFailure(deep));
    }
}
