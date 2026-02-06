package com.example.vidalHealthTest;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.vidalHealthTest.Service.QualifierService;

@SpringBootApplication
public class VidalHealthTestApplication {

	public static void main(String[] args) {
		SpringApplication.run(VidalHealthTestApplication.class, args);
	}
	
	@Bean
    CommandLineRunner run(QualifierService qualifierService) {
        return args -> qualifierService.executeFlow();
    }

}
