package com.devsu.cuenta.infrastructure.entrypoints.web;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.CuentaRequest;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.CuentaResponse;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.MovimientoRequest;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.MovimientoResponse;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.ReporteItemResponse;
import com.devsu.cuenta.infrastructure.constants.ApiConstants;
import com.devsu.cuenta.infrastructure.constants.OpenApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;
@Configuration
public class CuentaMovimientosRouter {
    @Bean
    @RouterOperations({
            @RouterOperation(path = ApiConstants.CUENTAS_PATH, method = RequestMethod.POST,
                    beanClass = CuentaHandler.class, beanMethod = "create",
                    operation = @Operation(operationId = OpenApiConstants.OP_CUENTA_CREATE,
                            summary = OpenApiConstants.SUMMARY_CUENTA_CREATE, tags = OpenApiConstants.TAG_CUENTAS,
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = CuentaRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_CREATED, description = OpenApiConstants.DESC_CREATED,
                                            content = @Content(schema = @Schema(implementation = CuentaResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_BAD_REQUEST, description = OpenApiConstants.DESC_BAD_REQUEST)
                            })),
            @RouterOperation(path = ApiConstants.CUENTAS_PATH, method = RequestMethod.GET,
                    beanClass = CuentaHandler.class, beanMethod = "findAll",
                    operation = @Operation(operationId = OpenApiConstants.OP_CUENTA_LIST,
                            summary = OpenApiConstants.SUMMARY_CUENTA_LIST, tags = OpenApiConstants.TAG_CUENTAS,
                            responses = @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = CuentaResponse.class)))))),
            @RouterOperation(path = ApiConstants.CUENTA_NUMERO_PATH, method = RequestMethod.GET,
                    beanClass = CuentaHandler.class, beanMethod = "findByNumero",
                    operation = @Operation(operationId = OpenApiConstants.OP_CUENTA_GET,
                            summary = OpenApiConstants.SUMMARY_CUENTA_GET, tags = OpenApiConstants.TAG_CUENTAS,
                            parameters = @Parameter(name = ApiConstants.PATH_VAR_NUMERO_CUENTA, in = ParameterIn.PATH,
                                    required = true, description = OpenApiConstants.PARAM_NUMERO_CUENTA_DESC),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                            content = @Content(schema = @Schema(implementation = CuentaResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND)
                            })),
            @RouterOperation(path = ApiConstants.CUENTA_NUMERO_PATH, method = RequestMethod.PUT,
                    beanClass = CuentaHandler.class, beanMethod = "update",
                    operation = @Operation(operationId = OpenApiConstants.OP_CUENTA_UPDATE,
                            summary = OpenApiConstants.SUMMARY_CUENTA_UPDATE, tags = OpenApiConstants.TAG_CUENTAS,
                            parameters = @Parameter(name = ApiConstants.PATH_VAR_NUMERO_CUENTA, in = ParameterIn.PATH,
                                    required = true, description = OpenApiConstants.PARAM_NUMERO_CUENTA_DESC),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = CuentaRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                            content = @Content(schema = @Schema(implementation = CuentaResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND)
                            })),
            @RouterOperation(path = ApiConstants.MOVIMIENTOS_PATH, method = RequestMethod.POST,
                    beanClass = MovimientoHandler.class, beanMethod = "create",
                    operation = @Operation(operationId = OpenApiConstants.OP_MOV_CREATE,
                            summary = OpenApiConstants.SUMMARY_MOV_CREATE, tags = OpenApiConstants.TAG_MOVIMIENTOS,
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = MovimientoRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_CREATED, description = OpenApiConstants.DESC_CREATED,
                                            content = @Content(schema = @Schema(implementation = MovimientoResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_UNPROCESSABLE, description = OpenApiConstants.DESC_SALDO)
                            })),
            @RouterOperation(path = ApiConstants.MOVIMIENTOS_PATH, method = RequestMethod.GET,
                    beanClass = MovimientoHandler.class, beanMethod = "findAll",
                    operation = @Operation(operationId = OpenApiConstants.OP_MOV_LIST,
                            summary = OpenApiConstants.SUMMARY_MOV_LIST, tags = OpenApiConstants.TAG_MOVIMIENTOS,
                            responses = @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = MovimientoResponse.class)))))),
            @RouterOperation(path = ApiConstants.MOVIMIENTO_ID_PATH, method = RequestMethod.PUT,
                    beanClass = MovimientoHandler.class, beanMethod = "update",
                    operation = @Operation(operationId = OpenApiConstants.OP_MOV_UPDATE,
                            summary = OpenApiConstants.SUMMARY_MOV_UPDATE, tags = OpenApiConstants.TAG_MOVIMIENTOS,
                            parameters = @Parameter(name = ApiConstants.PATH_VAR_ID, in = ParameterIn.PATH,
                                    required = true, description = OpenApiConstants.PARAM_ID_DESC),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = MovimientoRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                            content = @Content(schema = @Schema(implementation = MovimientoResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_UNPROCESSABLE, description = OpenApiConstants.DESC_SALDO)
                            })),
            @RouterOperation(path = ApiConstants.REPORTES_PATH, method = RequestMethod.GET,
                    beanClass = ReporteHandler.class, beanMethod = "reporte",
                    operation = @Operation(operationId = OpenApiConstants.OP_REPORTE,
                            summary = OpenApiConstants.SUMMARY_REPORTE, tags = OpenApiConstants.TAG_REPORTES,
                            parameters = {
                                    @Parameter(name = ApiConstants.PARAM_CLIENTE, in = ParameterIn.QUERY, required = true,
                                            description = OpenApiConstants.PARAM_CLIENTE_DESC),
                                    @Parameter(name = ApiConstants.PARAM_FECHA_INICIO, in = ParameterIn.QUERY, required = true,
                                            description = OpenApiConstants.PARAM_FECHA_INICIO_DESC),
                                    @Parameter(name = ApiConstants.PARAM_FECHA_FIN, in = ParameterIn.QUERY, required = true,
                                            description = OpenApiConstants.PARAM_FECHA_FIN_DESC)
                            },
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ReporteItemResponse.class)))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_BAD_REQUEST, description = OpenApiConstants.DESC_BAD_REQUEST)
                            }))
    })
    RouterFunction<ServerResponse> cuentaRoutes(CuentaHandler cuentaHandler,
                                                MovimientoHandler movimientoHandler,
                                                ReporteHandler reporteHandler) {
        return route(POST(ApiConstants.CUENTAS_PATH), cuentaHandler::create)
                .andRoute(GET(ApiConstants.CUENTAS_PATH), cuentaHandler::findAll)
                .andRoute(GET(ApiConstants.CUENTA_NUMERO_PATH), cuentaHandler::findByNumero)
                .andRoute(PUT(ApiConstants.CUENTA_NUMERO_PATH), cuentaHandler::update)
                .andRoute(POST(ApiConstants.MOVIMIENTOS_PATH), movimientoHandler::create)
                .andRoute(GET(ApiConstants.MOVIMIENTOS_PATH), movimientoHandler::findAll)
                .andRoute(PUT(ApiConstants.MOVIMIENTO_ID_PATH), movimientoHandler::update)
                .andRoute(GET(ApiConstants.REPORTES_PATH), reporteHandler::reporte);
    }
}