package tn.fss.donsang.metier;

import tn.fss.donsang.dao.DemandeDao;
import tn.fss.donsang.dao.DonDao;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.model.DemandeUrgente;
import tn.fss.donsang.model.Don;
import tn.fss.donsang.model.Enums.StatutDemande;
import tn.fss.donsang.model.Enums.TypeDon;
import tn.fss.donsang.model.GroupeSanguin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Stock disponible par groupe sanguin, calculé à partir des dons encore conservables
 * (sang total : 42 j, plaquettes : 5 j, plasma : 1 an) et comparé aux demandes ouvertes.
 */
public class StockMetier {

    public record LigneStock(GroupeSanguin groupe, int pochesSangTotal, int pochesPlasma, int pochesPlaquettes,
                             int besoinsOuverts, String niveau) {
    }

    private final DonDao donDao = new DonDao();
    private final DemandeDao demandeDao = new DemandeDao();

    public List<LigneStock> calculer() {
        LocalDate aujourdHui = LocalDate.now();
        return JpaUtil.executer(em -> {
            List<Don> recents = donDao.depuis(em, aujourdHui.minusYears(1));
            List<DemandeUrgente> ouvertes = demandeDao.rechercher(em, StatutDemande.OUVERTE, null);
            List<LigneStock> lignes = new ArrayList<>();
            for (GroupeSanguin g : GroupeSanguin.values()) {
                int sang = compter(recents, g, TypeDon.SANG_TOTAL, aujourdHui);
                int plasma = compter(recents, g, TypeDon.PLASMA, aujourdHui);
                int plaquettes = compter(recents, g, TypeDon.PLAQUETTES, aujourdHui);
                int besoins = ouvertes.stream().filter(d -> d.getGroupeSanguin() == g)
                        .mapToInt(DemandeUrgente::getNbPoches).sum();
                String niveau = (sang < besoins || sang < ReglesDon.SEUIL_STOCK_CRITIQUE) ? "CRITIQUE"
                        : sang < 2 * ReglesDon.SEUIL_STOCK_CRITIQUE ? "BAS" : "OK";
                lignes.add(new LigneStock(g, sang, plasma, plaquettes, besoins, niveau));
            }
            return lignes;
        });
    }

    private int compter(List<Don> dons, GroupeSanguin g, TypeDon type, LocalDate aujourdHui) {
        return (int) dons.stream()
                .filter(d -> d.getTypeDon() == type)
                .filter(d -> d.getDonneur().getGroupeSanguin() == g)
                .filter(d -> d.isEncoreConservable(aujourdHui))
                .count();
    }
}
