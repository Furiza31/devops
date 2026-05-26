package fr.devops.calculator.service.impl;

import fr.devops.calculator.domain.Operation;
import fr.devops.calculator.dto.request.CalculationRequest;
import fr.devops.calculator.dto.response.CalculationResponse;
import fr.devops.calculator.mapper.OperationMapper;
import fr.devops.calculator.repository.OperationRepository;
import fr.devops.calculator.service.CalculatorService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation du service de calcul avec persistance des operations.
 */
@Service
public class CalculatorServiceImpl implements CalculatorService {

    private final OperationRepository repository;
    private final OperationMapper mapper;

    /**
     * Cree le service avec le repository et le mapper necessaires.
     *
     * @param repository repository des operations
     * @param mapper mapper entre DTO et entite
     */
    public CalculatorServiceImpl(
        OperationRepository repository,
        OperationMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Calcule le resultat, sauvegarde l'operation et retourne la reponse API.
     *
     * @param request requete contenant les operandes et le type d'operation
     * @return reponse contenant l'operation sauvegardee
     */
    @Override
    @Transactional
    public CalculationResponse compute(CalculationRequest request) {
        double result = request
            .type()
            .apply(request.leftTerm(), request.rightTerm());

        Operation operation = mapper.toEntity(request);
        operation.setResult(result);
        operation.setCreatedAt(LocalDateTime.now());

        return mapper.toResponse(repository.save(operation));
    }
}
