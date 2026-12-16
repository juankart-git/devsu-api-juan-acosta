package com.devsu.cliente.domain.port.out;

import com.devsu.cliente.domain.model.Cliente;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClienteRepositoryPort {
    Mono<Cliente> save(Cliente cliente);

    Flux<Cliente> findAll();

    Mono<Cliente> findByClienteId(String clienteId);

    Mono<Void> deleteByClienteId(String clienteId);

    Mono<Boolean> existsByClienteId(String clienteId);

    Mono<Boolean> existsByIdentificacion(String identificacion);

    Mono<Boolean> existsByIdentificacionAndClienteIdNot(String identificacion, String clienteId);
}

