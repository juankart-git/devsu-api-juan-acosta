package com.devsu.cuenta.domain.usecases;

import com.devsu.cuenta.domain.model.ReporteItem;
import reactor.core.publisher.Flux;

import java.time.LocalDate;

public interface ReporteUseCase {
    Flux<ReporteItem> reportePorClienteYFecha(LocalDate desde, LocalDate hasta, String clienteId);
}

