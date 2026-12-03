package tn.fss.donsang.metier;

import tn.fss.donsang.dao.DonDao;
import tn.fss.donsang.dao.DonneurDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.model.GroupeSanguin;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/** Gestion des donneurs : CRUD + règles de cohérence. */
public class DonneurMetier {

    private final DonneurDao donneurDao = new DonneurDao();
    private final DonDao donDao = new DonDao();

    public List<Donneur> lister(GroupeSanguin groupe, String ville) {
        return JpaUtil.executer(em -> donneurDao.rechercher(em, groupe, Validation.nettoyer(ville)));
    }

    public Donneur trouver(Long id) {
        return JpaUtil.executer(em -> donneurDao.trouver(em, id)
                .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Donneur", id)));
    }

    public Donneur trouverParCin(String cin) {
        return JpaUtil.executer(em -> donneurDao.trouverParCin(em, cin)
                .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Donneur (CIN)", cin)));
    }

    public Donneur creer(Donneur d) {
        valider(d);
        return JpaUtil.executer(em -> {
            if (donneurDao.trouverParCin(em, d.getCin()).isPresent()) {
                throw new DonSangException.Conflit("Un donneur avec le CIN " + d.getCin() + " existe déjà");
            }
            d.setId(null);
            return donneurDao.ajouter(em, d);
        });
    }

    public Donneur modifier(Long id, Donneur d) {
        valider(d);
        return JpaUtil.executer(em -> {
            Donneur existant = donneurDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Donneur", id));
            donneurDao.trouverParCin(em, d.getCin())
                    .filter(autre -> !autre.getId().equals(id))
                    .ifPresent(autre -> {
                        throw new DonSangException.Conflit("Le CIN " + d.getCin() + " appartient déjà au donneur " + autre.getId());
                    });
            existant.setCin(d.getCin());
            existant.setNom(d.getNom());
            existant.setPrenom(d.getPrenom());
            existant.setDateNaissance(d.getDateNaissance());
            existant.setSexe(d.getSexe());
            existant.setGroupeSanguin(d.getGroupeSanguin());
            existant.setPoids(d.getPoids());
            existant.setTelephone(d.getTelephone());
            existant.setVille(d.getVille());
            return existant;
        });
    }

    public void supprimer(Long id) {
        JpaUtil.executer(em -> {
            Donneur d = donneurDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Donneur", id));
            long nbDons = donDao.compterParDonneur(em, id);
            if (nbDons > 0) {
                throw new DonSangException.Conflit("Suppression impossible : le donneur " + id
                        + " a " + nbDons + " don(s) enregistré(s). Supprimez d'abord ses dons.");
            }
            donneurDao.supprimer(em, d);
            return null;
        });
    }

    private void valider(Donneur d) {
        Validation v = new Validation();
        if (d == null) {
            throw new DonSangException.DonneesInvalides("Corps de la requête vide");
        }
        d.setCin(Validation.nettoyer(d.getCin()));
        d.setNom(Validation.nettoyer(d.getNom()));
        d.setPrenom(Validation.nettoyer(d.getPrenom()));
        d.setVille(Validation.nettoyer(d.getVille()));
        d.setTelephone(Validation.nettoyer(d.getTelephone()));

        v.exiger(d.getCin() != null && Validation.CIN.matcher(d.getCin()).matches(), "cin doit contenir exactement 8 chiffres")
                .texte(d.getNom(), "nom", 50)
                .texte(d.getPrenom(), "prenom", 50)
                .texte(d.getVille(), "ville", 50)
                .exiger(d.getSexe() != null, "sexe est obligatoire (M ou F)")
                .exiger(d.getGroupeSanguin() != null, "groupeSanguin est obligatoire")
                .exiger(d.getPoids() >= 30 && d.getPoids() <= 250, "poids doit être compris entre 30 et 250 kg")
                .telephoneOptionnel(d.getTelephone());
        if (d.getDateNaissance() == null) {
            v.exiger(false, "dateNaissance est obligatoire (AAAA-MM-JJ)");
        } else {
            int age = Period.between(d.getDateNaissance(), LocalDate.now()).getYears();
            v.exiger(age >= ReglesDon.AGE_MIN, "le donneur doit avoir au moins " + ReglesDon.AGE_MIN + " ans")
                    .exiger(age <= 100, "dateNaissance invraisemblable");
        }
        v.verifier();
    }
}
