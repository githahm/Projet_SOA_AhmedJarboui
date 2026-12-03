package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import tn.fss.donsang.client.model.Modeles;
import tn.fss.donsang.client.model.Modeles.Donneur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Écran Donneurs : CRUD via REST + vérification d'éligibilité via SOAP. */
public class DonneursVue extends BorderPane {

    private final Contexte ctx;
    private final TableView<Donneur> table = Ui.table();
    private final ComboBox<String> filtreGroupe;
    private final TextField recherche = new TextField();
    private final javafx.collections.ObservableList<Donneur> donnees;

    public DonneursVue(Contexte ctx) {
        this.ctx = ctx;
        List<String> groupes = new ArrayList<>(List.of("Tous"));
        groupes.addAll(Modeles.GROUPES);
        filtreGroupe = Ui.combo(groupes, "Tous");

        table.getColumns().addAll(List.of(
                Ui.colonne("ID", Donneur::id, 45),
                Ui.colonne("CIN", Donneur::cin, 90),
                Ui.colonne("Nom", Donneur::nom, 110),
                Ui.colonne("Prénom", Donneur::prenom, 110),
                Ui.colonne("Âge", Donneur::age, 50),
                Ui.colonne("Sexe", Donneur::sexe, 50),
                Ui.colonne("Groupe", Donneur::groupeSanguin, 65),
                Ui.colonne("Poids (kg)", Donneur::poids, 80),
                Ui.colonne("Téléphone", Donneur::telephone, 95),
                Ui.colonne("Ville", Donneur::ville, 100)));
        // Recherche sur tous les attributs du donneur
        donnees = Ui.recherche(table, recherche, d -> java.util.Arrays.asList(d.id(), d.cin(), d.nom(), d.prenom(),
                d.age() == null ? "" : d.age() + " ans", d.sexe(), d.groupeSanguin(), d.telephone(), d.ville()));
        recherche.setPromptText("Rechercher : CIN, nom, prénom, groupe, ville, téléphone…");
        table.setPlaceholder(new Label("Aucun donneur ne correspond"));
        table.setRowFactory(tv -> {
            TableRow<Donneur> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    modifier();
                }
            });
            return row;
        });

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        Button ajouter = new Button("Ajouter");
        ajouter.getStyleClass().add("primaire");
        ajouter.setOnAction(e -> ajouter());
        Button modifier = new Button("Modifier");
        modifier.setOnAction(e -> modifier());
        Button supprimer = new Button("Supprimer");
        supprimer.getStyleClass().add("danger");
        supprimer.setOnAction(e -> supprimer());
        Button historique = new Button("Historique des dons");
        historique.setOnAction(e -> historique());
        Button eligibilite = new Button("Vérifier l'éligibilité");
        eligibilite.getStyleClass().add("soap");
        eligibilite.setOnAction(e -> eligibilite());

        filtreGroupe.setOnAction(e -> charger());
        var barre = Ui.barre(recherche, new Label("Groupe :"), filtreGroupe, actualiser,
                new Separator(), ajouter, modifier, supprimer, new Separator(), historique, eligibilite);
        setTop(barre);
        setCenter(Ui.encadrer(table));
        charger();
    }

    public void charger() {
        String groupe = "Tous".equals(filtreGroupe.getValue()) ? null : filtreGroupe.getValue();
        Ui.async("Chargement des donneurs", () -> ctx.rest().donneurs(groupe, null),
                l -> donnees.setAll(l));
    }

    private Donneur selection() {
        Donneur d = table.getSelectionModel().getSelectedItem();
        if (d == null) {
            Ui.avertir("Sélectionnez d'abord un donneur dans le tableau.");
        }
        return d;
    }

    private void ajouter() {
        formulaire(null).ifPresent(d -> Ui.async("Enregistrement du donneur", () -> ctx.rest().creerDonneur(d), cree -> {
            Ui.statut("Donneur " + cree.prenom() + " " + cree.nom() + " enregistré.");
            charger();
        }));
    }

    private void modifier() {
        Donneur sel = selection();
        if (sel == null) {
            return;
        }
        formulaire(sel).ifPresent(d -> Ui.async("Mise à jour du donneur", () -> ctx.rest().modifierDonneur(sel.id(), d),
                m -> charger()));
    }

    private void supprimer() {
        Donneur sel = selection();
        if (sel != null && Ui.confirmer("Supprimer le donneur " + sel + " ?")) {
            Ui.async("Suppression du donneur", () -> {
                ctx.rest().supprimerDonneur(sel.id());
                return null;
            }, r -> charger());
        }
    }

    private void historique() {
        Donneur sel = selection();
        if (sel == null) {
            return;
        }
        Ui.async("Chargement de l'historique", () -> ctx.rest().dons(sel.id(), null, null), dons -> {
            String texte = dons.isEmpty() ? "Aucun don enregistré." : dons.stream()
                    .map(d -> String.format("%s   %-11s %4d ml   %s", d.dateDon(), d.typeDon(), d.volumeMl(), d.centreNom()))
                    .collect(Collectors.joining("\n"));
            Ui.info("Historique", sel.toString(), dons.size() + " don(s)\n\n" + texte);
        });
    }

    private void eligibilite() {
        Donneur sel = selection();
        if (sel == null) {
            return;
        }
        ChoiceDialog<String> choix = Ui.styliser(new ChoiceDialog<>("SANG_TOTAL", Modeles.TYPES_DON));
        choix.setTitle("Éligibilité");
        choix.setHeaderText("Type de don à évaluer pour " + sel.prenom() + " " + sel.nom());
        choix.showAndWait().ifPresent(type -> Ui.async("Vérification de l'éligibilité",
                () -> ctx.soap().verifierEligibilite(sel.cin(), type),
                r -> Ui.resultat("Éligibilité", sel.prenom() + " " + sel.nom(), Rapports.eligibilite(r))));
    }

    /** Formulaire de création (existant == null) ou de modification. */
    private Optional<Donneur> formulaire(Donneur existant) {
        Dialog<Donneur> dlg = Ui.styliser(new Dialog<>());
        dlg.setTitle(existant == null ? "Nouveau donneur" : "Modifier le donneur " + existant.id());
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField cin = Ui.champ(existant == null ? null : existant.cin(), "8 chiffres");
        TextField nom = Ui.champ(existant == null ? null : existant.nom(), "");
        TextField prenom = Ui.champ(existant == null ? null : existant.prenom(), "");
        DatePicker naissance = new DatePicker(existant == null ? LocalDate.of(2000, 1, 1) : existant.dateNaissance());
        ComboBox<String> sexe = Ui.combo(List.of("M", "F"), existant == null ? "M" : existant.sexe());
        ComboBox<String> groupe = Ui.combo(Modeles.GROUPES, existant == null ? "O+" : existant.groupeSanguin());
        TextField poids = Ui.champ(existant == null ? null : String.valueOf(existant.poids()), "kg");
        TextField tel = Ui.champ(existant == null ? null : existant.telephone(), "8 chiffres (optionnel)");
        TextField ville = Ui.champ(existant == null ? "Sfax" : existant.ville(), "");

        dlg.getDialogPane().setContent(Ui.formulaire(
                "CIN", cin, "Nom", nom, "Prénom", prenom, "Date de naissance", naissance, "Sexe", sexe,
                "Groupe sanguin", groupe, "Poids", poids, "Téléphone", tel, "Ville", ville));
        dlg.setResultConverter(b -> b != ButtonType.OK ? null : new Donneur(null, Ui.texte(cin), Ui.texte(nom),
                Ui.texte(prenom), naissance.getValue(), sexe.getValue(), groupe.getValue(), Ui.decimal(poids),
                Ui.texte(tel), Ui.texte(ville), null));
        return dlg.showAndWait();
    }
}
