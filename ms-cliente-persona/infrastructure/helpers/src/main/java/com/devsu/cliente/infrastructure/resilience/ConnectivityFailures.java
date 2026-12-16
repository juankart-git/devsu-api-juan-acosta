package com.devsu.cliente.infrastructure.resilience;

import io.r2dbc.spi.R2dbcNonTransientResourceException;
import io.r2dbc.spi.R2dbcTimeoutException;
import io.r2dbc.spi.R2dbcTransientResourceException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessResourceException;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/** Detecta fallos de conectividad de infraestructura, no errores de negocio o datos. */
public final class ConnectivityFailures {

    private static final int MAX_CAUSE_DEPTH = 10;

    private ConnectivityFailures() {
    }

    public static boolean isConnectivityFailure(Throwable error) {
        Throwable current = error;
        for (int depth = 0; current != null && depth < MAX_CAUSE_DEPTH; depth++) {
            if (current instanceof DataAccessResourceFailureException
                    || current instanceof TransientDataAccessResourceException
                    || current instanceof R2dbcNonTransientResourceException
                    || current instanceof R2dbcTransientResourceException
                    || current instanceof R2dbcTimeoutException
                    || current instanceof TimeoutException
                    || current instanceof IOException) {
                return true;
            }
            if (current.getCause() == current) {
                break;
            }
            current = current.getCause();
        }
        return false;
    }
}