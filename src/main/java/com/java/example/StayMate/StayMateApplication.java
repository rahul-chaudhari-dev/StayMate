package com.java.example.StayMate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StayMateApplication {

	public static void main(String[] args) {

		SpringApplication.run(StayMateApplication.class, args);

		System.out.println("Application Started");
	}

}
