package tn.fss.donsang.metier;

import tn.fss.donsang.dao.DemandeDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.DemandeUrgente;
import tn.fss.donsang.model.Enums.StatutDemande;
import tn.fss.donsang.model.GroupeSanguin;

import java.time.LocalDate;
import java.util.List;

/** Gestion des demandes urgentes émises par les hôpitaux. */
public class DemandeMetier {

    private final DemandeDao demandeDao = new DemandeDao();

    public List<DemandeUrgente> lister(StatutDemande statut, GroupeSanguin groupe) {
        return JpaUtil.executer(em -> demandeDao.rechercher(em, statut, groupe));
    }

    public DemandeUrgente trouver(Long id) {
        return JpaUtil.executer(em -> demandeDao.trouver(em, id)
                .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Demande", id)));
    }

    public DemandeUrgente creer(DemandeUrgente d) {
        valider(d);
        if (d.getStatut() == null) {
            d.setStatut(StatutDemande.OUVERTE);
        }
        d.setId(null);
        return JpaUtil.executer(em -> demandeDao.ajouter(em, d));
    }

    public DemandeUrgente modifier(Long id, DemandeUrgente d) {
        valider(d);
        return JpaUtil.executer(em -> {
            DemandeUrgente existante = demandeDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Demande", id));
            existante.setHopital(d.getHopital());
            existante.setVille(d.getVille());
            existante.setGroupeSanguin(d.getGroupeSanguin());
            existante.setNbPoches(d.getNbPoches());
            existante.setNiveau(d.getNiveau());
            existante.setDateDemande(d.getDateDemande());
            if (d.getStatut() != null) {
                existante.setStatut(d.getStatut());
            }
            return existante;
        });
    }

    /** Change uniquement le statut ; une demande clôturée ne peut pas être rouverte. */
    public DemandeUrgente changerStatut(Long id, StatutDemande statut) {
        if (statut == null) {
            throw new DonSangException.DonneesInvalides("statut est obligatoire (OUVERTE, SATISFAITE, ANNULEE)");
        }
        return JpaUtil.executer(em -> {
            DemandeUrgente d = demandeDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Demande", id));
            if (d.getStatut() != StatutDemande.OUVERTE && statut == StatutDemande.OUVERTE) {
                throw new DonSangException.Conflit("La demande " + id + " est déjà " + d.getStatut()
                        + " et ne peut pas être rouverte");
            }
            d.setStatut(statut);
            return d;
        });
    }

    public void supprimer(Long id) {
        JpaUtil.executer(em -> {
            DemandeUrgente d = demandeDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Demande", id));
            demandeDao.supprimer(em, d);
            return null;
        });
    }

    private void valider(DemandeUrgente d) {
        if (d == null) {
            throw new DonSangException.DonneesInvalides("Corps de la requête vide");
        }
        d.setHopital(Validation.nettoyer(d.getHopital()));
        d.setVille(Validation.nettoyer(d.getVille()));
        if (d.getDateDemande() == null) {
            d.setDateDemande(LocalDate.now());
        }
        new Validation()
                .texte(d.getHopital(), "hopital", 100)
                .texte(d.getVille(), "ville", 50)
                .exiger(d.getGroupeSanguin() != null, "groupeSanguin est obligatoire")
                .exiger(d.getNbPoches() >= 1 && d.getNbPoches() <= 50, "nbPoches doit être compris entre 1 et 50")
                .exiger(d.getNiveau() != null, "niveau est obligatoire (CRITIQUE, HAUTE, NORMALE)")
                .exiger(!d.getDateDemande().isAfter(LocalDate.now()), "dateDemande ne peut pas être dans le futur")
                .verifier();
    }
}
