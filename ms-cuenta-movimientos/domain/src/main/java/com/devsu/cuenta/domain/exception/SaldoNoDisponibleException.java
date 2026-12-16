package com.devsu.cuenta.domain.exception;

import com.devsu.cuenta.domain.constants.DomainMessages;
public class SaldoNoDisponibleException extends DomainException {
    public SaldoNoDisponibleException() {
        super(DomainMessages.SALDO_NO_DISPONIBLE);
    }
}

