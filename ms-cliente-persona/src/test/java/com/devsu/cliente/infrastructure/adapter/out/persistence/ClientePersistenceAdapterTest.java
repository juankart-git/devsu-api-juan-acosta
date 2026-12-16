package com.devsu.cliente.infrastructure.adapter.out.persistence;

import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.model.Persona;
import com.devsu.cliente.infrastructure.resilience.DatabaseGuard;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClientePersistenceAdapterTest {
    private SpringDataClienteRepository repository;
    private ClientePersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        repository = mock(SpringDataClienteRepository.class);
        adapter = new ClientePersistenceAdapter(repository, new DatabaseGuard(CircuitBreaker.ofDefaults("test")));
    }

    private Cliente cliente() {
        return new Cliente("id", new Persona("Nombre", "F", 30, "123", "Direccion", "12345"), "hash", true);
    }

    private ClienteEntity entity() {
        ClienteEntity e = new ClienteEntity();
        e.setId(7L); e.setClienteId("id"); e.setNombre("Nombre"); e.setGenero("F");
        e.setEdad(30); e.setIdentificacion("123"); e.setDireccion("Direccion");
        e.setTelefono("12345"); e.setContrasenaHash("hash"); e.setEstado(true);
        return e;
    }

    private void assertCliente(Cliente c) {
        assertEquals("id", c.clienteId()); assertEquals("Nombre", c.persona().nombre());
        assertEquals("F", c.persona().genero()); assertEquals(30, c.persona().edad());
        assertEquals("123", c.persona().identificacion()); assertEquals("Direccion", c.persona().direccion());
        assertEquals("12345", c.persona().telefono()); assertEquals("hash", c.contrasenaHash()); assertTrue(c.estado());
    }

    @Test
    void createsAndUpdatesPreservingId() {
        when(repository.findByClienteId("id")).thenReturn(Mono.empty(), Mono.just(entity()));
        when(repository.save(any(ClienteEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        StepVerifier.create(adapter.save(cliente())).assertNext(this::assertCliente).verifyComplete();
        StepVerifier.create(adapter.save(cliente())).assertNext(this::assertCliente).verifyComplete();
        var captor = org.mockito.ArgumentCaptor.forClass(ClienteEntity.class);
        verify(repository, times(2)).save(captor.capture());
        assertNull(captor.getAllValues().get(0).getId());
        assertEquals(7L, captor.getAllValues().get(1).getId());
    }

    @Test
    void delegatesQueriesAndDelete() {
        when(repository.findAll()).thenReturn(Flux.just(entity()));
        when(repository.findByClienteId("id")).thenReturn(Mono.just(entity()));
        when(repository.existsByClienteId("id")).thenReturn(Mono.just(true));
        when(repository.existsByIdentificacion("123")).thenReturn(Mono.just(true));
        when(repository.existsByIdentificacionAndClienteIdNot("123", "id")).thenReturn(Mono.just(false));
        when(repository.deleteByClienteId("id")).thenReturn(Mono.empty());
        StepVerifier.create(adapter.findAll()).assertNext(this::assertCliente).verifyComplete();
        StepVerifier.create(adapter.findByClienteId("id")).assertNext(this::assertCliente).verifyComplete();
        StepVerifier.create(adapter.existsByClienteId("id")).expectNext(true).verifyComplete();
        StepVerifier.create(adapter.existsByIdentificacion("123")).expectNext(true).verifyComplete();
        StepVerifier.create(adapter.existsByIdentificacionAndClienteIdNot("123", "id")).expectNext(false).verifyComplete();
        StepVerifier.create(adapter.deleteByClienteId("id")).verifyComplete();
    }
}
