package com.devsu.cuenta.infrastructure.adapter.in.messaging;

public record ClienteChangedEvent(
        String eventType,
        String clienteId,
        String nombre,
        Boolean estado
) {
}

