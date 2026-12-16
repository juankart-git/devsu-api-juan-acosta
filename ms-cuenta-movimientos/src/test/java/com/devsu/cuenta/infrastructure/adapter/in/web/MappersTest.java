package com.devsu.cuenta.infrastructure.adapter.in.web;

import com.devsu.cuenta.domain.model.*;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.CuentaRequest;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.MovimientoRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MappersTest {
    @Test
    void mapsCuenta() {
        var mapper = new CuentaMapper();
        var cuenta = mapper.toDomain(new CuentaRequest("123", TipoCuenta.AHORROS, BigDecimal.TEN, true, "cli"));
        assertEquals(BigDecimal.TEN, cuenta.saldoDisponible());
        var response = mapper.toResponse(cuenta);
        assertEquals("123", response.numeroCuenta());
        assertEquals("cli", response.clienteId());
    }

    @Test
    void mapsMovimientoAndReporte() {
        var mapper = new MovimientoMapper();
        var fecha = LocalDateTime.of(2026, 1, 1, 12, 0);
        var movimiento = mapper.toDomain(new MovimientoRequest(fecha, TipoMovimiento.DEPOSITO, BigDecimal.TEN, "123"));
        assertEquals(fecha, movimiento.fecha());
        assertEquals(BigDecimal.ZERO, movimiento.saldo());
        assertEquals("123", mapper.toResponse(movimiento).numeroCuenta());
        assertNotNull(mapper.toDomain(new MovimientoRequest(null, TipoMovimiento.DEPOSITO, BigDecimal.ONE, "123")).fecha());
        var item = new ReporteItem(LocalDate.of(2026, 1, 1), "Ana", "123", TipoCuenta.AHORROS,
                BigDecimal.TEN, true, BigDecimal.ONE, BigDecimal.TEN);
        var response = mapper.toResponse(item);
        assertEquals("AHORROS", response.tipo());
        assertEquals("Ana", response.cliente());
    }
}
