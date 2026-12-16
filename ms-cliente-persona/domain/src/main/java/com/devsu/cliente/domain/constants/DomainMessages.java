package com.devsu.cliente.domain.constants;

public final class DomainMessages {

    public static final String CLIENTE_ID_REQUIRED = "clienteId es requerido";
    public static final String PERSONA_REQUIRED = "persona es requerida";
    public static final String CREDENTIAL_HASH_REQUIRED = "contrasenaHash es requerida";
    public static final String CREDENTIAL_REQUIRED = "La contrasena es requerida";
    public static final String CLIENTE_NOT_FOUND = "Cliente no encontrado";
    public static final String DATABASE_UNAVAILABLE = "Base de datos no disponible temporalmente. Intente nuevamente mas tarde";
    public static final String CLIENTE_ID_DUPLICATED = "Ya existe un cliente con el clienteId indicado";
    public static final String IDENTIFICACION_DUPLICATED = "Ya existe un cliente con la identificacion indicada";


    private DomainMessages() {
    }
}

