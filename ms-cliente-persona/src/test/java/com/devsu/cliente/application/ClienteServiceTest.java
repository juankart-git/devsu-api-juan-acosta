package com.devsu.cliente.application;

import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.model.Persona;
import com.devsu.cliente.domain.exception.DomainValidationException;
import com.devsu.cliente.domain.exception.DuplicateResourceException;
import com.devsu.cliente.domain.exception.NotFoundException;
import com.devsu.cliente.domain.port.out.ClienteEventPublisherPort;
import com.devsu.cliente.domain.port.out.ClienteRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

class ClienteServiceTest {

    private ClienteRepositoryPort repository;
    private ClienteEventPublisherPort publisher;
    private PasswordEncoder passwordEncoder;
    private ClienteService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ClienteRepositoryPort.class);
        publisher = Mockito.mock(ClienteEventPublisherPort.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        service = new ClienteService(repository, publisher, passwordEncoder);
    }

    @Test
    void shouldCreateClienteAndHashPassword() {
        Cliente input = new Cliente("CLI-001",
                new Persona("Jose Lema", "M", 30, "1710001", "Otavalo", "098254785"),
                "1234",
                true);

        when(repository.existsByClienteId("CLI-001")).thenReturn(Mono.just(false));
        when(repository.existsByIdentificacion("1710001")).thenReturn(Mono.just(false));
        when(passwordEncoder.encode("1234")).thenReturn("$2a$hash");
        when(repository.save(any(Cliente.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(publisher.publishCreatedOrUpdated(any(Cliente.class))).thenReturn(Mono.empty());

        StepVerifier.create(service.create(input))
                .assertNext(saved -> {
                    org.junit.jupiter.api.Assertions.assertEquals("CLI-001", saved.clienteId());
                    org.junit.jupiter.api.Assertions.assertEquals("$2a$hash", saved.contrasenaHash());
                })
                .verifyComplete();
    }

    private Cliente cliente(String password) {
        return new Cliente("CLI-001", new Persona("Jose", "M", 30, "1710001", "Otavalo", "098254785"), password, true);
    }

    @Test
    void shouldRejectBlankPassword() {
        StepVerifier.create(service.create(cliente(" "))).expectError(DomainValidationException.class).verify();
        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectDuplicateClientId() {
        when(passwordEncoder.encode("1234")).thenReturn("hash");
        when(repository.existsByClienteId("CLI-001")).thenReturn(Mono.just(true));
        when(repository.existsByIdentificacion("1710001")).thenReturn(Mono.just(false));
        StepVerifier.create(service.create(cliente("1234"))).expectError(DuplicateResourceException.class).verify();
        verify(repository, never()).save(any());
    }

    @Test
    void shouldRejectDuplicateIdentification() {
        when(passwordEncoder.encode("1234")).thenReturn("hash");
        when(repository.existsByClienteId("CLI-001")).thenReturn(Mono.just(false));
        when(repository.existsByIdentificacion("1710001")).thenReturn(Mono.just(true));
        StepVerifier.create(service.create(cliente("1234"))).expectError(DuplicateResourceException.class).verify();
        verify(repository, never()).save(any());
    }

    @Test
    void shouldListAndFindClients() {
        Cliente existing = cliente("hash");
        when(repository.findAll()).thenReturn(Flux.just(existing));
        when(repository.findByClienteId("CLI-001")).thenReturn(Mono.just(existing));
        StepVerifier.create(service.findAll()).expectNext(existing).verifyComplete();
        StepVerifier.create(service.findById("CLI-001")).expectNext(existing).verifyComplete();
    }

    @Test
    void shouldReturnNotFound() {
        when(repository.findByClienteId("missing")).thenReturn(Mono.empty());
        StepVerifier.create(service.findById("missing")).expectError(NotFoundException.class).verify();
    }

    @Test
    void shouldUpdateAndPreservePasswordWhenBlank() {
        Cliente existing = cliente("old-hash");
        when(repository.findByClienteId("CLI-001")).thenReturn(Mono.just(existing));
        when(repository.existsByIdentificacionAndClienteIdNot("1710001", "CLI-001")).thenReturn(Mono.just(false));
        when(repository.save(any(Cliente.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(publisher.publishCreatedOrUpdated(any(Cliente.class))).thenReturn(Mono.empty());
        StepVerifier.create(service.update("CLI-001", cliente("")))
                .assertNext(updated -> org.junit.jupiter.api.Assertions.assertEquals("old-hash", updated.contrasenaHash()))
                .verifyComplete();
    }

    @Test
    void shouldRejectDuplicateIdentificationOnUpdate() {
        when(repository.findByClienteId("CLI-001")).thenReturn(Mono.just(cliente("old-hash")));
        when(passwordEncoder.encode("1234")).thenReturn("new-hash");
        when(repository.existsByIdentificacionAndClienteIdNot("1710001", "CLI-001")).thenReturn(Mono.just(true));
        StepVerifier.create(service.update("CLI-001", cliente("1234")))
                .expectError(DuplicateResourceException.class).verify();
        verify(repository, never()).save(any());
    }

    @Test
    void shouldDeleteAndPublishEvent() {
        when(repository.findByClienteId("CLI-001")).thenReturn(Mono.just(cliente("hash")));
        when(repository.deleteByClienteId("CLI-001")).thenReturn(Mono.empty());
        when(publisher.publishDeleted("CLI-001")).thenReturn(Mono.empty());
        StepVerifier.create(service.delete("CLI-001")).verifyComplete();
        verify(publisher).publishDeleted("CLI-001");
    }
}

