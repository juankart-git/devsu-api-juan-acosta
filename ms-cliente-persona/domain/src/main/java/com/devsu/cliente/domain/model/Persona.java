package com.devsu.cliente.domain.model;

public record Persona(
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono
) {
}

