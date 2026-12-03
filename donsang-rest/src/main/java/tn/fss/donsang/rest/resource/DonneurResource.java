package tn.fss.donsang.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.donsang.metier.DonMetier;
import tn.fss.donsang.metier.DonneurMetier;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.rest.dto.Dtos.DonDTO;
import tn.fss.donsang.rest.dto.Dtos.DonneurDTO;
import tn.fss.donsang.rest.dto.Mapper;

import java.net.URI;
import java.util.List;

/**
 * Ressource /api/donneurs
 *   GET    /donneurs?groupe=O-&ville=Sfax&cin=...   liste filtrée           200
 *   GET    /donneurs/{id}                            un donneur              200 | 404
 *   GET    /donneurs/{id}/dons                       historique de ses dons  200 | 404
 *   POST   /donneurs                                 création                201 | 400 | 409
 *   PUT    /donneurs/{id}                            modification            200 | 400 | 404 | 409
 *   DELETE /donneurs/{id}                            suppression             204 | 404 | 409
 */
@Path("donneurs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DonneurResource {

    private final DonneurMetier metier = new DonneurMetier();
    private final DonMetier donMetier = new DonMetier();

    @Context
    UriInfo uriInfo;

    @GET
    public List<DonneurDTO> lister(@QueryParam("groupe") String groupe,
                                   @QueryParam("ville") String ville,
                                   @QueryParam("cin") String cin) {
        if (cin != null && !cin.isBlank()) {
            return List.of(Mapper.dto(metier.trouverParCin(cin.trim())));
        }
        return metier.lister(Mapper.groupeParam(groupe), ville).stream().map(Mapper::dto).toList();
    }

    @GET
    @Path("{id}")
    public DonneurDTO trouver(@PathParam("id") Long id) {
        return Mapper.dto(metier.trouver(id));
    }

    @GET
    @Path("{id}/dons")
    public List<DonDTO> dons(@PathParam("id") Long id) {
        return donMetier.listerParDonneur(id).stream().map(Mapper::dto).toList();
    }

    @POST
    public Response creer(DonneurDTO dto) {
        Donneur cree = metier.creer(Mapper.entite(dto));
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(cree.getId())).build();
        return Response.created(location).entity(Mapper.dto(cree)).build();
    }

    @PUT
    @Path("{id}")
    public DonneurDTO modifier(@PathParam("id") Long id, DonneurDTO dto) {
        return Mapper.dto(metier.modifier(id, Mapper.entite(dto)));
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }
}
