package com.devsu.cliente.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClienteTest {

    @Test
    void shouldCreateClienteWithValidData() {
        Persona persona = new Persona("Jose Lema", "M", 30, "1710001", "Otavalo", "098254785");

        Cliente cliente = new Cliente("CLI-001", persona, "hash", true);

        assertEquals("CLI-001", cliente.clienteId());
        assertEquals("Jose Lema", cliente.persona().nombre());
        assertTrue(cliente.estado());
    }

    @Test
    void shouldUpdateStateImmutably() {
        Persona persona = new Persona("Jose Lema", "M", 30, "1710001", "Otavalo", "098254785");
        Cliente original = new Cliente("CLI-001", persona, "hash", true);

        Cliente updated = original.withEstado(false);

        assertTrue(original.estado());
        assertEquals(false, updated.estado());
    }
}

