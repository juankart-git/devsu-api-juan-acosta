package com.devsu.cliente.infrastructure.config;

import com.devsu.cliente.infrastructure.config.RabbitConfig;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class InfrastructureConfigTest {
    @Test
    void configuresRabbitDatabaseOpenApiAndPasswordEncoder() {
        var rabbit = new RabbitConfig();
        var exchange = rabbit.clienteExchange();
        var queue = rabbit.clienteChangedQueue();
        assertEquals("cliente.exchange", exchange.getName());
        assertEquals("cliente.changed.queue", queue.getName());
        assertEquals("cliente.changed", rabbit.clienteChangedBinding(exchange, queue).getRoutingKey());
        assertNotNull(rabbit.messageConverter());
        assertNotNull(new DatabaseConfig().clienteDatabaseInitializer(mock(ConnectionFactory.class)));
        assertNotNull(new OpenApiConfig().clienteOpenApi().getInfo().getTitle());
        var encoder = new SecurityConfig().passwordEncoder();
        assertTrue(encoder.matches("secret", encoder.encode("secret")));
    }
}
