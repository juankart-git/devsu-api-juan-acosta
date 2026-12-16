package com.devsu.cuenta.application;

import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.model.TipoCuenta;
import com.devsu.cuenta.domain.exception.BusinessValidationException;
import com.devsu.cuenta.domain.exception.DuplicateResourceException;
import com.devsu.cuenta.domain.exception.NotFoundException;
import com.devsu.cuenta.domain.port.out.ClienteMirrorRepositoryPort;
import com.devsu.cuenta.domain.port.out.CuentaRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

class CuentaServiceTest {

    private CuentaRepositoryPort cuentaRepository;
    private ClienteMirrorRepositoryPort clienteMirrorRepository;
    private CuentaService service;

    @BeforeEach
    void setUp() {
        cuentaRepository = Mockito.mock(CuentaRepositoryPort.class);
        clienteMirrorRepository = Mockito.mock(ClienteMirrorRepositoryPort.class);
        service = new CuentaService(cuentaRepository, clienteMirrorRepository);
    }

    @Test
    void shouldCreateCuentaWhenClienteIsActive() {
        Cuenta cuenta = new Cuenta("123456", TipoCuenta.AHORROS, new BigDecimal("100"), new BigDecimal("100"), true, "CLI-001");

        when(cuentaRepository.findByNumeroCuenta("123456")).thenReturn(Mono.empty());
        when(clienteMirrorRepository.existsActiveByClienteId("CLI-001")).thenReturn(Mono.just(true));
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(service.create(cuenta))
                .assertNext(saved -> org.junit.jupiter.api.Assertions.assertEquals("123456", saved.numeroCuenta()))
                .verifyComplete();
    }

    private Cuenta cuenta() {
        return new Cuenta("123456", TipoCuenta.AHORROS, new BigDecimal("100"), new BigDecimal("75"), true, "CLI-001");
    }

    @Test
    void shouldRejectDuplicateAccount() {
        when(cuentaRepository.findByNumeroCuenta("123456")).thenReturn(Mono.just(cuenta()));
        StepVerifier.create(service.create(cuenta())).expectError(DuplicateResourceException.class).verify();
        verify(cuentaRepository, never()).save(any());
    }

    @Test
    void shouldRejectInactiveClient() {
        when(cuentaRepository.findByNumeroCuenta("123456")).thenReturn(Mono.empty());
        when(clienteMirrorRepository.existsActiveByClienteId("CLI-001")).thenReturn(Mono.just(false));
        StepVerifier.create(service.create(cuenta())).expectError(BusinessValidationException.class).verify();
    }

    @Test
    void shouldFindAndListAccounts() {
        Cuenta cuenta = cuenta();
        when(cuentaRepository.findByNumeroCuenta("123456")).thenReturn(Mono.just(cuenta));
        when(cuentaRepository.findAll()).thenReturn(Flux.just(cuenta));
        StepVerifier.create(service.findByNumero("123456")).expectNext(cuenta).verifyComplete();
        StepVerifier.create(service.findAll()).expectNext(cuenta).verifyComplete();
    }

    @Test
    void shouldReportMissingAccount() {
        when(cuentaRepository.findByNumeroCuenta("missing")).thenReturn(Mono.empty());
        StepVerifier.create(service.findByNumero("missing")).expectError(NotFoundException.class).verify();
    }

    @Test
    void shouldUpdateWithoutChangingAvailableBalanceOrOwner() {
        when(cuentaRepository.findByNumeroCuenta("123456")).thenReturn(Mono.just(cuenta()));
        when(cuentaRepository.save(any())).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        Cuenta request = new Cuenta("other", TipoCuenta.CORRIENTE, BigDecimal.TEN, BigDecimal.ZERO, false, "other");
        StepVerifier.create(service.update("123456", request)).assertNext(updated -> {
            org.junit.jupiter.api.Assertions.assertEquals("CLI-001", updated.clienteId());
            org.junit.jupiter.api.Assertions.assertEquals(new BigDecimal("75"), updated.saldoDisponible());
            org.junit.jupiter.api.Assertions.assertEquals(TipoCuenta.CORRIENTE, updated.tipoCuenta());
        }).verifyComplete();
    }
}

