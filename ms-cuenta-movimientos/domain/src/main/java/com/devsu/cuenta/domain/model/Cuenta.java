package com.devsu.cuenta.domain.model;

import com.devsu.cuenta.domain.constants.DomainMessages;
import java.math.BigDecimal;
import java.util.Objects;

public final class Cuenta {
    private final String numeroCuenta;
    private final TipoCuenta tipoCuenta;
    private final BigDecimal saldoInicial;
    private final BigDecimal saldoDisponible;
    private final boolean estado;
    private final String clienteId;

    public Cuenta(String numeroCuenta, TipoCuenta tipoCuenta, BigDecimal saldoInicial, BigDecimal saldoDisponible, boolean estado, String clienteId) {
        this.numeroCuenta = Objects.requireNonNull(numeroCuenta, DomainMessages.NUMERO_CUENTA_REQUIRED);
        this.tipoCuenta = Objects.requireNonNull(tipoCuenta, DomainMessages.TIPO_CUENTA_REQUIRED);
        this.saldoInicial = Objects.requireNonNull(saldoInicial, DomainMessages.SALDO_INICIAL_REQUIRED);
        this.saldoDisponible = Objects.requireNonNull(saldoDisponible, DomainMessages.SALDO_DISPONIBLE_REQUIRED);
        this.estado = estado;
        this.clienteId = Objects.requireNonNull(clienteId, DomainMessages.CLIENTE_ID_REQUIRED);
    }

    public String numeroCuenta() {
        return numeroCuenta;
    }

    public TipoCuenta tipoCuenta() {
        return tipoCuenta;
    }

    public BigDecimal saldoInicial() {
        return saldoInicial;
    }

    public BigDecimal saldoDisponible() {
        return saldoDisponible;
    }

    public boolean estado() {
        return estado;
    }

    public String clienteId() {
        return clienteId;
    }

    public Cuenta withSaldoDisponible(BigDecimal nuevoSaldo) {
        return new Cuenta(numeroCuenta, tipoCuenta, saldoInicial, nuevoSaldo, estado, clienteId);
    }
}

