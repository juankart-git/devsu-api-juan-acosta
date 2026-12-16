package com.devsu.cuenta.domain.usecases;

import com.devsu.cuenta.domain.model.Cuenta;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CuentaUseCase {
    Mono<Cuenta> create(Cuenta cuenta);

    Flux<Cuenta> findAll();

    Mono<Cuenta> findByNumero(String numeroCuenta);

    Mono<Cuenta> update(String numeroCuenta, Cuenta cuenta);
}

