package com.alura.literalura;

import com.alura.literalura.ui.ConsoleUI;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.web.client.RestTemplate;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LiteraturaApplication {

	public static void main(String[] args) {
		ApplicationContext context = SpringApplication.run(LiteraturaApplication.class, args);

		// Obtener el ConsoleUI y ejecutar el menú
		ConsoleUI consoleUI = context.getBean(ConsoleUI.class);
		consoleUI.mostrarMenu();
	}

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}
