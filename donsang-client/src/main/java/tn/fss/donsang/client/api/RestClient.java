package tn.fss.donsang.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import tn.fss.donsang.client.model.Modeles.*;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Client de l'API REST : chaque méthode correspond à un couple (verbe HTTP, URI de ressource).
 * Les échanges se font en JSON ; les codes d'erreur HTTP sont convertis en ApiException.
 */
public class RestClient {

    private final String baseUrl;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public RestClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    // ------------------------------------------------------------------ donneurs

    public List<Donneur> donneurs(String groupe, String ville) {
        return get("/donneurs" + query(params("groupe", groupe, "ville", ville)), new TypeReference<>() { });
    }

    public Donneur creerDonneur(Donneur d) {
        return envoyer("POST", "/donneurs", d, Donneur.class);
    }

    public Donneur modifierDonneur(long id, Donneur d) {
        return envoyer("PUT", "/donneurs/" + id, d, Donneur.class);
    }

    public void supprimerDonneur(long id) {
        envoyer("DELETE", "/donneurs/" + id, null, Void.class);
    }

    // ------------------------------------------------------------------ centres

    public List<Centre> centres() {
        return get("/centres", new TypeReference<>() { });
    }

    public Centre creerCentre(Centre c) {
        return envoyer("POST", "/centres", c, Centre.class);
    }

    public Centre modifierCentre(long id, Centre c) {
        return envoyer("PUT", "/centres/" + id, c, Centre.class);
    }

    public void supprimerCentre(long id) {
        envoyer("DELETE", "/centres/" + id, null, Void.class);
    }

    // ------------------------------------------------------------------ dons

    public List<Don> dons(Long donneurId, Long centreId, String type) {
        return get("/dons" + query(params("donneurId", donneurId == null ? null : donneurId.toString(),
                "centreId", centreId == null ? null : centreId.toString(), "type", type)), new TypeReference<>() { });
    }

    public Don creerDon(Don d) {
        return envoyer("POST", "/dons", d, Don.class);
    }

    public Don modifierDon(long id, Don d) {
        return envoyer("PUT", "/dons/" + id, d, Don.class);
    }

    public void supprimerDon(long id) {
        envoyer("DELETE", "/dons/" + id, null, Void.class);
    }

    // ------------------------------------------------------------------ demandes

    public List<Demande> demandes(String statut, String groupe) {
        return get("/demandes" + query(params("statut", statut, "groupe", groupe)), new TypeReference<>() { });
    }

    public Demande creerDemande(Demande d) {
        return envoyer("POST", "/demandes", d, Demande.class);
    }

    public Demande modifierDemande(long id, Demande d) {
        return envoyer("PUT", "/demandes/" + id, d, Demande.class);
    }

    public Demande changerStatut(long id, String statut) {
        return envoyer("PATCH", "/demandes/" + id + "/statut", Map.of("statut", statut), Demande.class);
    }

    public void supprimerDemande(long id) {
        envoyer("DELETE", "/demandes/" + id, null, Void.class);
    }

    // ------------------------------------------------------------------ stocks

    public List<Stock> stocks() {
        return get("/stocks", new TypeReference<>() { });
    }

    // ------------------------------------------------------------------ HTTP

    private <T> T get(String chemin, TypeReference<T> type) {
        HttpResponse<String> r = executer(HttpRequest.newBuilder(URI.create(baseUrl + chemin))
                .header("Accept", "application/json").GET().build());
        try {
            return json.readValue(r.body(), type);
        } catch (IOException e) {
            throw new ApiException("REST", "JSON", "Réponse inattendue du serveur.", null);
        }
    }

    private <T> T envoyer(String verbe, String chemin, Object corps, Class<T> type) {
        try {
            HttpRequest.BodyPublisher body = corps == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corps), StandardCharsets.UTF_8);
            HttpResponse<String> r = executer(HttpRequest.newBuilder(URI.create(baseUrl + chemin))
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .method(verbe, body).build());
            if (type == Void.class || r.body() == null || r.body().isBlank()) {
                return null;
            }
            return json.readValue(r.body(), type);
        } catch (IOException e) {
            throw new ApiException("REST", "JSON", "Réponse inattendue du serveur.", null);
        }
    }

    /** Envoie la requête ; tout code >= 400 devient une ApiException avec le message renvoyé par l'API. */
    private HttpResponse<String> executer(HttpRequest req) {
        HttpResponse<String> r;
        try {
            r = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (ConnectException e) {
            throw new ApiException("REST", "injoignable", "Le serveur DonSang ne répond pas.\nVérifiez votre connexion ou réessayez dans un instant.", null);
        } catch (IOException e) {
            throw new ApiException("REST", "réseau", "Problème de connexion au serveur DonSang. Réessayez dans un instant.", null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("REST", "interrompu", "Requête interrompue", null);
        }
        if (r.statusCode() >= 400) {
            String message = "Le serveur a refusé la demande.";
            List<String> details = null;
            try {
                Erreur err = json.readValue(r.body(), Erreur.class);
                message = err.message() != null ? err.message() : message;
                details = err.details();
            } catch (IOException ignore) {
                // corps non JSON : on garde le code HTTP
            }
            throw new ApiException("REST", r.statusCode() + " " + raison(r.statusCode()), message, details);
        }
        return r;
    }

    private static String raison(int code) {
        return switch (code) {
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 409 -> "Conflict";
            case 415 -> "Unsupported Media Type";
            case 500 -> "Internal Server Error";
            default -> "";
        };
    }

    /** Paires clé/valeur ; une valeur vide ou null est simplement omise (Map.of refuserait null). */
    private static Map<String, String> params(String... clesValeurs) {
        Map<String, String> p = new LinkedHashMap<>();
        for (int i = 0; i < clesValeurs.length; i += 2) {
            String v = n(clesValeurs[i + 1]);
            if (v != null) {
                p.put(clesValeurs[i], v);
            }
        }
        return p;
    }

    private static String query(Map<String, String> params) {
        String q = params.entrySet().stream()
                .filter(e -> e.getValue() != null)
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        return q.isEmpty() ? "" : "?" + q;
    }

    private static String n(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
