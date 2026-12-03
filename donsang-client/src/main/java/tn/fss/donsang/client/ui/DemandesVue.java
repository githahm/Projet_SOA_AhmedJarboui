package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import tn.fss.donsang.client.model.Modeles;
import tn.fss.donsang.client.model.Modeles.Demande;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Écran Demandes urgentes : CRUD + PATCH du statut via REST,
 * et recherche des donneurs mobilisables via SOAP (règles de compatibilité + éligibilité).
 */
public class DemandesVue extends BorderPane {

    private final Contexte ctx;
    private final TableView<Demande> table = Ui.table();
    private final ComboBox<String> filtreStatut = Ui.combo(List.of("Toutes", "OUVERTE", "SATISFAITE", "ANNULEE"), "OUVERTE");

    public DemandesVue(Contexte ctx) {
        this.ctx = ctx;
        table.getColumns().addAll(List.of(
                Ui.colonne("ID", Demande::id, 45),
                Ui.colonne("Date", Demande::dateDemande, 90),
                Ui.colonne("Niveau", Demande::niveau, 85),
                Ui.colonne("Hôpital", Demande::hopital, 200),
                Ui.colonne("Ville", Demande::ville, 90),
                Ui.colonne("Groupe", Demande::groupeSanguin, 65),
                Ui.colonne("Poches", Demande::nbPoches, 60),
                Ui.colonne("Statut", Demande::statut, 90)));
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Demande d, boolean vide) {
                super.updateItem(d, vide);
                getStyleClass().remove("ligne-critique");
                if (!vide && d != null && "CRITIQUE".equals(d.niveau()) && "OUVERTE".equals(d.statut())) {
                    getStyleClass().add("ligne-critique");
                }
            }
        });

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        Button ajouter = new Button("Nouvelle demande");
        ajouter.getStyleClass().add("primaire");
        ajouter.setOnAction(e -> formulaire(null).ifPresent(d ->
                Ui.async("Enregistrement de la demande", () -> ctx.rest().creerDemande(d), r -> charger())));
        Button modifier = new Button("Modifier");
        modifier.setOnAction(e -> {
            Demande sel = selection();
            if (sel != null) {
                formulaire(sel).ifPresent(d -> Ui.async("Mise à jour de la demande",
                        () -> ctx.rest().modifierDemande(sel.id(), d), r -> charger()));
            }
        });
        Button satisfaite = new Button("Marquer satisfaite");
        satisfaite.setOnAction(e -> statut("SATISFAITE"));
        Button annuler = new Button("Annuler la demande");
        annuler.getStyleClass().add("danger");
        annuler.setOnAction(e -> statut("ANNULEE"));
        Button supprimer = new Button("Supprimer");
        supprimer.getStyleClass().add("danger");
        supprimer.setOnAction(e -> {
            Demande sel = selection();
            if (sel != null && Ui.confirmer("Supprimer la demande n° " + sel.id() + " ?")) {
                Ui.async("Suppression de la demande", () -> {
                    ctx.rest().supprimerDemande(sel.id());
                    return null;
                }, r -> charger());
            }
        });
        Button mobiliser = new Button("Trouver des donneurs");
        mobiliser.getStyleClass().add("soap");
        mobiliser.setOnAction(e -> {
            Demande sel = selection();
            if (sel != null) {
                Ui.async("Recherche de donneurs disponibles",
                        () -> ctx.soap().trouverDonneursCompatibles(sel.groupeSanguin(), sel.ville()),
                        l -> Ui.resultat("Donneurs disponibles", "Demande n° " + sel.id() + " - " + sel.hopital(),
                                Rapports.donneurs(sel.groupeSanguin(), sel.ville(), l)));
            }
        });

        var barre = Ui.barre(new Label("Statut :"), filtreStatut, actualiser, new Separator(), ajouter, modifier,
                satisfaite, annuler, supprimer, new Separator(), mobiliser);
        setTop(barre);
        setCenter(Ui.encadrer(table));
        charger();
    }

    public void charger() {
        String statut = "Toutes".equals(filtreStatut.getValue()) ? null : filtreStatut.getValue();
        Ui.async("Chargement des demandes", () -> ctx.rest().demandes(statut, null), l -> table.getItems().setAll(l));
    }

    private Demande selection() {
        Demande d = table.getSelectionModel().getSelectedItem();
        if (d == null) {
            Ui.avertir("Sélectionnez d'abord une demande.");
        }
        return d;
    }

    private void statut(String statut) {
        Demande sel = selection();
        if (sel != null) {
            Ui.async("Mise à jour du statut", () -> ctx.rest().changerStatut(sel.id(), statut),
                    r -> charger());
        }
    }

    private Optional<Demande> formulaire(Demande existant) {
        Dialog<Demande> dlg = Ui.styliser(new Dialog<>());
        dlg.setTitle(existant == null ? "Nouvelle demande urgente" : "Modifier la demande " + existant.id());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        TextField hopital = Ui.champ(existant == null ? null : existant.hopital(), "");
        TextField ville = Ui.champ(existant == null ? "Sfax" : existant.ville(), "");
        ComboBox<String> groupe = Ui.combo(Modeles.GROUPES, existant == null ? "O-" : existant.groupeSanguin());
        TextField poches = Ui.champ(existant == null ? "2" : String.valueOf(existant.nbPoches()), "1 à 50");
        ComboBox<String> niveau = Ui.combo(Modeles.NIVEAUX, existant == null ? "HAUTE" : existant.niveau());
        DatePicker date = new DatePicker(existant == null ? LocalDate.now() : existant.dateDemande());
        dlg.getDialogPane().setContent(Ui.formulaire("Hôpital", hopital, "Ville", ville, "Groupe sanguin", groupe,
                "Nombre de poches", poches, "Niveau d'urgence", niveau, "Date", date));
        dlg.setResultConverter(b -> b != ButtonType.OK ? null : new Demande(null, Ui.texte(hopital), Ui.texte(ville),
                groupe.getValue(), Ui.entier(poches), niveau.getValue(), date.getValue(),
                existant == null ? null : existant.statut()));
        return dlg.showAndWait();
    }
}
