package com.devsu.cuenta.domain.port.out;

import com.devsu.cuenta.domain.model.Cuenta;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CuentaRepositoryPort {
    Mono<Cuenta> save(Cuenta cuenta);

    Mono<Cuenta> findByNumeroCuenta(String numeroCuenta);

    Flux<Cuenta> findAll();

    Flux<Cuenta> findByClienteId(String clienteId);
}

