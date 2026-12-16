package com.devsu.cuenta.infrastructure.constants;
public final class OpenApiConstants {
    public static final String API_TITLE = "ms-cuenta-movimientos API";
    public static final String API_VERSION = "1.0.0";
    public static final String API_DESCRIPTION = "Gestion de cuentas, movimientos y reportes";
    public static final String TAG_CUENTAS = "Cuentas";
    public static final String TAG_MOVIMIENTOS = "Movimientos";
    public static final String TAG_REPORTES = "Reportes";
    public static final String OP_CUENTA_CREATE = "crearCuenta";
    public static final String OP_CUENTA_LIST = "listarCuentas";
    public static final String OP_CUENTA_GET = "obtenerCuenta";
    public static final String OP_CUENTA_UPDATE = "actualizarCuenta";
    public static final String OP_MOV_CREATE = "crearMovimiento";
    public static final String OP_MOV_LIST = "listarMovimientos";
    public static final String OP_MOV_UPDATE = "actualizarMovimiento";
    public static final String OP_REPORTE = "estadoDeCuenta";
    public static final String SUMMARY_CUENTA_CREATE = "Crear cuenta";
    public static final String SUMMARY_CUENTA_LIST = "Listar cuentas";
    public static final String SUMMARY_CUENTA_GET = "Obtener cuenta por numero";
    public static final String SUMMARY_CUENTA_UPDATE = "Actualizar cuenta";
    public static final String SUMMARY_MOV_CREATE = "Registrar movimiento (valor positivo deposito, negativo retiro)";
    public static final String SUMMARY_MOV_LIST = "Listar movimientos";
    public static final String SUMMARY_MOV_UPDATE = "Actualizar movimiento";
    public static final String SUMMARY_REPORTE = "Estado de cuenta por cliente y rango de fechas";
    public static final String CODE_OK = "200";
    public static final String CODE_CREATED = "201";
    public static final String CODE_BAD_REQUEST = "400";
    public static final String CODE_NOT_FOUND = "404";
    public static final String CODE_UNPROCESSABLE = "422";
    public static final String DESC_OK = "Operacion exitosa";
    public static final String DESC_CREATED = "Recurso creado";
    public static final String DESC_BAD_REQUEST = "Solicitud invalida";
    public static final String DESC_NOT_FOUND = "Recurso no encontrado";
    public static final String DESC_SALDO = "Saldo no disponible";
    public static final String PARAM_NUMERO_CUENTA_DESC = "Numero de cuenta";
    public static final String PARAM_ID_DESC = "Identificador del movimiento";
    public static final String PARAM_CLIENTE_DESC = "clienteId del cliente";
    public static final String PARAM_FECHA_INICIO_DESC = "Fecha inicial (yyyy-MM-dd)";
    public static final String PARAM_FECHA_FIN_DESC = "Fecha final (yyyy-MM-dd)";
    private OpenApiConstants() {
    }
}