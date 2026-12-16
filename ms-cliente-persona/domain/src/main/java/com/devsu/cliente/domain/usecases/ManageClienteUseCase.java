package com.devsu.cliente.domain.usecases;

import com.devsu.cliente.domain.model.Cliente;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ManageClienteUseCase {
    Flux<Cliente> findAll();

    Mono<Cliente> findById(String clienteId);

    Mono<Cliente> update(String clienteId, Cliente clienteConPasswordPlano);

    Mono<Void> delete(String clienteId);
}

