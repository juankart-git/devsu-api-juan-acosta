package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.model.TipoCuenta;
import com.devsu.cuenta.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuenta.infrastructure.resilience.DatabaseGuard;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class CuentaPersistenceAdapter implements CuentaRepositoryPort {

    private final SpringDataCuentaRepository repository;
    private final DatabaseGuard guard;

    public CuentaPersistenceAdapter(SpringDataCuentaRepository repository, DatabaseGuard guard) {
        this.repository = repository;
        this.guard = guard;
    }

    @Override
    public Mono<Cuenta> save(Cuenta cuenta) {
        return guard.protect(repository.findByNumeroCuenta(cuenta.numeroCuenta())
                .defaultIfEmpty(new CuentaEntity())
                .flatMap(existing -> {
                    existing.setNumeroCuenta(cuenta.numeroCuenta());
                    existing.setTipoCuenta(cuenta.tipoCuenta().name());
                    existing.setSaldoInicial(cuenta.saldoInicial());
                    existing.setSaldoDisponible(cuenta.saldoDisponible());
                    existing.setEstado(cuenta.estado());
                    existing.setClienteId(cuenta.clienteId());
                    return repository.save(existing);
                })
                .map(this::toDomain));
    }

    @Override
    public Mono<Cuenta> findByNumeroCuenta(String numeroCuenta) {
        return guard.protect(repository.findByNumeroCuenta(numeroCuenta).map(this::toDomain));
    }

    @Override
    public Flux<Cuenta> findAll() {
        return guard.protect(repository.findAll().map(this::toDomain));
    }

    @Override
    public Flux<Cuenta> findByClienteId(String clienteId) {
        return guard.protect(repository.findByClienteId(clienteId).map(this::toDomain));
    }

    private Cuenta toDomain(CuentaEntity entity) {
        return new Cuenta(
                entity.getNumeroCuenta(),
                TipoCuenta.valueOf(entity.getTipoCuenta()),
                entity.getSaldoInicial(),
                entity.getSaldoDisponible(),
                Boolean.TRUE.equals(entity.getEstado()),
                entity.getClienteId()
        );
    }
}

