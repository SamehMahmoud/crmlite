package com.sameh.crm.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CrmBackendApplication {

	public static void main(String[] args) {
				System.out.println("--------------------------------------------------");
		System.out.println(System.getenv("POSTGRES_URL"));
		System.out.println(System.getenv("POSTGRES_URL"));
		System.out.println("--------------------------------------------------");
		SpringApplication.run(CrmBackendApplication.class, args);
	}

}
