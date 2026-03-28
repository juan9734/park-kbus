package com.parkkbus.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class IntegrationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(IntegrationEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final MessagingProperties properties;

    public IntegrationEventPublisher(
            RabbitTemplate rabbitTemplate,
            ApplicationEventPublisher applicationEventPublisher,
            MessagingProperties properties
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.applicationEventPublisher = applicationEventPublisher;
        this.properties = properties;
    }

    @Async
    public void publish(IntegrationEvent event) {
        applicationEventPublisher.publishEvent(event);

        if (properties.isEnabled()) {
            rabbitTemplate.convertAndSend(properties.getExchange(), properties.getRoutingKey(), event);
            log.info("Evento de integracion enviado al broker: {} para placa {}", event.eventType(), event.placa());
            return;
        }

        // Fallback local para ambientes de desarrollo sin broker.
        log.info("Broker deshabilitado, evento tratado de forma local: {} para placa {}", event.eventType(), event.placa());
    }
}
