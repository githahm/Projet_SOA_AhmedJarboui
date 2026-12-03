package tn.fss.donsang.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.donsang.metier.DemandeMetier;
import tn.fss.donsang.metier.DonSangException;
import tn.fss.donsang.model.DemandeUrgente;
import tn.fss.donsang.model.Enums.StatutDemande;
import tn.fss.donsang.rest.dto.Dtos.DemandeDTO;
import tn.fss.donsang.rest.dto.Dtos.StatutDTO;
import tn.fss.donsang.rest.dto.Mapper;

import java.net.URI;
import java.util.List;

/**
 * Ressource /api/demandes (demandes urgentes des hôpitaux)
 *   GET    /demandes?statut=OUVERTE&groupe=O-   200
 *   GET    /demandes/{id}                        200 | 404
 *   POST   /demandes                             201 | 400
 *   PUT    /demandes/{id}                        200 | 400 | 404
 *   PATCH  /demandes/{id}/statut  {"statut":"SATISFAITE"}   200 | 400 | 404 | 409
 *   DELETE /demandes/{id}                        204 | 404
 */
@Path("demandes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DemandeResource {

    private final DemandeMetier metier = new DemandeMetier();

    @Context
    UriInfo uriInfo;

    @GET
    public List<DemandeDTO> lister(@QueryParam("statut") String statut, @QueryParam("groupe") String groupe) {
        return metier.lister(Mapper.enumParam(statut, StatutDemande.class, "statut"), Mapper.groupeParam(groupe))
                .stream().map(Mapper::dto).toList();
    }

    @GET
    @Path("{id}")
    public DemandeDTO trouver(@PathParam("id") Long id) {
        return Mapper.dto(metier.trouver(id));
    }

    @POST
    public Response creer(DemandeDTO dto) {
        DemandeUrgente creee = metier.creer(Mapper.entite(dto));
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creee.getId())).build();
        return Response.created(location).entity(Mapper.dto(creee)).build();
    }

    @PUT
    @Path("{id}")
    public DemandeDTO modifier(@PathParam("id") Long id, DemandeDTO dto) {
        return Mapper.dto(metier.modifier(id, Mapper.entite(dto)));
    }

    /** Modification partielle : seul le statut change (PATCH plutôt que PUT). */
    @PATCH
    @Path("{id}/statut")
    public DemandeDTO changerStatut(@PathParam("id") Long id, StatutDTO dto) {
        if (dto == null) {
            throw new DonSangException.DonneesInvalides("Corps JSON attendu : {\"statut\": \"SATISFAITE\"}");
        }
        return Mapper.dto(metier.changerStatut(id, Mapper.enumParam(dto.statut(), StatutDemande.class, "statut")));
    }

    @DELETE
    @Path("{id}")
    public Response supprimer(@PathParam("id") Long id) {
        metier.supprimer(id);
        return Response.noContent().build();
    }
}
