package com.devsu.cliente.infrastructure.config;

import com.devsu.cliente.infrastructure.constants.MessagingConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class RabbitConfig {

    @Bean
    public DirectExchange clienteExchange() {
        return new DirectExchange(MessagingConstants.EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue clienteChangedQueue() {
        return QueueBuilder.durable(MessagingConstants.QUEUE_NAME).build();
    }

    @Bean
    public Binding clienteChangedBinding(DirectExchange clienteExchange, Queue clienteChangedQueue) {
        return BindingBuilder.bind(clienteChangedQueue).to(clienteExchange).with(MessagingConstants.ROUTING_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
}