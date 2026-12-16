package com.devsu.cliente.domain.model;

import com.devsu.cliente.domain.constants.DomainMessages;

import java.util.Objects;

public final class Cliente {
    private final String clienteId;
    private final Persona persona;
    private final String contrasenaHash;
    private final boolean estado;

    public Cliente(String clienteId, Persona persona, String contrasenaHash, boolean estado) {
        this.clienteId = Objects.requireNonNull(clienteId, DomainMessages.CLIENTE_ID_REQUIRED);
        this.persona = Objects.requireNonNull(persona, DomainMessages.PERSONA_REQUIRED);
        this.contrasenaHash = Objects.requireNonNull(contrasenaHash, DomainMessages.CREDENTIAL_HASH_REQUIRED);
        this.estado = estado;
    }

    public String clienteId() {
        return clienteId;
    }

    public Persona persona() {
        return persona;
    }

    public String contrasenaHash() {
        return contrasenaHash;
    }

    public boolean estado() {
        return estado;
    }

    public Cliente withPasswordHash(String hash) {
        return new Cliente(clienteId, persona, hash, estado);
    }

    public Cliente withEstado(boolean nuevoEstado) {
        return new Cliente(clienteId, persona, contrasenaHash, nuevoEstado);
    }
}

