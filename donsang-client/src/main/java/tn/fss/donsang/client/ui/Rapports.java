package tn.fss.donsang.client.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import tn.fss.donsang.client.soap.*;

import java.util.List;

/**
 * Mise en forme des résultats du service de vérification (SOAP) sous forme de fiches :
 * un bandeau de statut, une grille « libellé / valeur », puis les détails (motifs, groupes, liste).
 */
public final class Rapports {

    private Rapports() {
    }

    public static Node eligibilite(Eligibilite e) {
        VBox v = fiche();
        v.getChildren().add(bandeau(e.isEligible(), e.isEligible()
                ? "Éligible : le donneur peut donner aujourd’hui"
                : "Non éligible"));
        v.getChildren().add(grille(
                "Donneur", e.getNomComplet(),
                "CIN", e.getCin(),
                "Groupe sanguin", e.getGroupeSanguin(),
                "Type de don", String.valueOf(e.getTypeDon()),
                "Évalué le", Ui.date(e.getDateEvaluee()),
                "Prochaine date possible", e.isEligible() ? "Aujourd’hui"
                        : e.getProchaineDatePossible() == null ? "Aucune (refus définitif)" : Ui.date(e.getProchaineDatePossible())));
        List<String> motifs = e.getMotifs() == null ? List.of() : e.getMotifs().getMotif();
        if (!motifs.isEmpty()) {
            v.getChildren().add(section("Motifs du refus"));
            motifs.forEach(m -> v.getChildren().add(puce(m)));
        }
        return v;
    }

    public static Node compatibilite(Compatibilite c) {
        VBox v = fiche();
        v.getChildren().add(bandeau(c.isCompatible(), c.isCompatible()
                ? "Compatible : " + c.getGroupeDonneur() + " peut donner à " + c.getGroupeReceveur()
                : "Incompatible : " + c.getGroupeDonneur() + " ne peut pas donner à " + c.getGroupeReceveur()));
        v.getChildren().add(grille(
                "Groupe du donneur", c.getGroupeDonneur(),
                "Groupe du receveur", c.getGroupeReceveur()));
        v.getChildren().add(section("Explication"));
        Label explication = new Label(c.getExplication().replaceAll("\\s*Groupes donneurs acceptés.*$", ""));
        explication.setWrapText(true);
        explication.getStyleClass().add("fiche-texte");
        v.getChildren().add(explication);
        v.getChildren().add(section("Groupes donneurs acceptés pour " + c.getGroupeReceveur()));
        FlowPane groupes = new FlowPane(8, 8);
        if (c.getGroupesDonneursAcceptes() != null) {
            c.getGroupesDonneursAcceptes().getGroupe().forEach(g -> {
                Label p = new Label(g);
                p.getStyleClass().add("pastille-groupe");
                groupes.getChildren().add(p);
            });
        }
        v.getChildren().add(groupes);
        return v;
    }

    public static Node prochainDon(ProchainDon p) {
        VBox v = fiche();
        boolean maintenant = p.getJoursRestants() == 0;
        boolean jamais = p.getJoursRestants() < 0;
        v.getChildren().add(bandeau(maintenant, maintenant ? "Peut donner dès aujourd’hui"
                : jamais ? "Aucun don possible" : "Prochain don dans " + p.getJoursRestants() + " jours"));
        v.getChildren().add(grille(
                "CIN", p.getCin(),
                "Type de don", String.valueOf(p.getTypeDon()),
                "Dernier don", Ui.date(p.getDateDernierDon()),
                "Prochaine date", Ui.date(p.getProchaineDate()),
                "Jours restants", jamais ? "–" : String.valueOf(p.getJoursRestants())));
        Label message = new Label(p.getMessage());
        message.setWrapText(true);
        message.getStyleClass().add("fiche-texte");
        v.getChildren().add(message);
        return v;
    }

