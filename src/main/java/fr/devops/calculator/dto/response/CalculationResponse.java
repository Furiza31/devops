package fr.devops.calculator.dto.response;

import fr.devops.calculator.domain.OperationType;

/**
 * Reponse HTTP renvoyee apres l'execution d'un calcul.
 *
 * @param id identifiant de l'operation sauvegardee
 * @param leftTerm operande de gauche utilisee
 * @param rightTerm operande de droite utilisee
 * @param type type d'operation execute
 * @param result resultat du calcul
 */
public record CalculationResponse(
    Long id,
    Double leftTerm,
    Double rightTerm,
    OperationType type,
    Double result
) {}
