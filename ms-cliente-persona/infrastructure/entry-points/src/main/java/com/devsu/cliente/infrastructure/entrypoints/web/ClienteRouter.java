package com.devsu.cliente.infrastructure.entrypoints.web;
import com.devsu.cliente.infrastructure.adapter.in.web.dto.ClienteRequest;
import com.devsu.cliente.infrastructure.adapter.in.web.dto.ClienteResponse;
import com.devsu.cliente.infrastructure.constants.ApiConstants;
import com.devsu.cliente.infrastructure.constants.OpenApiConstants;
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
import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.PUT;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;
@Configuration
public class ClienteRouter {
    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = ApiConstants.CLIENTES_PATH, method = RequestMethod.POST,
                    beanClass = ClienteHandler.class, beanMethod = "create",
                    operation = @Operation(
                            operationId = OpenApiConstants.OP_CREATE, summary = OpenApiConstants.SUMMARY_CREATE,
                            tags = OpenApiConstants.TAG_CLIENTES,
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = ClienteRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_CREATED, description = OpenApiConstants.DESC_CREATED,
                                            content = @Content(schema = @Schema(implementation = ClienteResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_BAD_REQUEST, description = OpenApiConstants.DESC_BAD_REQUEST)
                            })),
            @RouterOperation(
                    path = ApiConstants.CLIENTES_PATH, method = RequestMethod.GET,
                    beanClass = ClienteHandler.class, beanMethod = "findAll",
                    operation = @Operation(
                            operationId = OpenApiConstants.OP_LIST, summary = OpenApiConstants.SUMMARY_LIST,
                            tags = OpenApiConstants.TAG_CLIENTES,
                            responses = @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ClienteResponse.class)))))),
            @RouterOperation(
                    path = ApiConstants.CLIENTE_ID_PATH, method = RequestMethod.GET,
                    beanClass = ClienteHandler.class, beanMethod = "findById",
                    operation = @Operation(
                            operationId = OpenApiConstants.OP_GET, summary = OpenApiConstants.SUMMARY_GET,
                            tags = OpenApiConstants.TAG_CLIENTES,
                            parameters = @Parameter(name = ApiConstants.PATH_VAR_CLIENTE_ID, in = ParameterIn.PATH,
                                    required = true, description = OpenApiConstants.PARAM_CLIENTE_ID_DESC),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                            content = @Content(schema = @Schema(implementation = ClienteResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND)
                            })),
            @RouterOperation(
                    path = ApiConstants.CLIENTE_ID_PATH, method = RequestMethod.PUT,
                    beanClass = ClienteHandler.class, beanMethod = "update",
                    operation = @Operation(
                            operationId = OpenApiConstants.OP_UPDATE, summary = OpenApiConstants.SUMMARY_UPDATE,
                            tags = OpenApiConstants.TAG_CLIENTES,
                            parameters = @Parameter(name = ApiConstants.PATH_VAR_CLIENTE_ID, in = ParameterIn.PATH,
                                    required = true, description = OpenApiConstants.PARAM_CLIENTE_ID_DESC),
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = ClienteRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_OK, description = OpenApiConstants.DESC_OK,
                                            content = @Content(schema = @Schema(implementation = ClienteResponse.class))),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND)
                            })),
            @RouterOperation(
                    path = ApiConstants.CLIENTE_ID_PATH, method = RequestMethod.DELETE,
                    beanClass = ClienteHandler.class, beanMethod = "delete",
                    operation = @Operation(
                            operationId = OpenApiConstants.OP_DELETE, summary = OpenApiConstants.SUMMARY_DELETE,
                            tags = OpenApiConstants.TAG_CLIENTES,
                            parameters = @Parameter(name = ApiConstants.PATH_VAR_CLIENTE_ID, in = ParameterIn.PATH,
                                    required = true, description = OpenApiConstants.PARAM_CLIENTE_ID_DESC),
                            responses = {
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NO_CONTENT, description = OpenApiConstants.DESC_NO_CONTENT),
                                    @ApiResponse(responseCode = OpenApiConstants.CODE_NOT_FOUND, description = OpenApiConstants.DESC_NOT_FOUND)
                            }))
    })
    RouterFunction<ServerResponse> clienteRoutes(ClienteHandler handler) {
        return route(POST(ApiConstants.CLIENTES_PATH), handler::create)
                .andRoute(GET(ApiConstants.CLIENTES_PATH), handler::findAll)
                .andRoute(GET(ApiConstants.CLIENTE_ID_PATH), handler::findById)
                .andRoute(PUT(ApiConstants.CLIENTE_ID_PATH), handler::update)
                .andRoute(DELETE(ApiConstants.CLIENTE_ID_PATH), handler::delete);
    }
}