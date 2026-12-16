package com.devsu.cuenta.domain.usecases;

import com.devsu.cuenta.domain.model.Movimiento;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MovimientoUseCase {
    Mono<Movimiento> create(Movimiento movimiento);

    Flux<Movimiento> findAll();

    Mono<Movimiento> update(Long id, Movimiento movimiento);
}

