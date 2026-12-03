package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import tn.fss.donsang.client.model.Modeles;
import tn.fss.donsang.client.model.Modeles.Centre;
import tn.fss.donsang.client.model.Modeles.Don;
import tn.fss.donsang.client.model.Modeles.Donneur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Écran Dons : CRUD via REST + attestation via SOAP. */
public class DonsVue extends BorderPane {

    private final Contexte ctx;
    private final TableView<Don> table = Ui.table();
    private final ComboBox<String> filtreType;

    public DonsVue(Contexte ctx) {
        this.ctx = ctx;
        List<String> types = new ArrayList<>(List.of("Tous"));
        types.addAll(Modeles.TYPES_DON);
        filtreType = Ui.combo(types, "Tous");

        table.getColumns().addAll(List.of(
                Ui.colonne("ID", Don::id, 45),
                Ui.colonne("Date", Don::dateDon, 90),
                Ui.colonne("Donneur", Don::donneurNom, 150),
                Ui.colonne("Groupe", Don::groupeSanguin, 65),
                Ui.colonne("Type", Don::typeDon, 100),
                Ui.colonne("Volume (ml)", Don::volumeMl, 85),
                Ui.colonne("Centre", Don::centreNom, 260)));

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        Button ajouter = new Button("Enregistrer un don");
        ajouter.getStyleClass().add("primaire");
        ajouter.setOnAction(e -> editer(null));
        Button modifier = new Button("Modifier");
        modifier.setOnAction(e -> {
            Don sel = selection();
            if (sel != null) {
                editer(sel);
            }
        });
        Button supprimer = new Button("Supprimer");
        supprimer.getStyleClass().add("danger");
        supprimer.setOnAction(e -> {
            Don sel = selection();
            if (sel != null && Ui.confirmer("Supprimer le don n° " + sel.id() + " ?")) {
                Ui.async("Suppression du don", () -> {
                    ctx.rest().supprimerDon(sel.id());
                    return null;
                }, r -> charger());
            }
        });
        Button attestation = new Button("Attestation");
        attestation.getStyleClass().add("soap");
        attestation.setOnAction(e -> {
            Don sel = selection();
            if (sel != null) {
                Ui.async("Génération de l'attestation", () -> ctx.soap().genererAttestationDon(sel.id()),
                        a -> Ui.resultat("Attestation de don", "Attestation n° " + a.getNumero(), Rapports.attestation(a)));
            }
        });

        var barre = Ui.barre(new Label("Type :"), filtreType, actualiser, new Separator(), ajouter, modifier,
                supprimer, new Separator(), attestation);
        setTop(barre);
        setCenter(Ui.encadrer(table));
        charger();
    }

    public void charger() {
        String type = "Tous".equals(filtreType.getValue()) ? null : filtreType.getValue();
        Ui.async("Chargement des dons", () -> ctx.rest().dons(null, null, type), l -> table.getItems().setAll(l));
    }

    private Don selection() {
        Don d = table.getSelectionModel().getSelectedItem();
        if (d == null) {
            Ui.avertir("Sélectionnez d'abord un don.");
        }
        return d;
    }

    /** Charge donneurs et centres (pour les listes déroulantes) puis ouvre le formulaire. */
    private void editer(Don existant) {
        Ui.async("Préparation du formulaire", () -> new Object[]{ctx.rest().donneurs(null, null), ctx.rest().centres()},
                listes -> {
                    @SuppressWarnings("unchecked") List<Donneur> donneurs = (List<Donneur>) listes[0];
                    @SuppressWarnings("unchecked") List<Centre> centres = (List<Centre>) listes[1];
                    formulaire(existant, donneurs, centres).ifPresent(d -> {
                        if (existant == null) {
                            Ui.async("Enregistrement du don", () -> ctx.rest().creerDon(d), r -> {
                                Ui.statut("Don n° " + r.id() + " enregistré pour " + r.donneurNom() + ".");
                                charger();
                            });
                        } else {
                            Ui.async("Mise à jour du don", () -> ctx.rest().modifierDon(existant.id(), d), r -> charger());
                        }
                    });
                });
    }

    private Optional<Don> formulaire(Don existant, List<Donneur> donneurs, List<Centre> centres) {
        Dialog<Don> dlg = Ui.styliser(new Dialog<>());
        dlg.setTitle(existant == null ? "Enregistrer un don" : "Modifier le don " + existant.id());
        dlg.setHeaderText("Le don sera refusé si le donneur n'est pas éligible à cette date.");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Donneur> donneur = Ui.combo(donneurs, existant == null ? null
                : donneurs.stream().filter(x -> x.id().equals(existant.donneurId())).findFirst().orElse(null));
        ComboBox<Centre> centre = Ui.combo(centres, existant == null ? (centres.isEmpty() ? null : centres.get(0))
                : centres.stream().filter(x -> x.id().equals(existant.centreId())).findFirst().orElse(null));
        DatePicker date = new DatePicker(existant == null ? LocalDate.now() : existant.dateDon());
        ComboBox<String> type = Ui.combo(Modeles.TYPES_DON, existant == null ? "SANG_TOTAL" : existant.typeDon());
        TextField volume = Ui.champ(existant == null ? "450" : String.valueOf(existant.volumeMl()), "200 à 650 ml");

        dlg.getDialogPane().setContent(Ui.formulaire("Donneur", donneur, "Centre", centre, "Date", date,
                "Type", type, "Volume (ml)", volume));
        dlg.setResultConverter(b -> b != ButtonType.OK ? null : new Don(null,
                donneur.getValue() == null ? null : donneur.getValue().id(), null, null,
                centre.getValue() == null ? null : centre.getValue().id(), null,
                date.getValue(), type.getValue(), Ui.entier(volume)));
        return dlg.showAndWait();
    }
}
