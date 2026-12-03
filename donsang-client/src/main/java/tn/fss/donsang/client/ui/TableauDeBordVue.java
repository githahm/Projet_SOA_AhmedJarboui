package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import tn.fss.donsang.client.model.Modeles.Demande;
import tn.fss.donsang.client.model.Modeles.Don;
import tn.fss.donsang.client.model.Modeles.Donneur;
import tn.fss.donsang.client.model.Modeles.Stock;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Écran d'accueil : quatre indicateurs clés et les alertes en cours.
 * Toutes les données viennent de l'API REST (donneurs, dons, demandes, stocks) ;
 * les indicateurs sont calculés côté client à partir de ces ressources.
 */
public class TableauDeBordVue extends VBox {

    /** Toutes les ressources nécessaires, chargées en un seul appel asynchrone. */
    private record Donnees(List<Donneur> donneurs, List<Don> dons, List<Demande> demandes, List<Stock> stocks) {
    }

    private final Contexte ctx;

    private final Label kpiDonneurs = new Label("–");
    private final Label kpiDonneursDetail = new Label();
    private final Label kpiPoches = new Label("–");
    private final Label kpiPochesDetail = new Label();
    private final Label kpiDemandes = new Label("–");
    private final Label kpiDemandesDetail = new Label();
    private final Label kpiDons = new Label("–");
    private final Label kpiDonsDetail = new Label();
    private final Label miseAJour = new Label();
    private final VBox listeAlertes = new VBox(8);

    public TableauDeBordVue(Contexte ctx) {
        this.ctx = ctx;
        getStyleClass().add("tableau-de-bord");
        setSpacing(18);
        setPadding(new Insets(20, 24, 24, 24));

        // ---- en-tête
        Label titre = new Label("Tableau de bord");
        titre.getStyleClass().add("tdb-titre");
        miseAJour.getStyleClass().add("tdb-sous-titre");
        VBox titres = new VBox(2, titre, miseAJour);
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        HBox entete = new HBox(titres, espace, actualiser);
        entete.setAlignment(Pos.CENTER_LEFT);

        // ---- indicateurs clés
        HBox kpis = new HBox(16,
                kpi("Donneurs inscrits", kpiDonneurs, kpiDonneursDetail, "kpi-neutre"),
                kpi("Poches de sang disponibles", kpiPoches, kpiPochesDetail, "kpi-rouge"),
                kpi("Demandes urgentes ouvertes", kpiDemandes, kpiDemandesDetail, "kpi-orange"),
                kpi("Dons sur 30 jours", kpiDons, kpiDonsDetail, "kpi-bleu"));

        // ---- alertes en cours
        ScrollPane defilementAlertes = new ScrollPane(listeAlertes);
        defilementAlertes.setFitToWidth(true);
        defilementAlertes.getStyleClass().add("defilement-carte");
        VBox carteAlertes = carte("Alertes en cours", defilementAlertes);
        VBox.setVgrow(carteAlertes, Priority.ALWAYS);

        getChildren().addAll(entete, kpis, carteAlertes);
        charger();
    }

    public void charger() {
        Ui.async("Chargement du tableau de bord",
                () -> new Donnees(ctx.rest().donneurs(null, null), ctx.rest().dons(null, null, null),
                        ctx.rest().demandes("OUVERTE", null), ctx.rest().stocks()),
                this::afficher);
    }

