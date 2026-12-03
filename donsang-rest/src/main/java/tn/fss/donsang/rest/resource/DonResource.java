package tn.fss.donsang.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.donsang.metier.DonMetier;
import tn.fss.donsang.model.Don;
import tn.fss.donsang.model.Enums.TypeDon;
import tn.fss.donsang.rest.dto.Dtos.DonDTO;
import tn.fss.donsang.rest.dto.Mapper;

import java.net.URI;
import java.util.List;

/**
 * Ressource /api/dons
 *   GET    /dons?donneurId=1&centreId=2&type=PLASMA   200
 *   GET    /dons/{id}                                  200 | 404
 *   POST   /dons                                       201 | 400 | 409 (donneur non éligible)
 *   PUT    /dons/{id}                                  200 | 400 | 404 | 409
 *   DELETE /dons/{id}                                  204 | 404
 */
@Path("dons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DonResource {

    private final DonMetier metier = new DonMetier();

    @Context
    UriInfo uriInfo;

    @GET
    public List<DonDTO> lister(@QueryParam("donneurId") Long donneurId,
                               @QueryParam("centreId") Long centreId,
                               @QueryParam("type") String type) {
        return metier.lister(donneurId, centreId, Mapper.enumParam(type, TypeDon.class, "type"))
                .stream().map(Mapper::dto).toList();
    }

    @GET
    @Path("{id}")
    public DonDTO trouver(@PathParam("id") Long id) {
        return Mapper.dto(metier.trouver(id));
    }

    @POST
    public Response creer(DonDTO dto) {
        Don cree = metier.creer(Mapper.saisie(dto));
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build();
        return Response.created(location).entity(Mapper.dto(cree)).build();
    }

    @PUT
    @Path("{id}")
    public DonDTO modifier(@PathParam("id") Long id, DonDTO dto) {
        return Mapper.dto(metier.modifier(id, Mapper.saisie(dto)));
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }
}
