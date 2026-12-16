package com.devsu.cliente.infrastructure.entrypoints.web;

import com.devsu.cliente.domain.usecases.CreateClienteUseCase;
import com.devsu.cliente.domain.usecases.ManageClienteUseCase;
import com.devsu.cliente.infrastructure.adapter.in.web.ClienteMapper;
import com.devsu.cliente.infrastructure.adapter.in.web.dto.ClienteRequest;
import com.devsu.cliente.infrastructure.constants.ApiConstants;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class ClienteHandler {

    private final CreateClienteUseCase createClienteUseCase;
    private final ManageClienteUseCase manageClienteUseCase;
    private final ClienteMapper mapper;

    public ClienteHandler(CreateClienteUseCase createClienteUseCase,
                          ManageClienteUseCase manageClienteUseCase,
                          ClienteMapper mapper) {
        this.createClienteUseCase = createClienteUseCase;
        this.manageClienteUseCase = manageClienteUseCase;
        this.mapper = mapper;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(ClienteRequest.class)
                .flatMap(dto -> createClienteUseCase.create(mapper.toDomain(dto)))
                .map(mapper::toResponse)
                .flatMap(body -> ServerResponse.status(HttpStatus.CREATED).bodyValue(body));
    }

    public Mono<ServerResponse> findAll(ServerRequest request) {
        return ServerResponse.ok().body(manageClienteUseCase.findAll().map(mapper::toResponse), Object.class);
    }

    public Mono<ServerResponse> findById(ServerRequest request) {
        String clienteId = request.pathVariable(ApiConstants.PATH_VAR_CLIENTE_ID);
        return manageClienteUseCase.findById(clienteId)
                .map(mapper::toResponse)
                .flatMap(ServerResponse.ok()::bodyValue);
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String clienteId = request.pathVariable(ApiConstants.PATH_VAR_CLIENTE_ID);
        return request.bodyToMono(ClienteRequest.class)
                .flatMap(dto -> manageClienteUseCase.update(clienteId, mapper.toDomain(dto)))
                .map(mapper::toResponse)
                .flatMap(ServerResponse.ok()::bodyValue);
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        String clienteId = request.pathVariable(ApiConstants.PATH_VAR_CLIENTE_ID);
        return manageClienteUseCase.delete(clienteId)
                .then(ServerResponse.noContent().build());
    }
}

