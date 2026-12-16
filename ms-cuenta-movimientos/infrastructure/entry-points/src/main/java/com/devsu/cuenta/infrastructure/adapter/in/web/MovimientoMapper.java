package com.devsu.cuenta.infrastructure.adapter.in.web;

import com.devsu.cuenta.domain.model.Movimiento;
import com.devsu.cuenta.domain.model.ReporteItem;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.MovimientoRequest;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.MovimientoResponse;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.ReporteItemResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class MovimientoMapper {

    public Movimiento toDomain(MovimientoRequest request) {
        return new Movimiento(
                null,
                request.fecha() == null ? LocalDateTime.now() : request.fecha(),
                request.tipoMovimiento(),
                request.valor(),
                BigDecimal.ZERO,
                request.numeroCuenta()
        );
    }

    public MovimientoResponse toResponse(Movimiento movimiento) {
        return new MovimientoResponse(
                movimiento.id(),
                movimiento.fecha(),
                movimiento.tipoMovimiento(),
                movimiento.valor(),
                movimiento.saldo(),
                movimiento.numeroCuenta()
        );
    }

    public ReporteItemResponse toResponse(ReporteItem item) {
        return new ReporteItemResponse(
                item.fecha(),
                item.cliente(),
                item.numeroCuenta(),
                item.tipo().name(),
                item.saldoInicial(),
                item.estado(),
                item.movimiento(),
                item.saldoDisponible()
        );
    }
}

