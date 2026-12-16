package com.devsu.cuenta.infrastructure.entrypoints.web;

import com.devsu.cuenta.infrastructure.constants.ApiConstants;
import com.devsu.cuenta.domain.usecases.ReporteUseCase;
import com.devsu.cuenta.infrastructure.adapter.in.web.MovimientoMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Component
public class ReporteHandler {

    private final ReporteUseCase reporteUseCase;
    private final MovimientoMapper mapper;

    public ReporteHandler(ReporteUseCase reporteUseCase, MovimientoMapper mapper) {
        this.reporteUseCase = reporteUseCase;
        this.mapper = mapper;
    }

    public Mono<ServerResponse> reporte(ServerRequest request) {
        String clienteId = request.queryParam(ApiConstants.PARAM_CLIENTE).orElseThrow(() -> new IllegalArgumentException(ApiConstants.PARAM_CLIENTE + ApiConstants.PARAM_REQUIRED_SUFFIX));
        LocalDate fechaInicio = LocalDate.parse(request.queryParam(ApiConstants.PARAM_FECHA_INICIO).orElseThrow(() -> new IllegalArgumentException(ApiConstants.PARAM_FECHA_INICIO + ApiConstants.PARAM_REQUIRED_SUFFIX)));
        LocalDate fechaFin = LocalDate.parse(request.queryParam(ApiConstants.PARAM_FECHA_FIN).orElseThrow(() -> new IllegalArgumentException(ApiConstants.PARAM_FECHA_FIN + ApiConstants.PARAM_REQUIRED_SUFFIX)));

        return ServerResponse.ok().body(
                reporteUseCase.reportePorClienteYFecha(fechaInicio, fechaFin, clienteId).map(mapper::toResponse),
                Object.class
        );
    }
}

