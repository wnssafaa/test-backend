package com.example.Richbondbakend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@EnableScheduling
@CrossOrigin(origins = "*")
public class RichbondbakendApplication {

	public static void main(String[] args) {
		SpringApplication.run(RichbondbakendApplication.class, args);
	}

}

