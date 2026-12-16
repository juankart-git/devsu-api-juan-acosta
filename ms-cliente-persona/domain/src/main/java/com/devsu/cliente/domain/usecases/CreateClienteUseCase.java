package com.devsu.cliente.domain.usecases;

import com.devsu.cliente.domain.model.Cliente;
import reactor.core.publisher.Mono;

public interface CreateClienteUseCase {
    Mono<Cliente> create(Cliente clienteConPasswordPlano);
}

