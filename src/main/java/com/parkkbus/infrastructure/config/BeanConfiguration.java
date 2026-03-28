package com.parkkbus.infrastructure.config;

import com.parkkbus.application.service.ParkingService;
import com.parkkbus.domain.repository.TicketRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public ParkingService parkingService(TicketRepository ticketRepository) {
        return new ParkingService(ticketRepository);
    }
}