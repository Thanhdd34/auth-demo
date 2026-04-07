package com.thanhdd34.auth_demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AuthDemoApplication {

	public static void main(String[] args) {

		SpringApplication.run(AuthDemoApplication.class, args);
	}

}
