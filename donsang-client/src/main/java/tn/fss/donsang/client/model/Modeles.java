package tn.fss.donsang.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;
import java.util.List;

/**
 * Modèle côté client : il reflète le contrat JSON de l'API REST, pas les classes du serveur.
 * (Le client et le serveur ne partagent aucun code : seul le format d'échange les relie.)
 */
public final class Modeles {

    private Modeles() {
    }

    public static final List<String> GROUPES = List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    public static final List<String> TYPES_DON = List.of("SANG_TOTAL", "PLASMA", "PLAQUETTES");
    public static final List<String> NIVEAUX = List.of("CRITIQUE", "HAUTE", "NORMALE");

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Donneur(Long id, String cin, String nom, String prenom, LocalDate dateNaissance, String sexe,
                          String groupeSanguin, Double poids, String telephone, String ville, Integer age) {
        @Override
        public String toString() {
            return prenom + " " + nom + " (" + groupeSanguin + ", CIN " + cin + ")";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Centre(Long id, String nom, String ville, String adresse, String telephone) {
        @Override
        public String toString() {
            return nom + " - " + ville;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Don(Long id, Long donneurId, String donneurNom, String groupeSanguin, Long centreId,
                      String centreNom, LocalDate dateDon, String typeDon, Integer volumeMl) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Demande(Long id, String hopital, String ville, String groupeSanguin, Integer nbPoches,
                          String niveau, LocalDate dateDemande, String statut) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Stock(String groupe, int pochesSangTotal, int pochesPlasma, int pochesPlaquettes,
                        int besoinsOuverts, String niveau) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Erreur(int status, String erreur, String message, List<String> details) {
    }
}
