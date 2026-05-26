package fr.devops.calculator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.devops.calculator.domain.OperationType;
import fr.devops.calculator.exception.CalculationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests unitaires des operations mathematiques supportees.
 */
class OperationTypeTests {

    /**
     * Verifie les resultats attendus pour les operations nominales.
     *
     * @param type type d'operation teste
     * @param a operande de gauche
     * @param b operande de droite
     * @param expected resultat attendu
     */
    @ParameterizedTest(name = "{0} : {1} et {2} donnent {3}")
    @CsvSource(
        {
            "ADD,      10.0, 5.0,  15.0",
            "SUBTRACT, 10.0, 4.0,  6.0",
            "MULTIPLY, 3.0,  3.0,  9.0",
            "DIVIDE,   20.0, 4.0,  5.0",
        }
    )
    @DisplayName("Calcule correctement les operations standards")
    void shouldCalculateCorrectly(
        OperationType type,
        double a,
        double b,
        double expected
    ) {
        assertThat(type.apply(a, b)).isEqualTo(expected);
    }

    /**
     * Verifie qu'une division par zero leve une exception metier.
     */
    @ParameterizedTest
    @CsvSource({ "0.0", "-0.0" })
    @DisplayName("Refuse la division par zero")
    void divideByZeroShouldThrowException(double divisor) {
        assertThatThrownBy(() -> OperationType.DIVIDE.apply(10.0, divisor))
            .isInstanceOf(CalculationException.class)
            .hasMessageContaining("division par zero");
    }
}
