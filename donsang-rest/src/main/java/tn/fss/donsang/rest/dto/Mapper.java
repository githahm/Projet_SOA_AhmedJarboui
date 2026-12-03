package tn.fss.donsang.rest.dto;

import tn.fss.donsang.metier.DonMetier;
import tn.fss.donsang.metier.DonSangException;
import tn.fss.donsang.metier.StockMetier;
import tn.fss.donsang.model.*;
import tn.fss.donsang.model.Enums.NiveauUrgence;
import tn.fss.donsang.model.Enums.Sexe;
import tn.fss.donsang.model.Enums.StatutDemande;
import tn.fss.donsang.model.Enums.TypeDon;
import tn.fss.donsang.rest.dto.Dtos.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Conversions entités <-> DTO, avec contrôle des valeurs énumérées reçues en JSON. */
public final class Mapper {

    private Mapper() {
    }

    // ------------------------------------------------------------------ entité -> DTO

    public static DonneurDTO dto(Donneur d) {
        return new DonneurDTO(d.getId(), d.getCin(), d.getNom(), d.getPrenom(), d.getDateNaissance(),
                d.getSexe().name(), d.getGroupeSanguin().getLibelle(), d.getPoids(), d.getTelephone(), d.getVille(),
                d.getAge());
    }

    public static CentreDTO dto(CentreCollecte c) {
        return new CentreDTO(c.getId(), c.getNom(), c.getVille(), c.getAdresse(), c.getTelephone());
    }

    public static DonDTO dto(Don d) {
        return new DonDTO(d.getId(), d.getDonneur().getId(), d.getDonneur().getNomComplet(),
                d.getDonneur().getGroupeSanguin().getLibelle(), d.getCentre().getId(), d.getCentre().getNom(),
                d.getDateDon(), d.getTypeDon().name(), d.getVolumeMl());
    }

    public static DemandeDTO dto(DemandeUrgente d) {
        return new DemandeDTO(d.getId(), d.getHopital(), d.getVille(), d.getGroupeSanguin().getLibelle(),
                d.getNbPoches(), d.getNiveau().name(), d.getDateDemande(), d.getStatut().name());
    }

    public static StockDTO dto(StockMetier.LigneStock l) {
        return new StockDTO(l.groupe().getLibelle(), l.pochesSangTotal(), l.pochesPlasma(), l.pochesPlaquettes(),
                l.besoinsOuverts(), l.niveau());
    }

    // ------------------------------------------------------------------ DTO -> entité

    public static Donneur entite(DonneurDTO dto) {
        exigerCorps(dto);
        List<String> erreurs = new ArrayList<>();
        Donneur d = new Donneur();
        d.setCin(dto.cin());
        d.setNom(dto.nom());
        d.setPrenom(dto.prenom());
        d.setDateNaissance(dto.dateNaissance());
        d.setSexe(enumOptionnel(dto.sexe(), Sexe.class, "sexe", erreurs));
        d.setGroupeSanguin(groupeOptionnel(dto.groupeSanguin(), "groupeSanguin", erreurs));
        d.setPoids(dto.poids() == null ? 0 : dto.poids());
        d.setTelephone(dto.telephone());
        d.setVille(dto.ville());
        lever(erreurs);
        return d;
    }

    public static CentreCollecte entite(CentreDTO dto) {
        exigerCorps(dto);
        CentreCollecte c = new CentreCollecte();
        c.setNom(dto.nom());
        c.setVille(dto.ville());
        c.setAdresse(dto.adresse());
        c.setTelephone(dto.telephone());
        return c;
    }

    public static DonMetier.Saisie saisie(DonDTO dto) {
        exigerCorps(dto);
        List<String> erreurs = new ArrayList<>();
        TypeDon type = enumOptionnel(dto.typeDon(), TypeDon.class, "typeDon", erreurs);
        lever(erreurs);
        return new DonMetier.Saisie(dto.donneurId(), dto.centreId(), dto.dateDon(), type, dto.volumeMl());
    }

    public static DemandeUrgente entite(DemandeDTO dto) {
        exigerCorps(dto);
        List<String> erreurs = new ArrayList<>();
        DemandeUrgente d = new DemandeUrgente();
        d.setHopital(dto.hopital());
        d.setVille(dto.ville());
        d.setGroupeSanguin(groupeOptionnel(dto.groupeSanguin(), "groupeSanguin", erreurs));
        d.setNbPoches(dto.nbPoches() == null ? 0 : dto.nbPoches());
        d.setNiveau(enumOptionnel(dto.niveau(), NiveauUrgence.class, "niveau", erreurs));
        d.setDateDemande(dto.dateDemande());
        d.setStatut(dto.statut() == null ? null : enumOptionnel(dto.statut(), StatutDemande.class, "statut", erreurs));
        lever(erreurs);
        return d;
    }

    // ------------------------------------------------------------------ paramètres de requête

    /**
     * Lit un groupe sanguin passé en paramètre d'URL. Dans une URL, "+" est décodé en espace :
     * "A+" doit être encodé "A%2B", mais on accepte aussi "A " pour être tolérant.
     */
    public static GroupeSanguin groupeParam(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        List<String> erreurs = new ArrayList<>();
        GroupeSanguin g = groupeOptionnel(valeur.replace(' ', '+'), "groupe", erreurs);
        lever(erreurs);
        return g;
    }

    public static <E extends Enum<E>> E enumParam(String valeur, Class<E> type, String champ) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        List<String> erreurs = new ArrayList<>();
        E e = enumOptionnel(valeur, type, champ, erreurs);
        lever(erreurs);
        return e;
    }

    // ------------------------------------------------------------------ utilitaires

    private static GroupeSanguin groupeOptionnel(String valeur, String champ, List<String> erreurs) {
        if (valeur == null || valeur.isBlank()) {
            return null; // l'absence est signalée par la couche métier
        }
        try {
            return GroupeSanguin.fromLibelle(valeur);
        } catch (IllegalArgumentException e) {
            erreurs.add(champ + " : " + e.getMessage());
            return null;
        }
    }

    private static <E extends Enum<E>> E enumOptionnel(String valeur, Class<E> type, String champ, List<String> erreurs) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, valeur.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            erreurs.add(champ + " invalide : '" + valeur + "' (valeurs possibles : "
                    + Arrays.toString(type.getEnumConstants()) + ")");
            return null;
        }
    }

    private static void exigerCorps(Object dto) {
        if (dto == null) {
            throw new DonSangException.DonneesInvalides("Corps JSON de la requête manquant");
        }
    }

    private static void lever(List<String> erreurs) {
        if (!erreurs.isEmpty()) {
            throw new DonSangException.DonneesInvalides(erreurs);
        }
    }
}
