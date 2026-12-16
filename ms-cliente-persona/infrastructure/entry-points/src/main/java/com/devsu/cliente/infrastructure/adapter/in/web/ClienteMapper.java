package com.devsu.cliente.infrastructure.adapter.in.web;

import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.model.Persona;
import com.devsu.cliente.infrastructure.adapter.in.web.dto.ClienteRequest;
import com.devsu.cliente.infrastructure.adapter.in.web.dto.ClienteResponse;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toDomain(ClienteRequest request) {
        return new Cliente(
                request.clienteId(),
                new Persona(
                        request.nombre(),
                        request.genero(),
                        request.edad(),
                        request.identificacion(),
                        request.direccion(),
                        request.telefono()
                ),
                request.contrasena(),
                request.estado()
        );
    }

    public ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.clienteId(),
                cliente.persona().nombre(),
                cliente.persona().genero(),
                cliente.persona().edad(),
                cliente.persona().identificacion(),
                cliente.persona().direccion(),
                cliente.persona().telefono(),
                cliente.estado()
        );
    }
}

