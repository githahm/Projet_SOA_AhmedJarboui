package tn.fss.donsang.client.api;

import java.util.List;

/**
 * Erreur renvoyée par un service distant, quelle que soit la technologie :
 *  - REST : code HTTP (400, 404, 409, 500...) + corps JSON d'erreur ;
 *  - SOAP : SOAP Fault avec son code métier (INTROUVABLE, DONNEES_INVALIDES, ...) ;
 *  - service injoignable : code 0.
 */
public class ApiException extends RuntimeException {

    private final String source;
    private final String code;
    private final List<String> details;

    public ApiException(String source, String code, String message, List<String> details) {
        super(message);
        this.source = source;
        this.code = code;
        this.details = details == null ? List.of() : details;
    }

    public String getSource() {
        return source;
    }

    public String getCode() {
        return code;
    }

    public List<String> getDetails() {
        return details;
    }

    /** Intitulé compréhensible par l'utilisateur, quelle que soit la technologie (HTTP ou SOAP Fault). */
    public String titre() {
        String c = code == null ? "" : code;
        if (c.contains("injoignable") || c.contains("réseau")) {
            return "Serveur indisponible";
        }
        if (c.contains("404") || c.contains("INTROUVABLE")) {
            return "Élément introuvable";
        }
        if (c.contains("400") || c.contains("DONNEES_INVALIDES")) {
            return "Informations incorrectes";
        }
        if (c.contains("409") || c.contains("CONFLIT")) {
            return "Opération impossible";
        }
        return "Une erreur est survenue";
    }

    /** Code technique d'origine (ex. « REST 409 Conflict », « SOAP Fault INTROUVABLE »), pour le débogage. */
    public String codeTechnique() {
        return source + " " + code;
    }
}
