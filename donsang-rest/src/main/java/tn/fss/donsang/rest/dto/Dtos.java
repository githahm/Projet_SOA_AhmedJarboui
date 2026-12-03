package tn.fss.donsang.rest.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Représentations JSON des ressources REST (Data Transfer Objects).
 * Elles sont distinctes des entités JPA : le contrat JSON ne dépend pas du schéma de la base.
 * Les énumérations sont transportées en texte pour pouvoir renvoyer des messages d'erreur clairs.
 */
public final class Dtos {

    private Dtos() {
    }

    public record DonneurDTO(Long id, String cin, String nom, String prenom, LocalDate dateNaissance,
                             String sexe, String groupeSanguin, Double poids, String telephone, String ville,
                             Integer age) {
    }

    public record CentreDTO(Long id, String nom, String ville, String adresse, String telephone) {
    }

    public record DonDTO(Long id, Long donneurId, String donneurNom, String groupeSanguin,
                         Long centreId, String centreNom, LocalDate dateDon, String typeDon, Integer volumeMl) {
    }

    public record DemandeDTO(Long id, String hopital, String ville, String groupeSanguin, Integer nbPoches,
                             String niveau, LocalDate dateDemande, String statut) {
    }

    public record StatutDTO(String statut) {
    }

    public record StockDTO(String groupe, int pochesSangTotal, int pochesPlasma, int pochesPlaquettes,
                           int besoinsOuverts, String niveau) {
    }

    /** Corps de toutes les réponses d'erreur (4xx / 5xx). */
    public record ErreurDTO(int status, String erreur, String message, List<String> details,
                            String chemin, String horodatage) {
    }
}
