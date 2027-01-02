package com.bartoszf4.plpredictor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PlPredictorApplication {

	public static void main(String[] args) {
		SpringApplication.run(PlPredictorApplication.class, args);
	}

}
