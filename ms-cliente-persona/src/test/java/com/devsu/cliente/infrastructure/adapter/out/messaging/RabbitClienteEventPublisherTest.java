package com.devsu.cliente.infrastructure.adapter.out.messaging;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import com.devsu.cliente.domain.model.Cliente;
import com.devsu.cliente.domain.model.Persona;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RabbitClienteEventPublisherTest {

    private static final String EXCHANGE = "cliente.exchange";
    private static final String ROUTING_KEY = "cliente.changed";

    private RabbitTemplate rabbitTemplate;
    private RabbitClienteEventPublisher publisher;

    @BeforeEach
    void setUp() {
        rabbitTemplate = Mockito.mock(RabbitTemplate.class);
        publisher = new RabbitClienteEventPublisher(rabbitTemplate, EXCHANGE, CircuitBreaker.ofDefaults("test"));
    }

    @Test
    void shouldCompleteWithoutErrorAndBufferEventWhenBrokerIsDown() {
        doThrow(new RuntimeException("broker down"))
                .when(rabbitTemplate).convertAndSend(eq(EXCHANGE), eq(ROUTING_KEY), any(ClienteChangedEvent.class));

        StepVerifier.create(publisher.publishDeleted("CLI-001")).verifyComplete();

        verify(rabbitTemplate, times(1)).convertAndSend(eq(EXCHANGE), eq(ROUTING_KEY), any(ClienteChangedEvent.class));
    }

    @Test
    void shouldReplayBufferedEventsWhenBrokerRecovers() {
        doThrow(new RuntimeException("broker down"))
                .when(rabbitTemplate).convertAndSend(eq(EXCHANGE), eq(ROUTING_KEY), any(ClienteChangedEvent.class));
        StepVerifier.create(publisher.publishDeleted("CLI-001")).verifyComplete();

        Mockito.reset(rabbitTemplate);
        publisher.replayPending();

        verify(rabbitTemplate, times(1)).convertAndSend(eq(EXCHANGE), eq(ROUTING_KEY), any(ClienteChangedEvent.class));

        // ya no quedan eventos pendientes: un segundo replay no reenvia nada
        publisher.replayPending();
        verify(rabbitTemplate, times(1)).convertAndSend(eq(EXCHANGE), eq(ROUTING_KEY), any(ClienteChangedEvent.class));
    }

    @Test
    void shouldPublishCreatedClient() {
        var client = new Cliente("id", new Persona("Ana", "F", 30, "123", "calle", "456"), "hash", true);
        StepVerifier.create(publisher.publishCreatedOrUpdated(client)).verifyComplete();
        verify(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, new ClienteChangedEvent("UPSERT", "id", "Ana", true));
    }

    @Test
    void shouldReplayQueuedEventsInOrder() {
        doThrow(new RuntimeException("down"))
                .when(rabbitTemplate).convertAndSend(eq(EXCHANGE), eq(ROUTING_KEY), any(ClienteChangedEvent.class));
        StepVerifier.create(publisher.publishDeleted("one")).verifyComplete();
        StepVerifier.create(publisher.publishDeleted("two")).verifyComplete();
        Mockito.reset(rabbitTemplate);
        publisher.replayPending();
        var order = Mockito.inOrder(rabbitTemplate);
        order.verify(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, new ClienteChangedEvent("DELETE", "one", null, null));
        order.verify(rabbitTemplate).convertAndSend(EXCHANGE, ROUTING_KEY, new ClienteChangedEvent("DELETE", "two", null, null));
    }
}

