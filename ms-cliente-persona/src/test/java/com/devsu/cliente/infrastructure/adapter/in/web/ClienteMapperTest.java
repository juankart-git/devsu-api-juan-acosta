package com.devsu.cliente.infrastructure.adapter.in.web;

import com.devsu.cliente.infrastructure.adapter.in.web.dto.ClienteRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteMapperTest {
    @Test
    void mapsRequestAndResponse() {
        var mapper = new ClienteMapper();
        var request = new ClienteRequest("id", "Ana", "F", 30, "123", "calle", "456", "clave", true);
        var cliente = mapper.toDomain(request);
        assertEquals("clave", cliente.contrasenaHash());
        var response = mapper.toResponse(cliente);
        assertEquals("id", response.clienteId());
        assertEquals("Ana", response.nombre());
        assertEquals("123", response.identificacion());
        assertEquals(true, response.estado());
    }
}
