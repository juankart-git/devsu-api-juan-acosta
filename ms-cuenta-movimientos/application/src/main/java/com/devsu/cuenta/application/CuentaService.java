package com.devsu.cuenta.application;

import lombok.extern.slf4j.Slf4j;
import com.devsu.cuenta.domain.constants.DomainMessages;
import com.devsu.cuenta.domain.exception.BusinessValidationException;
import com.devsu.cuenta.domain.exception.DuplicateResourceException;
import com.devsu.cuenta.domain.exception.NotFoundException;
import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.usecases.CuentaUseCase;
import com.devsu.cuenta.domain.port.out.ClienteMirrorRepositoryPort;
import com.devsu.cuenta.domain.port.out.CuentaRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class CuentaService implements CuentaUseCase {

    private final CuentaRepositoryPort cuentaRepository;
    private final ClienteMirrorRepositoryPort clienteMirrorRepository;

    public CuentaService(CuentaRepositoryPort cuentaRepository,
                        ClienteMirrorRepositoryPort clienteMirrorRepository) {
        this.cuentaRepository = cuentaRepository;
        this.clienteMirrorRepository = clienteMirrorRepository;
    }

    @Override
    public Mono<Cuenta> create(Cuenta cuenta) {
        return cuentaRepository.findByNumeroCuenta(cuenta.numeroCuenta())
                .flatMap(found -> Mono.<Cuenta>error(new DuplicateResourceException(DomainMessages.CUENTA_DUPLICATED)))
                .switchIfEmpty(Mono.defer(() -> clienteMirrorRepository.existsActiveByClienteId(cuenta.clienteId())
                        .flatMap(exists -> {
                            if (Boolean.TRUE.equals(exists)) {
                                return cuentaRepository.save(cuenta)
                                        .doOnSuccess(saved -> log.info("Cuenta creada: numeroCuenta={}, clienteId={}",
                                                saved.numeroCuenta(), saved.clienteId()));
                            }
                            log.warn("Cuenta rechazada: cliente inactivo o inexistente, clienteId={}", cuenta.clienteId());
                            return Mono.<Cuenta>error(new BusinessValidationException(DomainMessages.CLIENTE_INACTIVE_OR_MISSING));
                        })));
    }

    @Override
    public Flux<Cuenta> findAll() {
        return cuentaRepository.findAll();
    }

    @Override
    public Mono<Cuenta> findByNumero(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .switchIfEmpty(Mono.error(new NotFoundException(DomainMessages.CUENTA_NOT_FOUND)));
    }

    @Override
    public Mono<Cuenta> update(String numeroCuenta, Cuenta cuenta) {
        return findByNumero(numeroCuenta)
                .flatMap(existing -> {
                    Cuenta updated = new Cuenta(
                            existing.numeroCuenta(),
                            cuenta.tipoCuenta(),
                            cuenta.saldoInicial(),
                            existing.saldoDisponible(),
                            cuenta.estado(),
                            existing.clienteId()
                    );
                    return cuentaRepository.save(updated)
                            .doOnSuccess(saved -> log.info("Cuenta actualizada: numeroCuenta={}", saved.numeroCuenta()));
                });
    }
}

