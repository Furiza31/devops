package fr.devops.calculator.mapper;

import fr.devops.calculator.domain.Operation;
import fr.devops.calculator.dto.request.CalculationRequest;
import fr.devops.calculator.dto.response.CalculationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper MapStruct entre les DTO de calcul et l'entite Operation.
 */
@Mapper(componentModel = "spring")
public interface OperationMapper {
    /**
     * Convertit une requete de calcul en entite Operation non encore calculee.
     *
     * @param request requete de calcul recue depuis l'API
     * @return entite Operation initialisee avec les operandes et le type
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "result", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Operation toEntity(CalculationRequest request);

    /**
     * Convertit une entite Operation sauvegardee en reponse HTTP.
     *
     * @param entity entite Operation sauvegardee
     * @return reponse exposee par l'API
     */
    CalculationResponse toResponse(Operation entity);
}
