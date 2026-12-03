package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import tn.fss.donsang.client.model.Modeles.Centre;

import java.util.List;
import java.util.Optional;

/** Écran Centres de collecte : CRUD via REST. */
public class CentresVue extends BorderPane {

    private final Contexte ctx;
    private final TableView<Centre> table = Ui.table();
    private final TextField recherche = new TextField();
    private final javafx.collections.ObservableList<Centre> donnees;

    public CentresVue(Contexte ctx) {
        this.ctx = ctx;
        table.getColumns().addAll(List.of(
                Ui.colonne("ID", Centre::id, 45),
                Ui.colonne("Nom", Centre::nom, 260),
                Ui.colonne("Ville", Centre::ville, 100),
                Ui.colonne("Adresse", Centre::adresse, 260),
                Ui.colonne("Téléphone", Centre::telephone, 100)));
        // Recherche sur tous les attributs du centre
        donnees = Ui.recherche(table, recherche, c -> java.util.Arrays.asList(c.id(), c.nom(), c.ville(), c.adresse(), c.telephone()));
        recherche.setPromptText("Rechercher : nom, ville, adresse, téléphone…");
        table.setPlaceholder(new Label("Aucun centre ne correspond"));

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        Button ajouter = new Button("Ajouter");
        ajouter.getStyleClass().add("primaire");
        ajouter.setOnAction(e -> formulaire(null).ifPresent(c ->
                Ui.async("Enregistrement du centre", () -> ctx.rest().creerCentre(c), r -> charger())));
        Button modifier = new Button("Modifier");
        modifier.setOnAction(e -> {
            Centre sel = selection();
            if (sel != null) {
                formulaire(sel).ifPresent(c -> Ui.async("Mise à jour du centre",
                        () -> ctx.rest().modifierCentre(sel.id(), c), r -> charger()));
            }
        });
        Button supprimer = new Button("Supprimer");
        supprimer.getStyleClass().add("danger");
        supprimer.setOnAction(e -> {
            Centre sel = selection();
            if (sel != null && Ui.confirmer("Supprimer le centre « " + sel.nom() + " » ?")) {
                Ui.async("Suppression du centre", () -> {
                    ctx.rest().supprimerCentre(sel.id());
                    return null;
                }, r -> charger());
            }
        });

        var barre = Ui.barre(recherche, actualiser, new Separator(), ajouter, modifier, supprimer);
        setTop(barre);
        setCenter(Ui.encadrer(table));
        charger();
    }

    public void charger() {
        Ui.async("Chargement des centres", ctx.rest()::centres, l -> donnees.setAll(l));
    }

    private Centre selection() {
        Centre c = table.getSelectionModel().getSelectedItem();
        if (c == null) {
            Ui.avertir("Sélectionnez d'abord un centre.");
        }
        return c;
    }

    private Optional<Centre> formulaire(Centre existant) {
        Dialog<Centre> dlg = Ui.styliser(new Dialog<>());
        dlg.setTitle(existant == null ? "Nouveau centre" : "Modifier le centre " + existant.id());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField nom = Ui.champ(existant == null ? null : existant.nom(), "");
        TextField ville = Ui.champ(existant == null ? null : existant.ville(), "");
        TextField adresse = Ui.champ(existant == null ? null : existant.adresse(), "optionnelle");
        TextField tel = Ui.champ(existant == null ? null : existant.telephone(), "8 chiffres (optionnel)");
        dlg.getDialogPane().setContent(Ui.formulaire("Nom", nom, "Ville", ville, "Adresse", adresse, "Téléphone", tel));
        dlg.setResultConverter(b -> b != ButtonType.OK ? null
                : new Centre(null, Ui.texte(nom), Ui.texte(ville), Ui.texte(adresse), Ui.texte(tel)));
        return dlg.showAndWait();
    }
}
