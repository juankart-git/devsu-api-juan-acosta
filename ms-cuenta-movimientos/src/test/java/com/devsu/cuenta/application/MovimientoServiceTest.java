package com.devsu.cuenta.application;

import com.devsu.cuenta.domain.exception.SaldoNoDisponibleException;
import com.devsu.cuenta.domain.exception.NotFoundException;
import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.model.Movimiento;
import com.devsu.cuenta.domain.model.TipoCuenta;
import com.devsu.cuenta.domain.model.TipoMovimiento;
import com.devsu.cuenta.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuenta.domain.port.out.MovimientoRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class MovimientoServiceTest {

    private MovimientoRepositoryPort movimientoRepository;
    private CuentaRepositoryPort cuentaRepository;
    private MovimientoService service;

    @BeforeEach
    void setUp() {
        movimientoRepository = Mockito.mock(MovimientoRepositoryPort.class);
        cuentaRepository = Mockito.mock(CuentaRepositoryPort.class);
        service = new MovimientoService(movimientoRepository, cuentaRepository);
    }

    @Test
    void shouldFailWhenSaldoIsInsufficient() {
        Cuenta cuenta = new Cuenta("478758", TipoCuenta.AHORROS, new BigDecimal("2000"), new BigDecimal("100"), true, "CLI-001");
        Movimiento retiro = new Movimiento(null, LocalDateTime.now(), TipoMovimiento.RETIRO, new BigDecimal("-575"), BigDecimal.ZERO, "478758");

        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Mono.just(cuenta));

        StepVerifier.create(service.create(retiro))
                .expectError(SaldoNoDisponibleException.class)
                .verify();
    }

    private Cuenta cuenta() {
        return new Cuenta("478758", TipoCuenta.AHORROS, new BigDecimal("100"), new BigDecimal("100"), true, "CLI-001");
    }

    private Movimiento movimiento(Long id, int valor) {
        return new Movimiento(id, LocalDateTime.of(2026, 1, 1, 10, 0), TipoMovimiento.DEPOSITO,
                BigDecimal.valueOf(valor), BigDecimal.ZERO, "478758");
    }

    @Test
    void shouldCreateMovementAndUpdateBalance() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Mono.just(cuenta()));
        when(cuentaRepository.save(any())).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(movimientoRepository.save(any())).thenAnswer(i -> Mono.just(i.getArgument(0)));
        StepVerifier.create(service.create(movimiento(null, 50)))
                .assertNext(result -> org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("150"), result.saldo()))
                .verifyComplete();
    }

    @Test
    void shouldFailForMissingAccount() {
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Mono.empty());
        StepVerifier.create(service.create(movimiento(null, 50))).expectError(NotFoundException.class).verify();
    }

    @Test
    void shouldFailForMissingMovementOnUpdate() {
        when(movimientoRepository.findById(1L)).thenReturn(Mono.empty());
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Mono.just(cuenta()));
        StepVerifier.create(service.update(1L, movimiento(1L, 50))).expectError(NotFoundException.class).verify();
    }

    @Test
    void shouldApplyOnlyDifferenceOnUpdate() {
        when(movimientoRepository.findById(1L)).thenReturn(Mono.just(movimiento(1L, 20)));
        when(cuentaRepository.findByNumeroCuenta("478758")).thenReturn(Mono.just(cuenta()));
        when(cuentaRepository.save(any())).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(movimientoRepository.save(any())).thenAnswer(i -> Mono.just(i.getArgument(0)));
        StepVerifier.create(service.update(1L, movimiento(1L, 50)))
                .assertNext(result -> org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("130"), result.saldo()))
                .verifyComplete();
    }
}