    public static Node attestation(AttestationDon a) {
        VBox v = fiche();
        Label titre = new Label("ATTESTATION DE DON");
        titre.getStyleClass().add("attestation-titre");
        Label numero = new Label("N° " + a.getNumero());
        numero.getStyleClass().add("attestation-numero");
        VBox entete = new VBox(2, titre, numero);
        entete.getStyleClass().add("attestation-entete");
        v.getChildren().add(entete);
        v.getChildren().add(grille(
                "Donneur", a.getDonneur(),
                "CIN", a.getCin(),
                "Groupe sanguin", a.getGroupeSanguin(),
                "Centre", a.getCentre() + " (" + a.getVilleCentre() + ")",
                "Date du don", Ui.date(a.getDateDon()),
                "Type et volume", a.getTypeDon() + " · " + a.getVolumeMl() + " ml",
                "Émise le", Ui.date(a.getDateEmission())));
        Label message = new Label(a.getMessage());
        message.setWrapText(true);
        message.getStyleClass().add("fiche-texte");
        v.getChildren().add(message);
        return v;
    }

    public static Node donneurs(String groupeReceveur, String ville, List<DonneurInfo> liste) {
        VBox v = fiche();
        v.getChildren().add(bandeau(!liste.isEmpty(), liste.isEmpty()
                ? "Aucun donneur disponible pour le moment"
                : liste.size() + " donneur" + (liste.size() > 1 ? "s" : "") + " compatible" + (liste.size() > 1 ? "s" : "")
                + " et éligible" + (liste.size() > 1 ? "s" : "") + " aujourd’hui"));
        v.getChildren().add(grille(
                "Groupe demandé", groupeReceveur,
                "Ville", ville == null ? "Toutes" : ville));
        if (!liste.isEmpty()) {
            TableView<DonneurInfo> t = Ui.table();
            t.getColumns().addAll(List.of(
                    Ui.colonne("Nom", DonneurInfo::getNom, 130),
                    Ui.colonne("Prénom", DonneurInfo::getPrenom, 120),
                    Ui.colonne("Groupe", DonneurInfo::getGroupeSanguin, 70),
                    Ui.colonne("Ville", DonneurInfo::getVille, 100),
                    Ui.colonne("Téléphone", d -> d.getTelephone() == null ? "–" : d.getTelephone(), 110)));
            t.getItems().setAll(liste);
            t.setPrefHeight(Math.min(320, 52 + 40 * liste.size()));
            v.getChildren().add(t);
        }
        return v;
    }

    // ------------------------------------------------------------------ composants

    private static VBox fiche() {
        VBox v = new VBox(12);
        v.getStyleClass().add("fiche");
        return v;
    }

    private static HBox bandeau(boolean positif, String texte) {
        Label l = new Label(texte);
        l.getStyleClass().add("bandeau-texte");
        l.setWrapText(true);
        HBox h = new HBox(l);
        h.setAlignment(Pos.CENTER_LEFT);
        h.getStyleClass().addAll("bandeau", positif ? "bandeau-ok" : "bandeau-ko");
        return h;
    }

    /** Grille libellé / valeur ; les arguments vont par paires. */
    private static GridPane grille(String... paires) {
        GridPane g = new GridPane();
        g.getStyleClass().add("fiche-grille");
        g.setHgap(18);
        g.setVgap(8);
        for (int i = 0; i < paires.length; i += 2) {
            Label cle = new Label(paires[i]);
            cle.getStyleClass().add("fiche-cle");
            Label valeur = new Label(paires[i + 1] == null ? "–" : paires[i + 1]);
            valeur.getStyleClass().add("fiche-valeur");
            valeur.setWrapText(true);
            g.addRow(i / 2, cle, valeur);
        }
        return g;
    }

    private static Label section(String titre) {
        Label l = new Label(titre);
        l.getStyleClass().add("fiche-section");
        return l;
    }

    private static Label puce(String texte) {
        Label l = new Label("•  " + texte);
        l.setWrapText(true);
        l.getStyleClass().add("fiche-texte");
        return l;
    }
}
