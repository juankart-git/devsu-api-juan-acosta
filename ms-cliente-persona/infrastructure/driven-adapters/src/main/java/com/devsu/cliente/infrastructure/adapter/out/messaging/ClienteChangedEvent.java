package com.devsu.cliente.infrastructure.adapter.out.messaging;

public record ClienteChangedEvent(
        String eventType,
        String clienteId,
        String nombre,
        Boolean estado
) {
}

