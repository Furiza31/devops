package fr.devops.calculator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.devops.calculator.domain.Operation;
import fr.devops.calculator.domain.OperationType;
import fr.devops.calculator.dto.request.CalculationRequest;
import fr.devops.calculator.dto.response.CalculationResponse;
import fr.devops.calculator.exception.CalculationException;
import fr.devops.calculator.repository.OperationRepository;
import fr.devops.calculator.service.CalculatorService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Tests du service de calcul avec repository H2.
 */
@SpringBootTest
@ActiveProfiles("test")
class CalculatorServiceImplTests {

    @Autowired
    private CalculatorService service;

    @Autowired
    private OperationRepository repository;

    /**
     * Nettoie les operations sauvegardees avant chaque scenario.
     */
    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    /**
     * Verifie que le service calcule, enrichit, persiste et mappe l'operation.
     */
    @Test
    @DisplayName("compute calcule et sauvegarde l'operation")
    void computeShouldSaveOperationAndReturnResponse() {
        CalculationRequest request = new CalculationRequest(
            10.0,
            5.0,
            OperationType.ADD
        );

        CalculationResponse response = service.compute(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.leftTerm()).isEqualTo(10.0);
        assertThat(response.rightTerm()).isEqualTo(5.0);
        assertThat(response.type()).isEqualTo(OperationType.ADD);
        assertThat(response.result()).isEqualTo(15.0);

        List<Operation> operations = repository.findAll();
        assertThat(operations).hasSize(1);
        assertThat(operations.getFirst().getResult()).isEqualTo(15.0);
        assertThat(operations.getFirst().getCreatedAt()).isNotNull();
    }

    /**
     * Verifie qu'une erreur de calcul interrompt la sauvegarde.
     */
    @Test
    @DisplayName("compute ne sauvegarde pas une division par zero")
    void computeShouldNotSaveWhenCalculationFails() {
        CalculationRequest request = new CalculationRequest(
            10.0,
            0.0,
            OperationType.DIVIDE
        );

        assertThatThrownBy(() -> service.compute(request))
            .isInstanceOf(CalculationException.class)
            .hasMessageContaining("division par zero");

        assertThat(repository.findAll()).isEmpty();
    }
}
