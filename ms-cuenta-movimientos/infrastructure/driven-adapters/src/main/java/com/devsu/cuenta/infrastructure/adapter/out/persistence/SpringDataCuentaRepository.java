package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface SpringDataCuentaRepository extends R2dbcRepository<CuentaEntity, Long> {
    Mono<CuentaEntity> findByNumeroCuenta(String numeroCuenta);

    Flux<CuentaEntity> findByClienteId(String clienteId);
}

