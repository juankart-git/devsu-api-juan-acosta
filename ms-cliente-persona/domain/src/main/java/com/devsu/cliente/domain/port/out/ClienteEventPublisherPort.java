package com.devsu.cliente.domain.port.out;

import com.devsu.cliente.domain.model.Cliente;
import reactor.core.publisher.Mono;

public interface ClienteEventPublisherPort {
    Mono<Void> publishCreatedOrUpdated(Cliente cliente);

    Mono<Void> publishDeleted(String clienteId);
}

