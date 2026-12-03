package tn.fss.donsang.rest;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Point d'entrée JAX-RS : toutes les ressources sont servies sous /api.
 * Jersey découvre automatiquement les classes @Path et @Provider du package.
 */
@ApplicationPath("/api")
public class RestApplication extends ResourceConfig {

    public RestApplication() {
        packages("tn.fss.donsang.rest");
        // JSON via Jackson, avec nos propres ExceptionMapper pour renvoyer des erreurs JSON homogènes
        register(JacksonFeature.withoutExceptionMappers());
    }
}
