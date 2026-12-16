package com.devsu.cuenta.domain.model;

import com.devsu.cuenta.domain.constants.DomainMessages;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Movimiento {
    private final Long id;
    private final LocalDateTime fecha;
    private final TipoMovimiento tipoMovimiento;
    private final BigDecimal valor;
    private final BigDecimal saldo;
    private final String numeroCuenta;

    public Movimiento(Long id,
                      LocalDateTime fecha,
                      TipoMovimiento tipoMovimiento,
                      BigDecimal valor,
                      BigDecimal saldo,
                      String numeroCuenta) {
        this.id = id;
        this.fecha = Objects.requireNonNull(fecha, DomainMessages.FECHA_REQUIRED);
        this.tipoMovimiento = Objects.requireNonNull(tipoMovimiento, DomainMessages.TIPO_MOVIMIENTO_REQUIRED);
        this.valor = Objects.requireNonNull(valor, DomainMessages.VALOR_REQUIRED);
        this.saldo = Objects.requireNonNull(saldo, DomainMessages.SALDO_REQUIRED);
        this.numeroCuenta = Objects.requireNonNull(numeroCuenta, DomainMessages.NUMERO_CUENTA_REQUIRED);
    }

    public Long id() {
        return id;
    }

    public LocalDateTime fecha() {
        return fecha;
    }

    public TipoMovimiento tipoMovimiento() {
        return tipoMovimiento;
    }

    public BigDecimal valor() {
        return valor;
    }

    public BigDecimal saldo() {
        return saldo;
    }

    public String numeroCuenta() {
        return numeroCuenta;
    }
}

