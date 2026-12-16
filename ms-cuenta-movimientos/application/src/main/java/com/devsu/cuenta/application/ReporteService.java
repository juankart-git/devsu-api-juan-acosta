package com.devsu.cuenta.application;

import com.devsu.cuenta.domain.constants.DomainMessages;
import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.model.ReporteItem;
import com.devsu.cuenta.domain.usecases.ReporteUseCase;
import com.devsu.cuenta.domain.port.out.ClienteMirrorRepositoryPort;
import com.devsu.cuenta.domain.port.out.CuentaRepositoryPort;
import com.devsu.cuenta.domain.port.out.MovimientoRepositoryPort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ReporteService implements ReporteUseCase {

    private final CuentaRepositoryPort cuentaRepository;
    private final MovimientoRepositoryPort movimientoRepository;
    private final ClienteMirrorRepositoryPort clienteMirrorRepository;

    public ReporteService(CuentaRepositoryPort cuentaRepository,
                          MovimientoRepositoryPort movimientoRepository,
                          ClienteMirrorRepositoryPort clienteMirrorRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoRepository = movimientoRepository;
        this.clienteMirrorRepository = clienteMirrorRepository;
    }

    @Override
    public Flux<ReporteItem> reportePorClienteYFecha(LocalDate desde, LocalDate hasta, String clienteId) {
        LocalDateTime from = desde.atStartOfDay();
        LocalDateTime to = hasta.plusDays(1).atStartOfDay().minusNanos(1);

        Mono<String> nombreCliente = clienteMirrorRepository.findNombreByClienteId(clienteId).defaultIfEmpty(DomainMessages.UNKNOWN_CLIENT_NAME);

        return nombreCliente.flatMapMany(nombre -> cuentaRepository.findByClienteId(clienteId)
                .flatMap(cuenta -> buildRows(cuenta, from, to, nombre)));
    }

    private Flux<ReporteItem> buildRows(Cuenta cuenta, LocalDateTime from, LocalDateTime to, String nombreCliente) {
        return movimientoRepository.findByNumeroCuentaAndFechaBetween(cuenta.numeroCuenta(), from, to)
                .map(movimiento -> new ReporteItem(
                        movimiento.fecha().toLocalDate(),
                        nombreCliente,
                        cuenta.numeroCuenta(),
                        cuenta.tipoCuenta(),
                        cuenta.saldoInicial(),
                        cuenta.estado(),
                        movimiento.valor(),
                        movimiento.saldo()
                ));
    }
}

