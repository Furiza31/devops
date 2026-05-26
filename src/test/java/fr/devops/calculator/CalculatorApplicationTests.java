package fr.devops.calculator;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Tests de demarrage du contexte Spring Boot.
 */
@SpringBootTest
@ActiveProfiles("test")
class CalculatorApplicationTests {

	/**
	 * Verifie que le contexte applicatif demarre avec la configuration de test.
	 */
	@Test
	void contextLoads() {
	}

}
