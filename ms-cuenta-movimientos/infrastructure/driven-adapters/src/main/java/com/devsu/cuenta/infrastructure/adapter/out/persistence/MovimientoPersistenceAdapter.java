package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import com.devsu.cuenta.domain.model.Movimiento;
import com.devsu.cuenta.domain.model.TipoMovimiento;
import com.devsu.cuenta.domain.port.out.MovimientoRepositoryPort;
import com.devsu.cuenta.infrastructure.resilience.DatabaseGuard;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class MovimientoPersistenceAdapter implements MovimientoRepositoryPort {

    private final SpringDataMovimientoRepository repository;
    private final DatabaseGuard guard;

    public MovimientoPersistenceAdapter(SpringDataMovimientoRepository repository, DatabaseGuard guard) {
        this.repository = repository;
        this.guard = guard;
    }

    @Override
    public Mono<Movimiento> save(Movimiento movimiento) {
        MovimientoEntity entity = new MovimientoEntity();
        entity.setId(movimiento.id());
        entity.setFecha(movimiento.fecha());
        entity.setTipoMovimiento(movimiento.tipoMovimiento().name());
        entity.setValor(movimiento.valor());
        entity.setSaldo(movimiento.saldo());
        entity.setNumeroCuenta(movimiento.numeroCuenta());
        return guard.protect(repository.save(entity).map(this::toDomain));
    }

    @Override
    public Flux<Movimiento> findAll() {
        return guard.protect(repository.findAll().map(this::toDomain));
    }

    @Override
    public Mono<Movimiento> findById(Long id) {
        return guard.protect(repository.findById(id).map(this::toDomain));
    }

    @Override
    public Flux<Movimiento> findByNumeroCuentaAndFechaBetween(String numeroCuenta, LocalDateTime desde, LocalDateTime hasta) {
        return guard.protect(repository.findByNumeroCuentaAndFechaBetween(numeroCuenta, desde, hasta).map(this::toDomain));
    }

    private Movimiento toDomain(MovimientoEntity entity) {
        return new Movimiento(
                entity.getId(),
                entity.getFecha(),
                TipoMovimiento.valueOf(entity.getTipoMovimiento()),
                entity.getValor(),
                entity.getSaldo(),
                entity.getNumeroCuenta()
        );
    }
}

