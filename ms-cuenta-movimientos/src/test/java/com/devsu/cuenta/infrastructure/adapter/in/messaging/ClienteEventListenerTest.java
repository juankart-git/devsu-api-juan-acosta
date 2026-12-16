package com.devsu.cuenta.infrastructure.adapter.in.messaging;

import com.devsu.cuenta.domain.port.out.ClienteMirrorRepositoryPort;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ClienteEventListenerTest {
    @Test
    void processesUpsertAndDelete() {
        var repo = mock(ClienteMirrorRepositoryPort.class);
        when(repo.upsert("cli", "Ana", true)).thenReturn(Mono.empty());
        when(repo.delete("cli")).thenReturn(Mono.empty());
        var listener = new ClienteEventListener(repo);
        listener.onClienteChanged(new ClienteChangedEvent("UPSERT", "cli", "Ana", true));
        listener.onClienteChanged(new ClienteChangedEvent("DELETE", "cli", null, null));
        verify(repo).upsert("cli", "Ana", true);
        verify(repo).delete("cli");
    }

    @Test
    void propagatesPersistenceFailureToListenerContainer() {
        var repo = mock(ClienteMirrorRepositoryPort.class);
        when(repo.delete("cli")).thenReturn(Mono.error(new IllegalStateException("db down")));
        var listener = new ClienteEventListener(repo);
        assertThrows(IllegalStateException.class, () -> listener.onClienteChanged(new ClienteChangedEvent("DELETE", "cli", null, null)));
    }
}
