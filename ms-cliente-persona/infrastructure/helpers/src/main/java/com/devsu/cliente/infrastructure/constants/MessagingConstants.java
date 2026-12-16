package com.devsu.cliente.infrastructure.constants;

public final class MessagingConstants {

    public static final String EXCHANGE_NAME = "cliente.exchange";
    public static final String QUEUE_NAME = "cliente.changed.queue";
    public static final String ROUTING_KEY = "cliente.changed";
    public static final String EXCHANGE_PROPERTY = "${app.messaging.exchange}";

    public static final String EVENT_UPSERT = "UPSERT";
    public static final String EVENT_DELETE = "DELETE";

    private MessagingConstants() {
    }
}

