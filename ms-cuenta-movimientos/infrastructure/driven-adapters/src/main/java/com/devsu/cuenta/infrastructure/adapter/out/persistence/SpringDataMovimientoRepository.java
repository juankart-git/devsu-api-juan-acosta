package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;

public interface SpringDataMovimientoRepository extends R2dbcRepository<MovimientoEntity, Long> {
    Flux<MovimientoEntity> findByNumeroCuentaAndFechaBetween(String numeroCuenta, LocalDateTime desde, LocalDateTime hasta);
}

