package com.parkkbus;

import com.parkkbus.infrastructure.messaging.MessagingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableRabbit
@EnableConfigurationProperties(MessagingProperties.class)
public class ParkkbusSuiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(ParkkbusSuiteApplication.class, args);
	}

}
