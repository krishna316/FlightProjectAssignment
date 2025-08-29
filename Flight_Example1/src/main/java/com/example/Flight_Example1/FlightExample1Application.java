package com.example.Flight_Example1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class })
public class FlightExample1Application {

	public static void main(String[] args) {
		SpringApplication.run(FlightExample1Application.class, args);
	}

}
