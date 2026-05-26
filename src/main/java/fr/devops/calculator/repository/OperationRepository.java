package fr.devops.calculator.repository;

import fr.devops.calculator.domain.Operation;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data donnant acces aux operations sauvegardees.
 */
public interface OperationRepository extends JpaRepository<Operation, Long> {}
