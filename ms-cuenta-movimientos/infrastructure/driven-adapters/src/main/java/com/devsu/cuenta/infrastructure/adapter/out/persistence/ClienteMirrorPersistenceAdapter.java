package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import com.devsu.cuenta.domain.port.out.ClienteMirrorRepositoryPort;
import com.devsu.cuenta.infrastructure.resilience.DatabaseGuard;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class ClienteMirrorPersistenceAdapter implements ClienteMirrorRepositoryPort {

    private final SpringDataClienteMirrorRepository repository;
    private final DatabaseGuard guard;

    public ClienteMirrorPersistenceAdapter(SpringDataClienteMirrorRepository repository, DatabaseGuard guard) {
        this.repository = repository;
        this.guard = guard;
    }

    @Override
    public Mono<Boolean> existsActiveByClienteId(String clienteId) {
        return guard.protect(repository.findByClienteId(clienteId)
                .map(entity -> Boolean.TRUE.equals(entity.getEstado()))
                .defaultIfEmpty(false));
    }

    @Override
    public Mono<String> findNombreByClienteId(String clienteId) {
        return guard.protect(repository.findByClienteId(clienteId).map(ClienteMirrorEntity::getNombre));
    }

    @Override
    public Mono<Void> upsert(String clienteId, String nombre, Boolean estado) {
        return guard.protect(repository.findByClienteId(clienteId)
                .defaultIfEmpty(new ClienteMirrorEntity())
                .flatMap(entity -> {
                    entity.setClienteId(clienteId);
                    entity.setNombre(nombre);
                    entity.setEstado(Boolean.TRUE.equals(estado));
                    return repository.save(entity);
                })
                .then());
    }

    @Override
    public Mono<Void> delete(String clienteId) {
        return guard.protect(repository.deleteByClienteId(clienteId));
    }
}

