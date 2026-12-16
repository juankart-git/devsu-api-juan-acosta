package com.devsu.cuenta.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReporteItem(
        LocalDate fecha,
        String cliente,
        String numeroCuenta,
        TipoCuenta tipo,
        BigDecimal saldoInicial,
        Boolean estado,
        BigDecimal movimiento,
        BigDecimal saldoDisponible
) {
}

