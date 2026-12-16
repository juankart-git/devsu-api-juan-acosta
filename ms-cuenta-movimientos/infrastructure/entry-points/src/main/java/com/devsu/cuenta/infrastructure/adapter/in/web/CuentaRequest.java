package com.devsu.cuenta.infrastructure.adapter.in.web.dto;

import com.devsu.cuenta.domain.model.TipoCuenta;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CuentaRequest(
        @NotBlank String numeroCuenta,
        @NotNull TipoCuenta tipoCuenta,
        @NotNull @DecimalMin(value = "0.00") BigDecimal saldoInicial,
        @NotNull Boolean estado,
        @NotBlank String clienteId
) {
}

