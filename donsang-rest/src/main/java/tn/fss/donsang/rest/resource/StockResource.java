package tn.fss.donsang.rest.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.fss.donsang.metier.StockMetier;
import tn.fss.donsang.rest.dto.Dtos.StockDTO;
import tn.fss.donsang.rest.dto.Mapper;

import java.util.List;
import java.util.Map;

/** Ressource en lecture seule : stock calculé à partir des dons encore conservables. */
@Path("")
@Produces(MediaType.APPLICATION_JSON)
public class StockResource {

    private final StockMetier metier = new StockMetier();

    @GET
    @Path("stocks")
    public List<StockDTO> stocks() {
        return metier.calculer().stream().map(Mapper::dto).toList();
    }

    /** GET /api : liste des ressources disponibles (point d'entrée de l'API). */
    @GET
    public Map<String, String> racine() {
        return Map.of(
                "donneurs", "/api/donneurs",
                "centres", "/api/centres",
                "dons", "/api/dons",
                "demandes", "/api/demandes",
                "stocks", "/api/stocks");
    }
}
