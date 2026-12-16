package com.devsu.cuenta.application;

import lombok.extern.slf4j.Slf4j;
import com.devsu.cuenta.domain.constants.DomainMessages;
import com.devsu.cuenta.domain.exception.NotFoundException;
import com.devsu.cuenta.domain.exception.SaldoNoDisponibleException;
import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.model.Movimiento;
import com.devsu.cuenta.domain.usecases.MovimientoUseCase;
import com.devsu.cuenta.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuenta.domain.port.out.MovimientoRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@Slf4j
public class MovimientoService implements MovimientoUseCase {

    private final MovimientoRepositoryPort movimientoRepository;
    private final CuentaRepositoryPort cuentaRepository;

    public MovimientoService(MovimientoRepositoryPort movimientoRepository,
                             CuentaRepositoryPort cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Override
    public Mono<Movimiento> create(Movimiento movimiento) {
        return cuentaRepository.findByNumeroCuenta(movimiento.numeroCuenta())
                .switchIfEmpty(Mono.error(new NotFoundException(DomainMessages.CUENTA_NOT_FOUND)))
                .flatMap(cuenta -> applyAndPersistMovement(cuenta, movimiento, movimiento.valor()));
    }

    @Override
    public Flux<Movimiento> findAll() {
        return movimientoRepository.findAll();
    }

    @Override
    public Mono<Movimiento> update(Long id, Movimiento movimiento) {
        return movimientoRepository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException(DomainMessages.MOVIMIENTO_NOT_FOUND)))
                .zipWith(cuentaRepository.findByNumeroCuenta(movimiento.numeroCuenta())
                        .switchIfEmpty(Mono.error(new NotFoundException(DomainMessages.CUENTA_NOT_FOUND))))
                .flatMap(tuple -> {
                    Movimiento existing = tuple.getT1();
                    Cuenta cuenta = tuple.getT2();
                    BigDecimal delta = movimiento.valor().subtract(existing.valor());
                    Movimiento updated = new Movimiento(existing.id(), movimiento.fecha(), movimiento.tipoMovimiento(), movimiento.valor(), existing.saldo(), movimiento.numeroCuenta());
                    return applyAndPersistMovement(cuenta, updated, delta);
                });
    }

    private Mono<Movimiento> applyAndPersistMovement(Cuenta cuenta, Movimiento movimiento, BigDecimal valorAAplicar) {
        BigDecimal nuevoSaldo = cuenta.saldoDisponible().add(valorAAplicar);
        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Movimiento rechazado por saldo insuficiente: cuenta={}", cuenta.numeroCuenta());
            return Mono.error(new SaldoNoDisponibleException());
        }

        Cuenta cuentaActualizada = cuenta.withSaldoDisponible(nuevoSaldo);
        Movimiento movimientoConSaldo = new Movimiento(
                movimiento.id(),
                movimiento.fecha(),
                movimiento.tipoMovimiento(),
                movimiento.valor(),
                nuevoSaldo,
                movimiento.numeroCuenta()
        );

        return cuentaRepository.save(cuentaActualizada)
                .then(movimientoRepository.save(movimientoConSaldo))
                .doOnSuccess(saved -> log.info("Movimiento registrado: id={}, cuenta={}, tipo={}, saldo={}",
                        saved.id(), saved.numeroCuenta(), saved.tipoMovimiento(), saved.saldo()));
    }
}

