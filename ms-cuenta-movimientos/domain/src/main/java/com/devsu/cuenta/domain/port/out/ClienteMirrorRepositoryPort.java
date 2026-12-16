package com.devsu.cuenta.domain.port.out;

import reactor.core.publisher.Mono;

public interface ClienteMirrorRepositoryPort {
    Mono<Boolean> existsActiveByClienteId(String clienteId);

    Mono<String> findNombreByClienteId(String clienteId);

    Mono<Void> upsert(String clienteId, String nombre, Boolean estado);

    Mono<Void> delete(String clienteId);
}


