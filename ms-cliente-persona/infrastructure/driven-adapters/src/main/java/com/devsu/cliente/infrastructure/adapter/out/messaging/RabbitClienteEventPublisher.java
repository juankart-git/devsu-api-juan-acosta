package com.devsu.cliente.infrastructure.adapter.out.messaging;

import lombok.extern.slf4j.Slf4j;
import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.port.out.ClienteEventPublisherPort;
import com.devsu.cliente.infrastructure.constants.MessagingConstants;
import com.devsu.cliente.infrastructure.resilience.ResilienceConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayDeque;
import java.util.Deque;

@Component
@Slf4j
public class RabbitClienteEventPublisher implements ClienteEventPublisherPort {

    private static final int MAX_PENDING_EVENTS = 1000;

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final CircuitBreaker circuitBreaker;

    // Fallback: eventos que no se pudieron publicar (broker caido / circuito abierto).
    // Se reenvian en orden cuando RabbitMQ vuelve. Es un buffer en memoria (se pierde si el servicio se reinicia).
    private final Deque<ClienteChangedEvent> pending = new ArrayDeque<>();
    private final Object lock = new Object();

    public RabbitClienteEventPublisher(RabbitTemplate rabbitTemplate,
                                       @Value(MessagingConstants.EXCHANGE_PROPERTY) String exchange,
                                       @Qualifier(ResilienceConfig.MESSAGING_CIRCUIT_BREAKER) CircuitBreaker circuitBreaker) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.circuitBreaker = circuitBreaker;
    }

    @Override
    public Mono<Void> publishCreatedOrUpdated(Cliente cliente) {
        return publish(new ClienteChangedEvent(MessagingConstants.EVENT_UPSERT, cliente.clienteId(), cliente.persona().nombre(), cliente.estado()));
    }

    @Override
    public Mono<Void> publishDeleted(String clienteId) {
        return publish(new ClienteChangedEvent(MessagingConstants.EVENT_DELETE, clienteId, null, null));
    }

    private Mono<Void> publish(ClienteChangedEvent event) {
        return Mono.fromRunnable(() -> sendOrBuffer(event))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    private void sendOrBuffer(ClienteChangedEvent event) {
        synchronized (lock) {
            if (!pending.isEmpty()) {
                buffer(event);
                return;
            }
            try {
                circuitBreaker.executeRunnable(() -> send(event));
            } catch (Exception ex) {
                log.warn("RabbitMQ no disponible, evento {} de '{}' guardado para reenvio: {}",
                        event.eventType(), event.clienteId(), ex.getMessage());
                buffer(event);
            }
        }
    }

    @Scheduled(fixedDelayString = "${app.messaging.replay-interval-ms:10000}")
    public void replayPending() {
        synchronized (lock) {
            while (!pending.isEmpty()) {
                ClienteChangedEvent event = pending.peekFirst();
                try {
                    circuitBreaker.executeRunnable(() -> send(event));
                    pending.pollFirst();
                    log.info("Evento {} de '{}' reenviado a RabbitMQ", event.eventType(), event.clienteId());
                } catch (Exception ex) {
                    log.debug("Reenvio pendiente, RabbitMQ aun no disponible ({} eventos en espera)", pending.size());
                    return;
                }
            }
        }
    }

    private void buffer(ClienteChangedEvent event) {
        if (pending.size() >= MAX_PENDING_EVENTS) {
            ClienteChangedEvent dropped = pending.pollFirst();
            log.error("Buffer de eventos lleno; se descarta el evento mas antiguo: {}", dropped);
        }
        pending.addLast(event);
    }

    private void send(ClienteChangedEvent event) {
        rabbitTemplate.convertAndSend(exchange, MessagingConstants.ROUTING_KEY, event);
    }
}

