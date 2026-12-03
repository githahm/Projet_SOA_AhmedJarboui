package tn.fss.donsang.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.donsang.metier.CentreMetier;
import tn.fss.donsang.model.CentreCollecte;
import tn.fss.donsang.rest.dto.Dtos.CentreDTO;
import tn.fss.donsang.rest.dto.Mapper;

import java.net.URI;
import java.util.List;

/**
 * Ressource /api/centres
 *   GET /centres?ville=Sfax | GET /centres/{id} | POST /centres | PUT /centres/{id} | DELETE /centres/{id}
 */
@Path("centres")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CentreResource {

    private final CentreMetier metier = new CentreMetier();

    @Context
    UriInfo uriInfo;

    @GET
    public List<CentreDTO> lister(@QueryParam("ville") String ville) {
        return metier.lister(ville).stream().map(Mapper::dto).toList();
    }

    @GET
    @Path("{id}")
    public CentreDTO trouver(@PathParam("id") Long id) {
        return Mapper.dto(metier.trouver(id));
    }

    @POST
    public Response creer(CentreDTO dto) {
        CentreCollecte cree = metier.creer(Mapper.entite(dto));
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build();
        return Response.created(location).entity(Mapper.dto(cree)).build();
    }

    @PUT
    @Path("{id}")
    public CentreDTO modifier(@PathParam("id") Long id, CentreDTO dto) {
        return Mapper.dto(metier.modifier(id, Mapper.entite(dto)));
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }
}
