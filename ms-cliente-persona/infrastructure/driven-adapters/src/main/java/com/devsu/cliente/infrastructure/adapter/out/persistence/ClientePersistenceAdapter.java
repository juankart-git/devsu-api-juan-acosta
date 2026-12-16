package com.devsu.cliente.infrastructure.adapter.out.persistence;

import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.model.Persona;
import com.devsu.cliente.domain.port.out.ClienteRepositoryPort;
import com.devsu.cliente.infrastructure.resilience.DatabaseGuard;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class ClientePersistenceAdapter implements ClienteRepositoryPort {

    private final SpringDataClienteRepository repository;
    private final DatabaseGuard guard;

    public ClientePersistenceAdapter(SpringDataClienteRepository repository, DatabaseGuard guard) {
        this.repository = repository;
        this.guard = guard;
    }

    @Override
    public Mono<Cliente> save(Cliente cliente) {
        return guard.protect(repository.findByClienteId(cliente.clienteId())
                .map(existing -> {
                    ClienteEntity entity = toEntity(cliente);
                    entity.setId(existing.getId());
                    return entity;
                })
                .defaultIfEmpty(toEntity(cliente))
                .flatMap(repository::save)
                .map(this::toDomain));
    }

    @Override
    public Flux<Cliente> findAll() {
        return guard.protect(repository.findAll().map(this::toDomain));
    }

    @Override
    public Mono<Cliente> findByClienteId(String clienteId) {
        return guard.protect(repository.findByClienteId(clienteId).map(this::toDomain));
    }

    @Override
    public Mono<Void> deleteByClienteId(String clienteId) {
        return guard.protect(repository.deleteByClienteId(clienteId));
    }

    @Override
    public Mono<Boolean> existsByClienteId(String clienteId) {
        return guard.protect(repository.existsByClienteId(clienteId));
    }

    @Override
    public Mono<Boolean> existsByIdentificacion(String identificacion) {
        return guard.protect(repository.existsByIdentificacion(identificacion));
    }

    @Override
    public Mono<Boolean> existsByIdentificacionAndClienteIdNot(String identificacion, String clienteId) {
        return guard.protect(repository.existsByIdentificacionAndClienteIdNot(identificacion, clienteId));
    }

    private ClienteEntity toEntity(Cliente cliente) {
        ClienteEntity entity = new ClienteEntity();
        entity.setClienteId(cliente.clienteId());
        entity.setNombre(cliente.persona().nombre());
        entity.setGenero(cliente.persona().genero());
        entity.setEdad(cliente.persona().edad());
        entity.setIdentificacion(cliente.persona().identificacion());
        entity.setDireccion(cliente.persona().direccion());
        entity.setTelefono(cliente.persona().telefono());
        entity.setContrasenaHash(cliente.contrasenaHash());
        entity.setEstado(cliente.estado());
        return entity;
    }

    private Cliente toDomain(ClienteEntity entity) {
        Persona persona = new Persona(
                entity.getNombre(),
                entity.getGenero(),
                entity.getEdad(),
                entity.getIdentificacion(),
                entity.getDireccion(),
                entity.getTelefono()
        );
        return new Cliente(entity.getClienteId(), persona, entity.getContrasenaHash(), Boolean.TRUE.equals(entity.getEstado()));
    }
}

