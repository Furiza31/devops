package fr.devops.calculator.controller;

import fr.devops.calculator.dto.request.CalculationRequest;
import fr.devops.calculator.dto.response.CalculationResponse;
import fr.devops.calculator.service.CalculatorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controleur REST exposant les operations de calcul.
 */
@RestController
@RequestMapping("/api/v1/calculator")
public class CalculatorController {

    private final CalculatorService calculatorService;

    /**
     * Cree un controleur de calcul avec le service applicatif associe.
     *
     * @param calculatorService service charge d'executer les calculs
     */
    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    /**
     * Execute un calcul et retourne l'operation sauvegardee.
     *
     * @param request requete contenant les deux operandes et le type d'operation
     * @return reponse HTTP 201 contenant le resultat du calcul
     */
    @PostMapping
    public ResponseEntity<CalculationResponse> calculate(
        @Valid @RequestBody CalculationRequest request
    ) {
        return new ResponseEntity<>(
            calculatorService.compute(request),
            HttpStatus.CREATED
        );
    }
}
