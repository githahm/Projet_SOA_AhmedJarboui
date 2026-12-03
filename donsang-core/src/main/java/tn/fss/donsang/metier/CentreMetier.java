package tn.fss.donsang.metier;

import tn.fss.donsang.dao.CentreDao;
import tn.fss.donsang.dao.DonDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.CentreCollecte;

import java.util.List;

/** Gestion des centres de collecte. */
public class CentreMetier {

    private final CentreDao centreDao = new CentreDao();
    private final DonDao donDao = new DonDao();

    public List<CentreCollecte> lister(String ville) {
        String v = Validation.nettoyer(ville);
        return JpaUtil.executer(em -> v == null ? centreDao.lister(em) : centreDao.rechercherParVille(em, v));
    }

    public CentreCollecte trouver(Long id) {
        return JpaUtil.executer(em -> centreDao.trouver(em, id)
                .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Centre", id)));
    }

    public CentreCollecte creer(CentreCollecte c) {
        valider(c);
        return JpaUtil.executer(em -> {
            if (centreDao.trouverParNom(em, c.getNom()).isPresent()) {
                throw new DonSangException.Conflit("Un centre nommé '" + c.getNom() + "' existe déjà");
            }
            c.setId(null);
            return centreDao.ajouter(em, c);
        });
    }

    public CentreCollecte modifier(Long id, CentreCollecte c) {
        valider(c);
        return JpaUtil.executer(em -> {
            CentreCollecte existant = centreDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Centre", id));
            centreDao.trouverParNom(em, c.getNom())
                    .filter(autre -> !autre.getId().equals(id))
                    .ifPresent(autre -> {
                        throw new DonSangException.Conflit("Un autre centre porte déjà le nom '" + c.getNom() + "'");
                    });
            existant.setNom(c.getNom());
            existant.setVille(c.getVille());
            existant.setAdresse(c.getAdresse());
            existant.setTelephone(c.getTelephone());
            return existant;
        });
    }

    public void supprimer(Long id) {
        JpaUtil.executer(em -> {
            CentreCollecte c = centreDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Centre", id));
            long nbDons = donDao.compterParCentre(em, id);
            if (nbDons > 0) {
                throw new DonSangException.Conflit("Suppression impossible : " + nbDons
                        + " don(s) sont rattachés au centre " + id);
            }
            centreDao.supprimer(em, c);
            return null;
        });
    }

    private void valider(CentreCollecte c) {
        if (c == null) {
            throw new DonSangException.DonneesInvalides("Corps de la requête vide");
        }
        c.setNom(Validation.nettoyer(c.getNom()));
        c.setVille(Validation.nettoyer(c.getVille()));
        c.setAdresse(Validation.nettoyer(c.getAdresse()));
        c.setTelephone(Validation.nettoyer(c.getTelephone()));
        Validation v = new Validation()
                .texte(c.getNom(), "nom", 100)
                .texte(c.getVille(), "ville", 50)
                .telephoneOptionnel(c.getTelephone());
        if (c.getAdresse() != null) {
            v.exiger(c.getAdresse().length() <= 200, "adresse ne doit pas dépasser 200 caractères");
        }
        v.verifier();
    }
}
