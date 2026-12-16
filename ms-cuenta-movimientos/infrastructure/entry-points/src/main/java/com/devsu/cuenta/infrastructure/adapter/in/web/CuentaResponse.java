package com.devsu.cuenta.infrastructure.adapter.in.web.dto;

import com.devsu.cuenta.domain.model.TipoCuenta;

import java.math.BigDecimal;

public record CuentaResponse(
        String numeroCuenta,
        TipoCuenta tipoCuenta,
        BigDecimal saldoInicial,
        BigDecimal saldoDisponible,
        Boolean estado,
        String clienteId
) {
}

