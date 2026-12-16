package com.devsu.cuenta.infrastructure.entrypoints.web;

import com.devsu.cuenta.infrastructure.constants.ApiConstants;
import com.devsu.cuenta.domain.usecases.CuentaUseCase;
import com.devsu.cuenta.infrastructure.adapter.in.web.CuentaMapper;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.CuentaRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class CuentaHandler {

    private final CuentaUseCase cuentaUseCase;
    private final CuentaMapper mapper;

    public CuentaHandler(CuentaUseCase cuentaUseCase, CuentaMapper mapper) {
        this.cuentaUseCase = cuentaUseCase;
        this.mapper = mapper;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(CuentaRequest.class)
                .flatMap(dto -> cuentaUseCase.create(mapper.toDomain(dto)))
                .map(mapper::toResponse)
                .flatMap(body -> ServerResponse.status(HttpStatus.CREATED).bodyValue(body));
    }

    public Mono<ServerResponse> findAll(ServerRequest request) {
        return ServerResponse.ok().body(cuentaUseCase.findAll().map(mapper::toResponse), Object.class);
    }

    public Mono<ServerResponse> findByNumero(ServerRequest request) {
        return cuentaUseCase.findByNumero(request.pathVariable(ApiConstants.PATH_VAR_NUMERO_CUENTA))
                .map(mapper::toResponse)
                .flatMap(ServerResponse.ok()::bodyValue);
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String numeroCuenta = request.pathVariable(ApiConstants.PATH_VAR_NUMERO_CUENTA);
        return request.bodyToMono(CuentaRequest.class)
                .flatMap(dto -> cuentaUseCase.update(numeroCuenta, mapper.toDomain(dto)))
                .map(mapper::toResponse)
                .flatMap(ServerResponse.ok()::bodyValue);
    }
}

