package tn.fss.donsang.metier;

import java.util.List;

/**
 * Exception métier de base. Chaque sous-classe correspond à un type d'erreur
 * que les couches service traduisent : code HTTP côté REST, SOAP Fault côté SOAP.
 */
public class DonSangException extends RuntimeException {

    private final String code;
    private final List<String> details;

    public DonSangException(String code, String message, List<String> details) {
        super(message);
        this.code = code;
        this.details = details == null ? List.of() : List.copyOf(details);
    }

    public String getCode() {
        return code;
    }

    public List<String> getDetails() {
        return details;
    }

    /** La ressource demandée n'existe pas (REST : 404). */
    public static class RessourceIntrouvable extends DonSangException {
        public RessourceIntrouvable(String ressource, Object id) {
            super("INTROUVABLE", ressource + " introuvable : " + id, null);
        }
    }

    /** Les données envoyées ne respectent pas les règles de validation (REST : 400). */
    public static class DonneesInvalides extends DonSangException {
        public DonneesInvalides(List<String> erreurs) {
            super("DONNEES_INVALIDES", "Données invalides : " + String.join(" ; ", erreurs), erreurs);
        }

        public DonneesInvalides(String erreur) {
            this(List.of(erreur));
        }
    }

    /** L'opération violerait une contrainte (unicité, références, règle métier) (REST : 409). */
    public static class Conflit extends DonSangException {
        public Conflit(String message) {
            super("CONFLIT", message, null);
        }

        public Conflit(String message, List<String> details) {
            super("CONFLIT", message, details);
        }
    }
}
