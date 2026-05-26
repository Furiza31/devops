package fr.devops.calculator.web;

import java.time.Instant;
import java.util.Map;

/**
 * Corps d'erreur standard retourne par l'API.
 *
 * @param timestamp date de generation de l'erreur
 * @param status code HTTP numerique
 * @param error libelle HTTP de l'erreur
 * @param message message fonctionnel retourne au client
 * @param path chemin HTTP appele
 * @param validationErrors erreurs de validation indexees par champ
 */
public record ErrorResponse(
    Instant timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> validationErrors
) {}
