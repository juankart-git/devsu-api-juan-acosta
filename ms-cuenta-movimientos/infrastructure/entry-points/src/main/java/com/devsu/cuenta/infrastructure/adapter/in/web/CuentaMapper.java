package com.devsu.cuenta.infrastructure.adapter.in.web;

import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.CuentaRequest;
import com.devsu.cuenta.infrastructure.adapter.in.web.dto.CuentaResponse;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

    public Cuenta toDomain(CuentaRequest request) {
        return new Cuenta(
                request.numeroCuenta(),
                request.tipoCuenta(),
                request.saldoInicial(),
                request.saldoInicial(),
                request.estado(),
                request.clienteId()
        );
    }

    public CuentaResponse toResponse(Cuenta cuenta) {
        return new CuentaResponse(
                cuenta.numeroCuenta(),
                cuenta.tipoCuenta(),
                cuenta.saldoInicial(),
                cuenta.saldoDisponible(),
                cuenta.estado(),
                cuenta.clienteId()
        );
    }
}

