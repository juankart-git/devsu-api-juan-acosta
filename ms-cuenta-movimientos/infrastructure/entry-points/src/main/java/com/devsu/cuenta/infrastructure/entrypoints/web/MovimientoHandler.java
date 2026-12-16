package com.devsu.cuenta.infrastructure.entrypoints.web;

import com.devsu.cuenta.infrastructure.constants.ApiConstants;
import com.devsu.cuenta.domain.usecases.MovimientoUseCase;
import com.devsu.cuenta.infrastructure.adapter.in.web.MovimientoMapper;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.MovimientoRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class MovimientoHandler {

    private final MovimientoUseCase movimientoUseCase;
    private final MovimientoMapper mapper;

    public MovimientoHandler(MovimientoUseCase movimientoUseCase, MovimientoMapper mapper) {
        this.movimientoUseCase = movimientoUseCase;
        this.mapper = mapper;
    }

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(MovimientoRequest.class)
                .flatMap(dto -> movimientoUseCase.create(mapper.toDomain(dto)))
                .map(mapper::toResponse)
                .flatMap(body -> ServerResponse.status(HttpStatus.CREATED).bodyValue(body));
    }

    public Mono<ServerResponse> findAll(ServerRequest request) {
        return ServerResponse.ok().body(movimientoUseCase.findAll().map(mapper::toResponse), Object.class);
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable(ApiConstants.PATH_VAR_ID));
        return request.bodyToMono(MovimientoRequest.class)
                .flatMap(dto -> movimientoUseCase.update(id, mapper.toDomain(dto)))
                .map(mapper::toResponse)
                .flatMap(ServerResponse.ok()::bodyValue);
    }
}

