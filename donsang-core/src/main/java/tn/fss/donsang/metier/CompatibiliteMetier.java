package tn.fss.donsang.metier;

import tn.fss.donsang.dao.DonDao;
import tn.fss.donsang.dao.DonneurDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.model.Enums.TypeDon;
import tn.fss.donsang.model.GroupeSanguin;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Compatibilité sanguine et recherche de donneurs mobilisables pour une demande. */
public class CompatibiliteMetier {

    public record Resultat(GroupeSanguin donneur, GroupeSanguin receveur, boolean compatible, String explication) {
    }

    private final DonneurDao donneurDao = new DonneurDao();
    private final DonDao donDao = new DonDao();
    private final EligibiliteMetier eligibilite = new EligibiliteMetier();

    /** @throws DonSangException.DonneesInvalides si un groupe est mal écrit */
    public Resultat verifier(String groupeDonneur, String groupeReceveur) {
        GroupeSanguin gd = lireGroupe(groupeDonneur, "groupeDonneur");
        GroupeSanguin gr = lireGroupe(groupeReceveur, "groupeReceveur");
        boolean ok = gd.peutDonnerA(gr);
        String explication;
        if (ok) {
            explication = "Compatible : un donneur " + gd + " peut donner à un receveur " + gr + ".";
        } else {
            StringBuilder sb = new StringBuilder("Incompatible : ");
            if (gd.isRhesusPositif() && !gr.isRhesusPositif()) {
                sb.append("un donneur Rh+ ne peut pas donner à un receveur Rh-. ");
            }
            // ABO compatible si le donneur est O, ou si tous ses antigènes (A et/ou B) sont présents chez le receveur
            boolean aboCompatible = gd.getAbo().equals("O") || gr.getAbo().contains(gd.getAbo());
            if (!aboCompatible) {
                sb.append("les antigènes ").append(gd.getAbo()).append(" seraient attaqués par le receveur ")
                        .append(gr.getAbo()).append(". ");
            }
            explication = sb.toString().trim();
        }
        String donneursPossibles = gr.donneursCompatibles().stream().map(GroupeSanguin::getLibelle)
                .collect(Collectors.joining(", "));
        return new Resultat(gd, gr, ok, explication + " Groupes donneurs acceptés pour " + gr + " : " + donneursPossibles + ".");
    }

    /** Donneurs de groupe compatible ET éligibles aujourd'hui à un don de sang total. */
    public List<Donneur> donneursMobilisables(String groupeReceveur, String ville) {
        GroupeSanguin gr = lireGroupe(groupeReceveur, "groupeReceveur");
        Set<GroupeSanguin> groupes = gr.donneursCompatibles();
        String v = Validation.nettoyer(ville);
        LocalDate aujourdHui = LocalDate.now();
        return JpaUtil.executer(em -> donneurDao.rechercherParGroupes(em, groupes, v).stream()
                .filter(d -> eligibilite.evaluer(d, donDao.rechercher(em, d.getId(), null, null),
                        TypeDon.SANG_TOTAL, aujourdHui).eligible())
                .toList());
    }

    public static GroupeSanguin lireGroupe(String valeur, String champ) {
        try {
            return GroupeSanguin.fromLibelle(valeur);
        } catch (IllegalArgumentException e) {
            throw new DonSangException.DonneesInvalides(champ + " : " + e.getMessage());
        }
    }
}
