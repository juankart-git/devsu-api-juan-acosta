package com.devsu.cuenta.infrastructure.constants;

public final class ApiConstants {

    public static final String CUENTAS_PATH = "/cuentas";
    public static final String CUENTA_NUMERO_PATH = CUENTAS_PATH + "/{numeroCuenta}";
    public static final String MOVIMIENTOS_PATH = "/movimientos";
    public static final String MOVIMIENTO_ID_PATH = MOVIMIENTOS_PATH + "/{id}";
    public static final String REPORTES_PATH = "/reportes";

    public static final String PATH_VAR_NUMERO_CUENTA = "numeroCuenta";
    public static final String PATH_VAR_ID = "id";

    public static final String PARAM_CLIENTE = "cliente";
    public static final String PARAM_FECHA_INICIO = "fechaInicio";
    public static final String PARAM_FECHA_FIN = "fechaFin";
    public static final String PARAM_REQUIRED_SUFFIX = " es requerido";


    public static final String SCHEMA_SCRIPT = "schema-cuenta.sql";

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

