package com.devsu.cuenta.application;

import com.devsu.cuenta.domain.model.*;
import com.devsu.cuenta.domain.port.out.*;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReporteServiceTest {
    @Test
    void includesMovementAndUsesWholeEndDate() {
        var cuentas = mock(CuentaRepositoryPort.class);
        var movimientos = mock(MovimientoRepositoryPort.class);
        var clientes = mock(ClienteMirrorRepositoryPort.class);
        var service = new ReporteService(cuentas, movimientos, clientes);
        var fecha = LocalDate.of(2026, 1, 1);
        var cuenta = new Cuenta("123", TipoCuenta.AHORROS, BigDecimal.TEN, BigDecimal.TEN, true, "cliente");
        var movimiento = new Movimiento(1L, fecha.atTime(23, 59), TipoMovimiento.DEPOSITO, BigDecimal.ONE, BigDecimal.TEN, "123");
        when(clientes.findNombreByClienteId("cliente")).thenReturn(Mono.just("Ana"));
        when(cuentas.findByClienteId("cliente")).thenReturn(Flux.just(cuenta));
        LocalDateTime end = fecha.plusDays(1).atStartOfDay().minusNanos(1);
        when(movimientos.findByNumeroCuentaAndFechaBetween("123", fecha.atStartOfDay(), end)).thenReturn(Flux.just(movimiento));
        StepVerifier.create(service.reportePorClienteYFecha(fecha, fecha, "cliente"))
                .assertNext(item -> {
                    assertEquals("Ana", item.cliente());
                    assertEquals("123", item.numeroCuenta());
                    assertEquals(BigDecimal.ONE, item.movimiento());
                    assertEquals(fecha, item.fecha());
                }).verifyComplete();
    }

    @Test
    void returnsEmptyWhenClientHasNoAccounts() {
        var cuentas = mock(CuentaRepositoryPort.class);
        var movimientos = mock(MovimientoRepositoryPort.class);
        var clientes = mock(ClienteMirrorRepositoryPort.class);
        when(clientes.findNombreByClienteId("missing")).thenReturn(Mono.empty());
        when(cuentas.findByClienteId("missing")).thenReturn(Flux.empty());
        StepVerifier.create(new ReporteService(cuentas, movimientos, clientes)
                .reportePorClienteYFecha(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2), "missing"))
                .verifyComplete();
        verifyNoInteractions(movimientos);
    }
}
