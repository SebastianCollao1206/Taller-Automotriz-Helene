package com.pe.automotriz_helene_back;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AutomotrizHeleneBackApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutomotrizHeleneBackApplication.class, args);
	}

}
