package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import tn.fss.donsang.client.model.Modeles;

/**
 * Écran « Vérifications » : appelle directement chaque opération du service SOAP.
 * Chaque résultat s'ouvre dans sa propre fenêtre, sous forme de fiche structurée.
 */
public class ServicesSoapVue extends VBox {

    private final Contexte ctx;

    public ServicesSoapVue(Contexte ctx) {
        this.ctx = ctx;
        setSpacing(12);
        setPadding(new Insets(16, 20, 20, 20));

        Label intro = new Label("Outils de vérification fondés sur les règles médicales du réseau. "
                + "Le résultat s’ouvre dans une fenêtre.");
        intro.getStyleClass().add("info-endpoint");
        getChildren().addAll(
                intro,
                operationEligibilite(),
                operationCompatibilite(),
                operationProchaineDate(),
                operationAttestation());
    }

    private TitledPane operationEligibilite() {
        TextField cin = Ui.champ("08765432", "CIN (8 chiffres)");
        ComboBox<String> type = Ui.combo(Modeles.TYPES_DON, "SANG_TOTAL");
        Button go = bouton("Vérifier", () -> Ui.async("Vérification de l'éligibilité",
                () -> ctx.soap().verifierEligibilite(cin.getText(), type.getValue()),
                r -> Ui.resultat("Éligibilité", "Éligibilité de " + r.getNomComplet(), Rapports.eligibilite(r))));
        return panneau("Éligibilité d'un donneur", ligne("CIN", cin, "Type", type, go));
    }

    private TitledPane operationCompatibilite() {
        ComboBox<String> donneur = Ui.combo(Modeles.GROUPES, "O-");
        ComboBox<String> receveur = Ui.combo(Modeles.GROUPES, "AB+");
        Button go = bouton("Vérifier", () -> Ui.async("Vérification de la compatibilité",
                () -> ctx.soap().verifierCompatibilite(donneur.getValue(), receveur.getValue()),
                r -> Ui.resultat("Compatibilité", "Compatibilité sanguine", Rapports.compatibilite(r))));
        return panneau("Compatibilité sanguine",
                ligne("Donneur", donneur, "Receveur", receveur, go));
    }

    private TitledPane operationProchaineDate() {
        TextField cin = Ui.champ("09876543", "CIN (8 chiffres)");
        ComboBox<String> type = Ui.combo(Modeles.TYPES_DON, "SANG_TOTAL");
        Button go = bouton("Calculer", () -> Ui.async("Calcul de la prochaine date",
                () -> ctx.soap().calculerProchaineDateDon(cin.getText(), type.getValue()),
                r -> Ui.resultat("Prochaine date de don", "Prochaine date de don", Rapports.prochainDon(r))));
        return panneau("Prochaine date de don", ligne("CIN", cin, "Type", type, go));
    }

    private TitledPane operationAttestation() {
        TextField id = Ui.champ("1", "identifiant du don");
        Button go = bouton("Générer", () -> {
            Integer n = Ui.entier(id);
            if (n == null) {
                Ui.avertir("Saisissez un identifiant de don numérique.");
                return;
            }
            Ui.async("Génération de l'attestation", () -> ctx.soap().genererAttestationDon(n),
                    r -> Ui.resultat("Attestation de don", "Attestation n° " + r.getNumero(), Rapports.attestation(r)));
        });
        return panneau("Attestation de don", ligne("N° du don", id, null, null, go));
    }

    private static Button bouton(String operation, Runnable action) {
        Button b = new Button(operation);
        b.getStyleClass().add("soap");
        b.setOnAction(e -> action.run());
        return b;
    }

    private static GridPane ligne(String l1, Control c1, String l2, Control c2, Button go) {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        g.addRow(0, new Label(l1), c1);
        if (l2 != null) {
            g.addRow(0, new Label(l2), c2);
        }
        g.addRow(0, go);
        return g;
    }

    private static TitledPane panneau(String titre, GridPane contenu) {
        TitledPane p = new TitledPane(titre, new HBox(contenu));
        p.setCollapsible(false);
        return p;
    }
}
