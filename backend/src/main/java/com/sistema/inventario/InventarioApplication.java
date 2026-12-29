package com.sistema.inventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
public class InventarioApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventarioApplication.class, args);
	}

	@RestController
	static class HealthController {
		@GetMapping("/api/health")
		HealthResponse health() {
			return new HealthResponse("UP");
		}
	}

	record HealthResponse(String status) {
	}

}
