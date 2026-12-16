package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface SpringDataClienteMirrorRepository extends R2dbcRepository<ClienteMirrorEntity, Long> {
    Mono<ClienteMirrorEntity> findByClienteId(String clienteId);

    Mono<Void> deleteByClienteId(String clienteId);
}

