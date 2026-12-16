package com.devsu.cliente.application;

import lombok.extern.slf4j.Slf4j;
import com.devsu.cliente.domain.constants.DomainMessages;
import com.devsu.cliente.domain.exception.DomainValidationException;
import com.devsu.cliente.domain.exception.DuplicateResourceException;
import com.devsu.cliente.domain.exception.NotFoundException;
import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.usecases.CreateClienteUseCase;
import com.devsu.cliente.domain.usecases.ManageClienteUseCase;
import com.devsu.cliente.domain.port.out.ClienteEventPublisherPort;
import com.devsu.cliente.domain.port.out.ClienteRepositoryPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class ClienteService implements CreateClienteUseCase, ManageClienteUseCase {

    private final ClienteRepositoryPort repository;
    private final ClienteEventPublisherPort eventPublisher;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(ClienteRepositoryPort repository,
                          ClienteEventPublisherPort eventPublisher,
                          PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Mono<Cliente> create(Cliente clienteConPasswordPlano) {
        if (clienteConPasswordPlano.contrasenaHash() == null || clienteConPasswordPlano.contrasenaHash().isBlank()) {
            return Mono.error(new DomainValidationException(DomainMessages.CREDENTIAL_REQUIRED));
        }

        Cliente hashed = clienteConPasswordPlano.withPasswordHash(passwordEncoder.encode(clienteConPasswordPlano.contrasenaHash()));

        return ensureNotDuplicated(repository.existsByClienteId(hashed.clienteId()), DomainMessages.CLIENTE_ID_DUPLICATED)
                .then(ensureNotDuplicated(repository.existsByIdentificacion(hashed.persona().identificacion()), DomainMessages.IDENTIFICACION_DUPLICATED))
                .then(Mono.defer(() -> repository.save(hashed)))
                .flatMap(saved -> eventPublisher.publishCreatedOrUpdated(saved).thenReturn(saved))
                .doOnSuccess(saved -> log.info("Cliente creado: clienteId={}", saved.clienteId()));
    }

    private Mono<Void> ensureNotDuplicated(Mono<Boolean> exists, String message) {
        return exists.flatMap(found -> {
            if (Boolean.TRUE.equals(found)) {
                log.warn("Cliente rechazado: {}", message);
                return Mono.<Void>error(new DuplicateResourceException(message));
            }
            return Mono.<Void>empty();
        });
    }

    @Override
    public Flux<Cliente> findAll() {
        return repository.findAll();
    }

    @Override
    public Mono<Cliente> findById(String clienteId) {
        return repository.findByClienteId(clienteId)
                .switchIfEmpty(Mono.error(new NotFoundException(DomainMessages.CLIENTE_NOT_FOUND)));
    }

    @Override
    public Mono<Cliente> update(String clienteId, Cliente clienteConPasswordPlano) {
        return findById(clienteId)
                .flatMap(existing -> {
                    String password = clienteConPasswordPlano.contrasenaHash();
                    String hashed = (password == null || password.isBlank())
                            ? existing.contrasenaHash()
                            : passwordEncoder.encode(password);

                    Cliente updated = new Cliente(
                            existing.clienteId(),
                            clienteConPasswordPlano.persona(),
                            hashed,
                            clienteConPasswordPlano.estado()
                    );
                    return ensureNotDuplicated(
                            repository.existsByIdentificacionAndClienteIdNot(updated.persona().identificacion(), existing.clienteId()),
                            DomainMessages.IDENTIFICACION_DUPLICATED)
                            .then(Mono.defer(() -> repository.save(updated)))
                            .flatMap(saved -> eventPublisher.publishCreatedOrUpdated(saved).thenReturn(saved))
                            .doOnSuccess(saved -> log.info("Cliente actualizado: clienteId={}", saved.clienteId()));
                });
    }

    @Override
    public Mono<Void> delete(String clienteId) {
        return findById(clienteId)
                .then(repository.deleteByClienteId(clienteId))
                .then(eventPublisher.publishDeleted(clienteId))
                .doOnSuccess(v -> log.info("Cliente eliminado: clienteId={}", clienteId));
    }
}

