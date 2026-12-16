package com.devsu.cliente.infrastructure.constants;

public final class OpenApiConstants {

    public static final String API_TITLE = "ms-cliente-persona API";
    public static final String API_VERSION = "1.0.0";
    public static final String API_DESCRIPTION = "Gestion de clientes y personas";

    public static final String TAG_CLIENTES = "Clientes";

    public static final String OP_CREATE = "crearCliente";
    public static final String OP_LIST = "listarClientes";
    public static final String OP_GET = "obtenerCliente";
    public static final String OP_UPDATE = "actualizarCliente";
    public static final String OP_DELETE = "eliminarCliente";

    public static final String SUMMARY_CREATE = "Crear cliente";
    public static final String SUMMARY_LIST = "Listar clientes";
    public static final String SUMMARY_GET = "Obtener cliente por clienteId";
    public static final String SUMMARY_UPDATE = "Actualizar cliente";
    public static final String SUMMARY_DELETE = "Eliminar cliente";

    public static final String CODE_OK = "200";
    public static final String CODE_CREATED = "201";
    public static final String CODE_NO_CONTENT = "204";
    public static final String CODE_BAD_REQUEST = "400";
    public static final String CODE_NOT_FOUND = "404";

    public static final String DESC_OK = "Operacion exitosa";
    public static final String DESC_CREATED = "Cliente creado";
    public static final String DESC_NO_CONTENT = "Cliente eliminado";
    public static final String DESC_BAD_REQUEST = "Solicitud invalida";
    public static final String DESC_NOT_FOUND = "Cliente no encontrado";

    public static final String PARAM_CLIENTE_ID_DESC = "Identificador del cliente";

    private OpenApiConstants() {
    }
}

