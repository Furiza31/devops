package fr.devops.calculator.exception;

/**
 * Exception metier levee lorsqu'une operation de calcul est invalide.
 */
public class CalculationException extends RuntimeException {

    /**
     * Cree une exception de calcul avec un message explicite.
     *
     * @param message description de l'erreur de calcul
     */
    public CalculationException(String message) {
        super(message);
    }
}
