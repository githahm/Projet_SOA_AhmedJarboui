package tn.fss.donsang.metier;

import jakarta.persistence.EntityManager;
import tn.fss.donsang.dao.CentreDao;
import tn.fss.donsang.dao.DonDao;
import tn.fss.donsang.dao.DonneurDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.CentreCollecte;
import tn.fss.donsang.model.Don;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;
import java.util.List;

/** Enregistrement des dons : vérifie les références et l'éligibilité du donneur à la date du don. */
public class DonMetier {

    /** Données saisies pour créer ou modifier un don (références par identifiant). */
    public record Saisie(Long donneurId, Long centreId, LocalDate dateDon, TypeDon typeDon, Integer volumeMl) {
    }

    private final DonDao donDao = new DonDao();
    private final DonneurDao donneurDao = new DonneurDao();
    private final CentreDao centreDao = new CentreDao();
    private final EligibiliteMetier eligibilite = new EligibiliteMetier();

    public List<Don> lister(Long donneurId, Long centreId, TypeDon type) {
        return JpaUtil.executer(em -> donDao.rechercher(em, donneurId, centreId, type));
    }

    public List<Don> listerParDonneur(Long donneurId) {
        return JpaUtil.executer(em -> {
            donneurDao.trouver(em, donneurId)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Donneur", donneurId));
            return donDao.rechercher(em, donneurId, null, null);
        });
    }

    public Don trouver(Long id) {
        return JpaUtil.executer(em -> donDao.trouver(em, id)
                .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Don", id)));
    }

    public Don creer(Saisie s) {
        return JpaUtil.executer(em -> {
            Don don = new Don();
            appliquer(em, don, s, null);
            return donDao.ajouter(em, don);
        });
    }

    public Don modifier(Long id, Saisie s) {
        return JpaUtil.executer(em -> {
            Don don = donDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Don", id));
            appliquer(em, don, s, id);
            return don;
        });
    }

    public void supprimer(Long id) {
        JpaUtil.executer(em -> {
            Don don = donDao.trouver(em, id)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Don", id));
            donDao.supprimer(em, don);
            return null;
        });
    }

    private void appliquer(EntityManager em, Don don, Saisie s, Long idExclu) {
        if (s == null) {
            throw new DonSangException.DonneesInvalides("Corps de la requête vide");
        }
        Validation v = new Validation()
                .exiger(s.donneurId() != null, "donneurId est obligatoire")
                .exiger(s.centreId() != null, "centreId est obligatoire")
                .exiger(s.typeDon() != null, "typeDon est obligatoire (SANG_TOTAL, PLASMA, PLAQUETTES)")
                .exiger(s.volumeMl() != null && s.volumeMl() >= ReglesDon.VOLUME_MIN_ML && s.volumeMl() <= ReglesDon.VOLUME_MAX_ML,
                        "volumeMl doit être compris entre " + ReglesDon.VOLUME_MIN_ML + " et " + ReglesDon.VOLUME_MAX_ML);
        LocalDate date = s.dateDon() == null ? LocalDate.now() : s.dateDon();
        v.exiger(!date.isAfter(LocalDate.now()), "dateDon ne peut pas être dans le futur");
        v.verifier();

        Donneur donneur = donneurDao.trouver(em, s.donneurId())
                .orElseThrow(() -> new DonSangException.DonneesInvalides("Le donneur " + s.donneurId() + " n'existe pas"));
        CentreCollecte centre = centreDao.trouver(em, s.centreId())
                .orElseThrow(() -> new DonSangException.DonneesInvalides("Le centre " + s.centreId() + " n'existe pas"));

        // Règle métier : on n'enregistre pas un don si le donneur n'était pas éligible à cette date
        List<Don> historique = donDao.rechercher(em, donneur.getId(), null, null).stream()
                .filter(x -> !x.getId().equals(idExclu))
                .toList();
        EligibiliteMetier.Resultat r = eligibilite.evaluer(donneur, historique, s.typeDon(), date);
        if (!r.eligible()) {
            throw new DonSangException.Conflit("Le donneur " + donneur.getNomComplet()
                    + " n'est pas éligible à un don " + s.typeDon() + " le " + date, r.motifs());
        }

        don.setDonneur(donneur);
        don.setCentre(centre);
        don.setDateDon(date);
        don.setTypeDon(s.typeDon());
        don.setVolumeMl(s.volumeMl());
    }
}
