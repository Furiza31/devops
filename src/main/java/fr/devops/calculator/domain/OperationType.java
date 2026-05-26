package fr.devops.calculator.domain;

import fr.devops.calculator.exception.CalculationException;
import java.util.function.DoubleBinaryOperator;

/**
 * Liste les operations mathematiques supportees par la calculatrice.
 */
public enum OperationType {
    /**
     * Additionne les deux operandes.
     */
    ADD(Double::sum),

    /**
     * Soustrait l'operande de droite a l'operande de gauche.
     */
    SUBTRACT((a, b) -> a - b),

    /**
     * Multiplie les deux operandes.
     */
    MULTIPLY((a, b) -> a * b),

    /**
     * Divise l'operande de gauche par l'operande de droite.
     */
    DIVIDE((a, b) -> {
        if (b == 0) throw new CalculationException(
            "La division par zero est interdite."
        );
        return a / b;
    });

    private final DoubleBinaryOperator operator;

    /**
     * Cree un type d'operation avec sa fonction de calcul.
     *
     * @param operator fonction appliquee aux deux operandes
     */
    OperationType(DoubleBinaryOperator operator) {
        this.operator = operator;
    }

    /**
     * Applique l'operation aux deux operandes fournis.
     *
     * @param a operande de gauche
     * @param b operande de droite
     * @return resultat du calcul
     */
    public double apply(double a, double b) {
        return this.operator.applyAsDouble(a, b);
    }
}
