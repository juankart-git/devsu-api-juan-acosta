package com.devsu.cuenta.infrastructure.config;

import com.devsu.cuenta.infrastructure.config.RabbitConfig;
import io.r2dbc.spi.ConnectionFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class InfrastructureConfigTest {
    @Test
    void configuresRabbitDatabaseAndOpenApi() {
        var rabbit = new RabbitConfig();
        var exchange = rabbit.clienteExchange();
        var queue = rabbit.clienteChangedQueue();
        assertEquals("cliente.exchange", exchange.getName());
        assertEquals("cliente.changed.queue", queue.getName());
        assertEquals("cliente.changed", rabbit.clienteChangedBinding(exchange, queue).getRoutingKey());
        assertNotNull(rabbit.messageConverter());
        assertNotNull(new DatabaseConfig().cuentaDatabaseInitializer(mock(ConnectionFactory.class)));
        assertNotNull(new OpenApiConfig().cuentaOpenApi().getInfo().getTitle());
    }
}
