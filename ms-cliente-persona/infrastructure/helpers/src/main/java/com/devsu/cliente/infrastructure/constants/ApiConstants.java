package com.devsu.cliente.infrastructure.constants;

public final class ApiConstants {

    public static final String CLIENTES_PATH = "/clientes";
    public static final String CLIENTE_ID_PATH = CLIENTES_PATH + "/{clienteId}";
    public static final String PATH_VAR_CLIENTE_ID = "clienteId";


    public static final String SCHEMA_SCRIPT = "schema-cliente.sql";

    public static final String ERROR_TIMESTAMP = "timestamp";
    public static final String ERROR_STATUS = "status";
    public static final String ERROR_ERROR = "error";
    public static final String ERROR_MESSAGE = "message";
    public static final String ERROR_PATH = "path";
    public static final String INTERNAL_ERROR_MESSAGE = "Error interno";
    public static final String INVALID_REQUEST_MESSAGE = "Solicitud invalida: el cuerpo o los parametros no tienen el formato esperado";
    public static final String DATA_INTEGRITY_MESSAGE = "La operacion viola una restriccion de integridad de datos";
    public static final String UNKNOWN_ERROR = "Error";
    public static final String RETRY_AFTER_SECONDS = "15";

    private ApiConstants() {
    }
}

