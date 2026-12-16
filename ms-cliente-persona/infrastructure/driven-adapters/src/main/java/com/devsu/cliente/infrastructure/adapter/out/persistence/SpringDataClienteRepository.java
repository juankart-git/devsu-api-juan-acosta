package com.devsu.cliente.infrastructure.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Mono;

public interface SpringDataClienteRepository extends R2dbcRepository<ClienteEntity, Long> {
    Mono<ClienteEntity> findByClienteId(String clienteId);

    Mono<Void> deleteByClienteId(String clienteId);

    Mono<Boolean> existsByClienteId(String clienteId);

    Mono<Boolean> existsByIdentificacion(String identificacion);

    Mono<Boolean> existsByIdentificacionAndClienteIdNot(String identificacion, String clienteId);
}

