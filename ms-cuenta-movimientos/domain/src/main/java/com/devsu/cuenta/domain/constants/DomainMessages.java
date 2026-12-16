package com.devsu.cuenta.domain.constants;

public final class DomainMessages {

    public static final String NUMERO_CUENTA_REQUIRED = "numeroCuenta es requerido";
    public static final String TIPO_CUENTA_REQUIRED = "tipoCuenta es requerido";
    public static final String SALDO_INICIAL_REQUIRED = "saldoInicial es requerido";
    public static final String SALDO_DISPONIBLE_REQUIRED = "saldoDisponible es requerido";
    public static final String CLIENTE_ID_REQUIRED = "clienteId es requerido";
    public static final String FECHA_REQUIRED = "fecha es requerida";
    public static final String TIPO_MOVIMIENTO_REQUIRED = "tipoMovimiento es requerido";
    public static final String VALOR_REQUIRED = "valor es requerido";
    public static final String SALDO_REQUIRED = "saldo es requerido";

    public static final String SALDO_NO_DISPONIBLE = "Saldo no disponible";
    public static final String CUENTA_NOT_FOUND = "Cuenta no encontrada";
    public static final String CUENTA_DUPLICATED = "Ya existe una cuenta con el numeroCuenta indicado";
    public static final String MOVIMIENTO_NOT_FOUND = "Movimiento no encontrado";
    public static final String CLIENTE_INACTIVE_OR_MISSING = "Cliente no existe o esta inactivo";
    public static final String UNKNOWN_CLIENT_NAME = "Desconocido";
    public static final String DATABASE_UNAVAILABLE = "Base de datos no disponible temporalmente. Intente nuevamente mas tarde";

    private DomainMessages() {
    }
}

