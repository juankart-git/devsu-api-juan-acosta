package com.devsu.cuenta.domain.port.out;

import com.devsu.cuenta.domain.model.Movimiento;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

public interface MovimientoRepositoryPort {
    Mono<Movimiento> save(Movimiento movimiento);

    Flux<Movimiento> findAll();

    Mono<Movimiento> findById(Long id);

    Flux<Movimiento> findByNumeroCuentaAndFechaBetween(String numeroCuenta, LocalDateTime desde, LocalDateTime hasta);
}

