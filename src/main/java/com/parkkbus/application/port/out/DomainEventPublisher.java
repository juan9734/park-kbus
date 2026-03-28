package com.parkkbus.application.port.out;

public interface DomainEventPublisher {
    void publish(Object event);
}
