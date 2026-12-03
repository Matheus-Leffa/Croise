package br.com.croise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CroiseBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(CroiseBackendApplication.class, args);
	}

}
