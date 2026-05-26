package fr.devops.calculator.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Entite persistante representant une operation de calcul.
 */
@Entity
@Table(name = "operation")
public class Operation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "left_term", nullable = false)
    private Double leftTerm;

    @Column(name = "right_term", nullable = false)
    private Double rightTerm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private OperationType type;

    @Column(nullable = false)
    private Double result;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * Cree une operation vide pour JPA et MapStruct.
     */
    public Operation() {}

    /**
     * Cree une operation complete.
     *
     * @param id identifiant technique de l'operation
     * @param leftTerm operande de gauche
     * @param rightTerm operande de droite
     * @param type type d'operation execute
     * @param result resultat du calcul
     * @param createdAt date de creation de l'operation
     */
    public Operation(
        Long id,
        Double leftTerm,
        Double rightTerm,
        OperationType type,
        Double result,
        LocalDateTime createdAt
    ) {
        this.id = id;
        this.leftTerm = leftTerm;
        this.rightTerm = rightTerm;
        this.type = type;
        this.result = result;
        this.createdAt = createdAt;
    }

    /**
     * Retourne l'identifiant technique de l'operation.
     *
     * @return identifiant de l'operation
     */
    public Long getId() {
        return id;
    }

    /**
     * Modifie l'identifiant technique de l'operation.
     *
     * @param id nouvel identifiant
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne l'operande de gauche.
     *
     * @return operande de gauche
     */
    public Double getLeftTerm() {
        return leftTerm;
    }

    /**
     * Modifie l'operande de gauche.
     *
     * @param leftTerm nouvelle operande de gauche
     */
    public void setLeftTerm(Double leftTerm) {
        this.leftTerm = leftTerm;
    }

    /**
     * Retourne l'operande de droite.
     *
     * @return operande de droite
     */
    public Double getRightTerm() {
        return rightTerm;
    }

    /**
     * Modifie l'operande de droite.
     *
     * @param rightTerm nouvelle operande de droite
     */
    public void setRightTerm(Double rightTerm) {
        this.rightTerm = rightTerm;
    }

    /**
     * Retourne le type de calcul execute.
     *
     * @return type d'operation
     */
    public OperationType getType() {
        return type;
    }

    /**
     * Modifie le type de calcul execute.
     *
     * @param type nouveau type d'operation
     */
    public void setType(OperationType type) {
        this.type = type;
    }

    /**
     * Retourne le resultat du calcul.
     *
     * @return resultat du calcul
     */
    public Double getResult() {
        return result;
    }

    /**
     * Modifie le resultat du calcul.
     *
     * @param result nouveau resultat
     */
    public void setResult(Double result) {
        this.result = result;
    }

    /**
     * Retourne la date de creation de l'operation.
     *
     * @return date de creation
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Modifie la date de creation de l'operation.
     *
     * @param createdAt nouvelle date de creation
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
