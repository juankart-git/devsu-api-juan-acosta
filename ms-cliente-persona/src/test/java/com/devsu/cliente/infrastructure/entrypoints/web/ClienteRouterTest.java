package com.devsu.cliente.infrastructure.entrypoints.web;

import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.model.Persona;
import com.devsu.cliente.domain.usecases.CreateClienteUseCase;
import com.devsu.cliente.domain.usecases.ManageClienteUseCase;
import com.devsu.cliente.infrastructure.adapter.in.web.ClienteMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ClienteRouterTest {
    @Test
    void routesClientOperations() {
        var create = mock(CreateClienteUseCase.class);
        var manage = mock(ManageClienteUseCase.class);
        var cliente = new Cliente("id", new Persona("Ana", "F", 30, "123", "calle", "456"), "hash", true);
        when(create.create(any())).thenReturn(Mono.just(cliente));
        when(manage.findAll()).thenReturn(Flux.just(cliente));
        when(manage.findById("id")).thenReturn(Mono.just(cliente));
        when(manage.update(eq("id"), any())).thenReturn(Mono.just(cliente));
        when(manage.delete("id")).thenReturn(Mono.empty());
        var handler = new ClienteHandler(create, manage, new ClienteMapper());
        var client = WebTestClient.bindToRouterFunction(new ClienteRouter().clienteRoutes(handler)).build();
        String body = "{\"clienteId\":\"id\",\"nombre\":\"Ana\",\"genero\":\"F\",\"edad\":30,\"identificacion\":\"123\",\"direccion\":\"calle\",\"telefono\":\"456\",\"contrasena\":\"clave\",\"estado\":true}";
        client.post().uri("/clientes").contentType(MediaType.APPLICATION_JSON).bodyValue(body).exchange().expectStatus().isCreated();
        client.get().uri("/clientes").exchange().expectStatus().isOk().expectBody().jsonPath("$[0].clienteId").isEqualTo("id");
        client.get().uri("/clientes/id").exchange().expectStatus().isOk().expectBody().jsonPath("$.nombre").isEqualTo("Ana");
        client.put().uri("/clientes/id").contentType(MediaType.APPLICATION_JSON).bodyValue(body).exchange().expectStatus().isOk();
        client.delete().uri("/clientes/id").exchange().expectStatus().isNoContent();
        verify(manage).delete("id");
    }
}
