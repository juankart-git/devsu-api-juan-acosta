package com.devsu.cliente.infrastructure.adapter.in.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClienteRequest(
        @NotBlank String clienteId,
        @NotBlank String nombre,
        @NotBlank String genero,
        @NotNull @Min(0) @Max(120) Integer edad,
        @NotBlank String identificacion,
        @NotBlank String direccion,
        @NotBlank String telefono,
        @NotBlank String contrasena,
        @NotNull Boolean estado
) {
}

