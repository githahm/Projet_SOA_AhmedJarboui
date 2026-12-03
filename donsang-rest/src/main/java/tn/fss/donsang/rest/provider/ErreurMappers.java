package tn.fss.donsang.rest.provider;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.donsang.metier.DonSangException;
import tn.fss.donsang.rest.dto.Dtos.ErreurDTO;

import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Traduction des exceptions en réponses HTTP JSON homogènes :
 *   RessourceIntrouvable -> 404, DonneesInvalides / JSON mal formé -> 400,
 *   Conflit / contrainte SQL -> 409, autre erreur -> 500.
 */
public final class ErreurMappers {

    private static final Logger LOG = Logger.getLogger(ErreurMappers.class.getName());

    private ErreurMappers() {
    }

    static Response reponse(Response.Status status, String message, List<String> details, UriInfo uri) {
        ErreurDTO corps = new ErreurDTO(status.getStatusCode(), status.getReasonPhrase(), message,
                details == null || details.isEmpty() ? null : details,
                uri == null ? null : "/" + uri.getPath(), LocalDateTime.now().withNano(0).toString());
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(corps).build();
    }

    @Provider
    public static class MetierMapper implements ExceptionMapper<DonSangException> {
        @Context
        UriInfo uri;

        @Override
        public Response toResponse(DonSangException e) {
            Response.Status status = e instanceof DonSangException.RessourceIntrouvable ? Response.Status.NOT_FOUND
                    : e instanceof DonSangException.DonneesInvalides ? Response.Status.BAD_REQUEST
                    : e instanceof DonSangException.Conflit ? Response.Status.CONFLICT
                    : Response.Status.BAD_REQUEST;
            return reponse(status, e.getMessage(), e.getDetails(), uri);
        }
    }

    @Provider
    public static class JsonMapper implements ExceptionMapper<JsonProcessingException> {
        @Context
        UriInfo uri;

        @Override
        public Response toResponse(JsonProcessingException e) {
            return reponse(Response.Status.BAD_REQUEST, "JSON invalide : " + e.getOriginalMessage(), null, uri);
        }
    }

    /** Erreurs déjà porteuses d'un code HTTP (route inconnue 404, verbe non autorisé 405, 415...). */
    @Provider
    public static class WebMapper implements ExceptionMapper<WebApplicationException> {
        @Context
        UriInfo uri;

        @Override
        public Response toResponse(WebApplicationException e) {
            Response.Status status = Response.Status.fromStatusCode(e.getResponse().getStatus());
            if (status == null) {
                status = Response.Status.INTERNAL_SERVER_ERROR;
            }
            return reponse(status, e.getMessage(), null, uri);
        }
    }

    @Provider
    public static class GeneriqueMapper implements ExceptionMapper<Throwable> {
        @Context
        UriInfo uri;

        @Override
        public Response toResponse(Throwable e) {
            // Contrainte de la base violée (clé étrangère, unicité, CHECK) : conflit
            for (Throwable c = e; c != null; c = c.getCause()) {
                if (c instanceof SQLIntegrityConstraintViolationException
                        || c instanceof org.hibernate.exception.ConstraintViolationException) {
                    return reponse(Response.Status.CONFLICT, "Contrainte de la base de données violée", List.of(
                            String.valueOf(c.getMessage())), uri);
                }
            }
            LOG.log(Level.SEVERE, "Erreur inattendue", e);
            return reponse(Response.Status.INTERNAL_SERVER_ERROR, "Erreur interne : " + e.getClass().getSimpleName(),
                    List.of(String.valueOf(e.getMessage())), uri);
        }
    }
}
