package fr.devops.calculator;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.devops.calculator.domain.OperationType;
import fr.devops.calculator.dto.request.CalculationRequest;
import fr.devops.calculator.repository.OperationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Tests MVC du controleur de calcul avec les vrais beans applicatifs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CalculatorControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OperationRepository operationRepository;

    /**
     * Nettoie les operations sauvegardees avant chaque scenario.
     */
    @BeforeEach
    void cleanDatabase() {
        operationRepository.deleteAll();
    }

    /**
     * Verifie que l'API retourne 201 et le resultat calcule.
     *
     * @throws Exception en cas d'erreur MVC pendant le test
     */
    @Test
    @DisplayName("POST /api/v1/calculator retourne l'operation calculee")
    void calculateShouldReturnCreatedResponse() throws Exception {
        CalculationRequest request = new CalculationRequest(
            10.0,
            5.0,
            OperationType.ADD
        );

        mockMvc
            .perform(
                post("/api/v1/calculator")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.leftTerm").value(10.0))
            .andExpect(jsonPath("$.rightTerm").value(5.0))
            .andExpect(jsonPath("$.type").value("ADD"))
            .andExpect(jsonPath("$.result").value(15.0));
    }

    /**
     * Verifie que les erreurs de calcul sont exposees en HTTP 400.
     *
     * @throws Exception en cas d'erreur MVC pendant le test
     */
    @Test
    @DisplayName("POST /api/v1/calculator retourne 400 sur erreur de calcul")
    void calculateShouldReturnBadRequestWhenCalculationFails()
        throws Exception {
        CalculationRequest request = new CalculationRequest(
            10.0,
            0.0,
            OperationType.DIVIDE
        );

        mockMvc
            .perform(
                post("/api/v1/calculator")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(
                jsonPath("$.message").value(
                    "La division par zero est interdite."
                )
            )
            .andExpect(jsonPath("$.path").value("/api/v1/calculator"));
    }

    /**
     * Verifie que les payloads incomplets sont rejetes par la validation.
     *
     * @throws Exception en cas d'erreur MVC pendant le test
     */
    @Test
    @DisplayName("POST /api/v1/calculator valide le payload")
    void calculateShouldReturnBadRequestWhenPayloadIsInvalid()
        throws Exception {
        String request = """
            {
              "leftTerm": 10.0,
              "rightTerm": 5.0
            }
            """;

        mockMvc
            .perform(
                post("/api/v1/calculator")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request)
            )
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value("La requete est invalide."))
            .andExpect(jsonPath("$.validationErrors.type").exists());
    }
}
