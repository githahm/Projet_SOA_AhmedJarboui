package tn.fss.donsang.metier;

import tn.fss.donsang.dao.DonDao;
import tn.fss.donsang.dao.DonneurDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.Don;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.model.Enums.Sexe;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Règles d'éligibilité au don : âge, poids, délai depuis le dernier don du même type,
 * nombre maximal de dons de sang total sur 12 mois glissants.
 */
public class EligibiliteMetier {

    /**
     * @param eligible       vrai si le donneur peut donner à la date évaluée
     * @param motifs         raisons du refus (vide si éligible)
     * @param prochaineDate  première date possible ; null si le refus est définitif ou sans date connue
     */
    public record Resultat(Donneur donneur, TypeDon typeDon, LocalDate dateEvaluee,
                           boolean eligible, List<String> motifs, LocalDate prochaineDate) {
    }

    private final DonneurDao donneurDao = new DonneurDao();
    private final DonDao donDao = new DonDao();

    /** Évalue un donneur identifié par son CIN, aujourd'hui. */
    public Resultat evaluerParCin(String cin, TypeDon type) {
        return JpaUtil.executer(em -> {
            Donneur d = donneurDao.trouverParCin(em, cin)
                    .orElseThrow(() -> new DonSangException.RessourceIntrouvable("Donneur (CIN)", cin));
            List<Don> historique = donDao.rechercher(em, d.getId(), null, null);
            return evaluer(d, historique, type, LocalDate.now());
        });
    }

    /** Calcul pur (sans base de données), réutilisé par DonMetier et CompatibiliteMetier. */
    public Resultat evaluer(Donneur d, List<Don> historique, TypeDon type, LocalDate date) {
        TypeDon t = type == null ? TypeDon.SANG_TOTAL : type;
        List<String> motifs = new ArrayList<>();
        List<LocalDate> datesPossibles = new ArrayList<>();
        boolean definitif = false;

        int age = Period.between(d.getDateNaissance(), date).getYears();
        if (age < ReglesDon.AGE_MIN) {
            motifs.add("Âge " + age + " ans : minimum " + ReglesDon.AGE_MIN + " ans");
            datesPossibles.add(d.getDateNaissance().plusYears(ReglesDon.AGE_MIN));
        } else if (age > ReglesDon.AGE_MAX) {
            motifs.add("Âge " + age + " ans : maximum " + ReglesDon.AGE_MAX + " ans");
            definitif = true;
        }

        if (d.getPoids() < ReglesDon.POIDS_MIN_KG) {
            motifs.add("Poids " + d.getPoids() + " kg : minimum " + ReglesDon.POIDS_MIN_KG + " kg");
            definitif = true; // pas de date prévisible
        }

        // Dons antérieurs ou égaux à la date évaluée, du plus récent au plus ancien
        List<Don> anterieurs = historique.stream()
                .filter(x -> !x.getDateDon().isAfter(date))
                .sorted(Comparator.comparing(Don::getDateDon).reversed())
                .toList();

        anterieurs.stream().filter(x -> x.getTypeDon() == t).findFirst().ifPresent(dernier -> {
            LocalDate possible = dernier.getDateDon().plusDays(t.getDelaiMinJours());
            if (possible.isAfter(date)) {
                motifs.add("Dernier don " + t + " le " + dernier.getDateDon() + " : délai minimal de "
                        + t.getDelaiMinJours() + " jours (possible à partir du " + possible + ")");
                datesPossibles.add(possible);
            }
        });

        if (t == TypeDon.SANG_TOTAL) {
            int max = d.getSexe() == Sexe.F ? ReglesDon.MAX_SANG_TOTAL_PAR_AN_FEMME : ReglesDon.MAX_SANG_TOTAL_PAR_AN_HOMME;
            List<LocalDate> surUnAn = anterieurs.stream()
                    .filter(x -> x.getTypeDon() == TypeDon.SANG_TOTAL)
                    .map(Don::getDateDon)
                    .filter(dt -> dt.isAfter(date.minusYears(1)))
                    .sorted()
                    .toList();
            if (surUnAn.size() >= max) {
                // il faut que les (n - max + 1) dons les plus anciens sortent de la fenêtre de 12 mois
                LocalDate possible = surUnAn.get(surUnAn.size() - max).plusYears(1).plusDays(1);
                motifs.add(surUnAn.size() + " dons de sang total sur 12 mois : maximum " + max
                        + (d.getSexe() == Sexe.F ? " pour une femme" : " pour un homme"));
                datesPossibles.add(possible);
            }
        }

        boolean eligible = motifs.isEmpty();
        LocalDate prochaine = eligible ? date
                : definitif ? null
                : datesPossibles.stream().filter(Objects::nonNull).max(LocalDate::compareTo).orElse(null);
        return new Resultat(d, t, date, eligible, List.copyOf(motifs), prochaine);
    }
}
