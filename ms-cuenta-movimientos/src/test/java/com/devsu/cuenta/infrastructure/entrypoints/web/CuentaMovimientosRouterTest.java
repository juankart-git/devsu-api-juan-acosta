package com.devsu.cuenta.infrastructure.entrypoints.web;

import com.devsu.cuenta.domain.model.*;
import com.devsu.cuenta.domain.usecases.*;
import com.devsu.cuenta.infrastructure.adapter.in.web.CuentaMapper;
import com.devsu.cuenta.infrastructure.adapter.in.web.MovimientoMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CuentaMovimientosRouterTest {
    @Test
    void routesAccountMovementAndReportOperations() {
        var cuentas = mock(CuentaUseCase.class);
        var movimientos = mock(MovimientoUseCase.class);
        var reportes = mock(ReporteUseCase.class);
        var cuenta = new Cuenta("123", TipoCuenta.AHORROS, BigDecimal.TEN, BigDecimal.TEN, true, "cli");
        var mov = new Movimiento(1L, LocalDateTime.of(2026, 1, 1, 12, 0), TipoMovimiento.DEPOSITO, BigDecimal.ONE, BigDecimal.TEN, "123");
        var reporte = new ReporteItem(LocalDate.of(2026, 1, 1), "Ana", "123", TipoCuenta.AHORROS, BigDecimal.TEN, true, BigDecimal.ONE, BigDecimal.TEN);
        when(cuentas.create(any())).thenReturn(Mono.just(cuenta));
        when(cuentas.findAll()).thenReturn(Flux.just(cuenta));
        when(cuentas.findByNumero("123")).thenReturn(Mono.just(cuenta));
        when(cuentas.update(eq("123"), any())).thenReturn(Mono.just(cuenta));
        when(movimientos.create(any())).thenReturn(Mono.just(mov));
        when(movimientos.findAll()).thenReturn(Flux.just(mov));
        when(movimientos.update(eq(1L), any())).thenReturn(Mono.just(mov));
        when(reportes.reportePorClienteYFecha(any(), any(), eq("cli"))).thenReturn(Flux.just(reporte));
        var mapper = new MovimientoMapper();
        var routes = new CuentaMovimientosRouter().cuentaRoutes(new CuentaHandler(cuentas, new CuentaMapper()),
                new MovimientoHandler(movimientos, mapper), new ReporteHandler(reportes, mapper));
        var client = WebTestClient.bindToRouterFunction(routes).build();
        String accountBody = "{\"numeroCuenta\":\"123\",\"tipoCuenta\":\"AHORROS\",\"saldoInicial\":10,\"estado\":true,\"clienteId\":\"cli\"}";
        String movementBody = "{\"tipoMovimiento\":\"DEPOSITO\",\"valor\":1,\"numeroCuenta\":\"123\"}";
        client.post().uri("/cuentas").contentType(MediaType.APPLICATION_JSON).bodyValue(accountBody).exchange().expectStatus().isCreated();
        client.get().uri("/cuentas").exchange().expectStatus().isOk();
        client.get().uri("/cuentas/123").exchange().expectStatus().isOk();
        client.put().uri("/cuentas/123").contentType(MediaType.APPLICATION_JSON).bodyValue(accountBody).exchange().expectStatus().isOk();
        client.post().uri("/movimientos").contentType(MediaType.APPLICATION_JSON).bodyValue(movementBody).exchange().expectStatus().isCreated();
        client.get().uri("/movimientos").exchange().expectStatus().isOk();
        client.put().uri("/movimientos/1").contentType(MediaType.APPLICATION_JSON).bodyValue(movementBody).exchange().expectStatus().isOk();
        client.get().uri("/reportes?cliente=cli&fechaInicio=2026-01-01&fechaFin=2026-01-02").exchange().expectStatus().isOk();
        verify(reportes).reportePorClienteYFecha(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 2), "cli");
    }
}
