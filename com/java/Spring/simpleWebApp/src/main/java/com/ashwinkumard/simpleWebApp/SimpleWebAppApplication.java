package com.ashwinkumard.simpleWebApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SimpleWebAppApplication {

	public static void main(String[] args) {
		System.out.println("main function starts");
		SpringApplication.run(SimpleWebAppApplication.class, args);
		System.out.println("main function ends");
	}

}