    private void afficher(Donnees d) {
        LocalDate aujourdHui = LocalDate.now();

        // Donneurs
        kpiDonneurs.setText(String.valueOf(d.donneurs().size()));
        long universels = d.donneurs().stream().filter(x -> "O-".equals(x.groupeSanguin())).count();
        long villes = d.donneurs().stream().map(Donneur::ville).distinct().count();
        kpiDonneursDetail.setText(universels + " donneurs universels O- · " + villes + " villes");

        // Stocks
        int sang = d.stocks().stream().mapToInt(Stock::pochesSangTotal).sum();
        int plasma = d.stocks().stream().mapToInt(Stock::pochesPlasma).sum();
        int plaquettes = d.stocks().stream().mapToInt(Stock::pochesPlaquettes).sum();
        long critiques = d.stocks().stream().filter(s -> "CRITIQUE".equals(s.niveau())).count();
        kpiPoches.setText(String.valueOf(sang));
        kpiPochesDetail.setText(critiques + "/8 groupes en stock critique · + " + plasma + " plasma, "
                + plaquettes + " plaquettes");

        // Demandes urgentes
        long nbCritiques = d.demandes().stream().filter(x -> "CRITIQUE".equals(x.niveau())).count();
        int pochesDemandees = d.demandes().stream().mapToInt(x -> x.nbPoches() == null ? 0 : x.nbPoches()).sum();
        kpiDemandes.setText(String.valueOf(d.demandes().size()));
        kpiDemandesDetail.setText(nbCritiques + " critique" + (nbCritiques > 1 ? "s" : "") + " · "
                + pochesDemandees + " poches demandées");

        // Dons récents
        List<Don> recents = d.dons().stream()
                .filter(x -> x.dateDon() != null && !x.dateDon().isBefore(aujourdHui.minusDays(30))).toList();
        int volume = recents.stream().mapToInt(x -> x.volumeMl() == null ? 0 : x.volumeMl()).sum();
        kpiDons.setText(String.valueOf(recents.size()));
        kpiDonsDetail.setText(String.format(Locale.FRANCE, "%.1f litres collectés · %d dons au total",
                volume / 1000.0, d.dons().size()));

        // Alertes : critiques d'abord, puis les plus récentes
        listeAlertes.getChildren().clear();
        if (d.demandes().isEmpty()) {
            Label rien = new Label("Aucune demande urgente en cours.");
            rien.getStyleClass().add("tdb-vide");
            listeAlertes.getChildren().add(rien);
        }
        d.demandes().stream()
                .sorted(Comparator.comparing((Demande x) -> rang(x.niveau()))
                        .thenComparing(Demande::dateDemande, Comparator.nullsLast(Comparator.reverseOrder())))
                .forEach(x -> listeAlertes.getChildren().add(ligneAlerte(x)));

        miseAJour.setText("Situation au " + aujourdHui.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRANCE)));
    }

    // ------------------------------------------------------------------ composants

    private static VBox kpi(String libelle, Label valeur, Label detail, String classe) {
        Label l = new Label(libelle);
        l.getStyleClass().add("kpi-libelle");
        valeur.getStyleClass().add("kpi-valeur");
        detail.getStyleClass().add("kpi-detail");
        detail.setWrapText(true);
        detail.setMinHeight(Region.USE_PREF_SIZE); // le texte passe à la ligne au lieu d'être tronqué
        VBox v = new VBox(4, l, valeur, detail);
        v.getStyleClass().addAll("kpi", classe);
        HBox.setHgrow(v, Priority.ALWAYS);
        v.setMaxWidth(Double.MAX_VALUE);
        v.setPrefWidth(0);
        return v;
    }

    private static VBox carte(String titre, Region contenu) {
        Label t = new Label(titre);
        t.getStyleClass().add("carte-titre");
        VBox.setVgrow(contenu, Priority.ALWAYS);
        VBox v = new VBox(10, t, contenu);
        v.getStyleClass().add("carte-tdb");
        return v;
    }

    private static HBox ligneAlerte(Demande d) {
        Label niveau = new Label(d.niveau());
        niveau.getStyleClass().addAll("niveau", "niveau-" + d.niveau().toLowerCase(Locale.ROOT));
        niveau.setMinWidth(Region.USE_PREF_SIZE);
        Label hopital = new Label(d.hopital());
        hopital.getStyleClass().add("alerte-hopital");
        Label detail = new Label(d.ville() + " · " + (d.dateDemande() == null ? "" : d.dateDemande()));
        detail.getStyleClass().add("alerte-detail");
        VBox textes = new VBox(1, hopital, detail);
        HBox.setHgrow(textes, Priority.ALWAYS);
        Label besoin = new Label(d.nbPoches() + " × " + d.groupeSanguin());
        besoin.getStyleClass().add("alerte-besoin");
        besoin.setMinWidth(Region.USE_PREF_SIZE);
        HBox h = new HBox(12, niveau, textes, besoin);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().add("ligne-alerte");
        return h;
    }

    private static int rang(String niveau) {
        return switch (niveau == null ? "" : niveau) {
            case "CRITIQUE" -> 0;
            case "HAUTE" -> 1;
            default -> 2;
        };
    }
}
