package com.devsu.cuenta.infrastructure.adapter.in.messaging;

import lombok.extern.slf4j.Slf4j;
import com.devsu.cuenta.infrastructure.constants.MessagingConstants;
import com.devsu.cuenta.domain.port.out.ClienteMirrorRepositoryPort;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@Slf4j
public class ClienteEventListener {

    private static final Duration PROCESSING_TIMEOUT = Duration.ofSeconds(10);

    private final ClienteMirrorRepositoryPort clienteMirrorRepository;

    public ClienteEventListener(ClienteMirrorRepositoryPort clienteMirrorRepository) {
        this.clienteMirrorRepository = clienteMirrorRepository;
    }

    // El hilo del listener no es de event loop: bloquear aqui es seguro y permite que un fallo
    // (BD caida / circuito abierto) se propague al contenedor AMQP, que reintenta y reencola el
    // mensaje en lugar de descartarlo en silencio.
    @RabbitListener(queues = MessagingConstants.QUEUE_NAME)
    public void onClienteChanged(ClienteChangedEvent event) {
        log.info("Evento de cliente recibido: tipo={}, clienteId={}", event.eventType(), event.clienteId());
        if (MessagingConstants.EVENT_DELETE.equalsIgnoreCase(event.eventType())) {
            clienteMirrorRepository.delete(event.clienteId()).block(PROCESSING_TIMEOUT);
            return;
        }
        clienteMirrorRepository.upsert(event.clienteId(), event.nombre(), event.estado()).block(PROCESSING_TIMEOUT);
    }
}

