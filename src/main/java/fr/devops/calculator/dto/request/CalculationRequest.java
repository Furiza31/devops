package fr.devops.calculator.dto.request;

import fr.devops.calculator.domain.OperationType;
import jakarta.validation.constraints.NotNull;

/**
 * Requete HTTP demandant l'execution d'un calcul.
 *
 * @param leftTerm operande de gauche, obligatoire
 * @param rightTerm operande de droite, obligatoire
 * @param type type d'operation a executer, obligatoire
 */
public record CalculationRequest(
    @NotNull Double leftTerm,
    @NotNull Double rightTerm,
    @NotNull OperationType type
) {}
