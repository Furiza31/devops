package fr.devops.calculator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entree de l'application Spring Boot de calculatrice.
 */
@SpringBootApplication
public class CalculatorApplication {

	/**
	 * Cree la configuration principale de l'application.
	 */
	public CalculatorApplication() {}

	/**
	 * Demarre le contexte Spring Boot et expose l'API HTTP.
	 *
	 * @param args arguments passes a l'application au demarrage
	 */
	public static void main(String[] args) {
		SpringApplication.run(CalculatorApplication.class, args);
	}

}
