package com.devsu.cliente.infrastructure.adapter.in.web.dto;

public record ClienteResponse(
        String clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        Boolean estado
) {
}

