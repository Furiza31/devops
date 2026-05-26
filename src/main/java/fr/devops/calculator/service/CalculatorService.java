package fr.devops.calculator.service;

import fr.devops.calculator.dto.request.CalculationRequest;
import fr.devops.calculator.dto.response.CalculationResponse;

/**
 * Contrat applicatif des calculs exposes par l'API.
 */
public interface CalculatorService {
    /**
     * Calcule, persiste et retourne une operation.
     *
     * @param request requete contenant les operandes et le type d'operation
     * @return reponse contenant l'operation sauvegardee et son resultat
     */
    CalculationResponse compute(CalculationRequest request);
}
