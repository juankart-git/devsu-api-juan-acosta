package com.devsu.cuenta.infrastructure.adapter.in.web.dto;

import com.devsu.cuenta.domain.model.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MovimientoRequest(
        LocalDateTime fecha,
        @NotNull TipoMovimiento tipoMovimiento,
        @NotNull BigDecimal valor,
        @NotBlank String numeroCuenta
) {
}

