package com.ahmetsahin.MediFood.AI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@ComponentScan(basePackages = {"com.ahmetsahin"})
@EntityScan(basePackages = {"com.ahmetsahin"})
@EnableJpaRepositories(basePackages = {"com.ahmetsahin"})
@SpringBootApplication
public class MediFoodAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(MediFoodAiApplication.class, args);
	}

}
