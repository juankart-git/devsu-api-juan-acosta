package com.devsu.cuenta.infrastructure.adapter.out.persistence;

import com.devsu.cuenta.domain.model.Cuenta;
import com.devsu.cuenta.domain.model.Movimiento;
import com.devsu.cuenta.domain.model.TipoCuenta;
import com.devsu.cuenta.domain.model.TipoMovimiento;
import com.devsu.cuenta.infrastructure.resilience.DatabaseGuard;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PersistenceAdaptersTest {
    private DatabaseGuard guard() {
        return new DatabaseGuard(CircuitBreaker.ofDefaults("database-test"));
    }

    @Test
    void savesAndQueriesAccounts() {
        var repo = mock(SpringDataCuentaRepository.class);
        var adapter = new CuentaPersistenceAdapter(repo, guard());
        var cuenta = new Cuenta("123", TipoCuenta.AHORROS, BigDecimal.TEN, BigDecimal.ONE, true, "cli");
        var entity = new CuentaEntity();
        entity.setId(5L); entity.setNumeroCuenta("123"); entity.setTipoCuenta("AHORROS");
        entity.setSaldoInicial(BigDecimal.TEN); entity.setSaldoDisponible(BigDecimal.ONE);
        entity.setEstado(true); entity.setClienteId("cli");
        when(repo.findByNumeroCuenta("123")).thenReturn(Mono.empty(), Mono.just(entity), Mono.just(entity));
        when(repo.save(any(CuentaEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(repo.findAll()).thenReturn(Flux.just(entity));
        when(repo.findByClienteId("cli")).thenReturn(Flux.just(entity));
        StepVerifier.create(adapter.save(cuenta)).assertNext(c -> assertEquals("cli", c.clienteId())).verifyComplete();
        StepVerifier.create(adapter.save(cuenta)).assertNext(c -> assertEquals(BigDecimal.ONE, c.saldoDisponible())).verifyComplete();
        StepVerifier.create(adapter.findByNumeroCuenta("123")).assertNext(c -> assertEquals("123", c.numeroCuenta())).verifyComplete();
        StepVerifier.create(adapter.findAll()).expectNextCount(1).verifyComplete();
        StepVerifier.create(adapter.findByClienteId("cli")).expectNextCount(1).verifyComplete();
        verify(repo, times(2)).save(any(CuentaEntity.class));
        assertEquals(5L, entity.getId());
    }

    @Test
    void savesAndQueriesMovements() {
        var repo = mock(SpringDataMovimientoRepository.class);
        var adapter = new MovimientoPersistenceAdapter(repo, guard());
        var fecha = LocalDateTime.of(2026, 1, 1, 12, 0);
        var movimiento = new Movimiento(3L, fecha, TipoMovimiento.DEPOSITO, BigDecimal.ONE, BigDecimal.TEN, "123");
        var entity = new MovimientoEntity();
        entity.setId(3L); entity.setFecha(fecha); entity.setTipoMovimiento("DEPOSITO");
        entity.setValor(BigDecimal.ONE); entity.setSaldo(BigDecimal.TEN); entity.setNumeroCuenta("123");
        when(repo.save(any(MovimientoEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(repo.findById(3L)).thenReturn(Mono.just(entity));
        when(repo.findAll()).thenReturn(Flux.just(entity));
        when(repo.findByNumeroCuentaAndFechaBetween("123", fecha, fecha)).thenReturn(Flux.just(entity));
        StepVerifier.create(adapter.save(movimiento)).assertNext(m -> assertEquals(3L, m.id())).verifyComplete();
        StepVerifier.create(adapter.findById(3L)).assertNext(m -> assertEquals(TipoMovimiento.DEPOSITO, m.tipoMovimiento())).verifyComplete();
        StepVerifier.create(adapter.findAll()).expectNextCount(1).verifyComplete();
        StepVerifier.create(adapter.findByNumeroCuentaAndFechaBetween("123", fecha, fecha)).expectNextCount(1).verifyComplete();
    }

    @Test
    void maintainsClientMirror() {
        var repo = mock(SpringDataClienteMirrorRepository.class);
        var adapter = new ClienteMirrorPersistenceAdapter(repo, guard());
        var entity = new ClienteMirrorEntity();
        entity.setId(2L); entity.setClienteId("cli"); entity.setNombre("Ana"); entity.setEstado(true);
        when(repo.findByClienteId("cli")).thenReturn(Mono.just(entity));
        when(repo.findByClienteId("missing")).thenReturn(Mono.empty());
        when(repo.save(any(ClienteMirrorEntity.class))).thenAnswer(i -> Mono.just(i.getArgument(0)));
        when(repo.deleteByClienteId("cli")).thenReturn(Mono.empty());
        StepVerifier.create(adapter.existsActiveByClienteId("cli")).expectNext(true).verifyComplete();
        StepVerifier.create(adapter.existsActiveByClienteId("missing")).expectNext(false).verifyComplete();
        StepVerifier.create(adapter.findNombreByClienteId("cli")).expectNext("Ana").verifyComplete();
        StepVerifier.create(adapter.upsert("cli", "Otro", false)).verifyComplete();
        assertEquals("Otro", entity.getNombre()); assertFalse(entity.getEstado()); assertEquals(2L, entity.getId());
        StepVerifier.create(adapter.upsert("missing", "Nuevo", true)).verifyComplete();
        StepVerifier.create(adapter.delete("cli")).verifyComplete();
        verify(repo).deleteByClienteId("cli");
    }
}
