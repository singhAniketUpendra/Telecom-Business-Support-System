package com.aniket.TelecomBSSBackend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TelecomBssBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(TelecomBssBackendApplication.class, args);
	}

}
