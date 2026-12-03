package tn.fss.donsang.client.ui;

import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import tn.fss.donsang.client.api.ApiException;

import javax.xml.datatype.XMLGregorianCalendar;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;

/** Utilitaires d'interface : colonnes, appels asynchrones, affichage des erreurs, formulaires. */
public final class Ui {

    /** Les appels réseau ne doivent jamais bloquer le thread JavaFX : ils passent par ce pool. */
    private static final ExecutorService POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "appel-service");
        t.setDaemon(true);
        return t;
    });

    private static Consumer<String> barreStatut = s -> { };
    private static String feuilleDeStyle;

    private Ui() {
    }

    /** Feuille de style appliquée aussi aux boîtes de dialogue (qui ont leur propre fenêtre). */
    public static void setFeuilleDeStyle(String url) {
        feuilleDeStyle = url;
    }

    public static <D extends Dialog<?>> D styliser(D dialogue) {
        if (feuilleDeStyle != null) {
            dialogue.getDialogPane().getStylesheets().add(feuilleDeStyle);
        }
        return dialogue;
    }

    /** Place un tableau dans une marge, pour qu'il apparaisse comme une carte. */
    public static Node encadrer(Node contenu) {
        javafx.scene.layout.StackPane cadre = new javafx.scene.layout.StackPane(contenu);
        cadre.getStyleClass().add("contenu");
        return cadre;
    }

    /** Barre d'outils standard en haut de chaque écran. */
    public static javafx.scene.layout.FlowPane barre(Node... elements) {
        // FlowPane : les boutons passent à la ligne quand la fenêtre est étroite
        javafx.scene.layout.FlowPane b = new javafx.scene.layout.FlowPane(10, 10, elements);
        b.getStyleClass().add("barre");
        return b;
    }

    /**
     * Branche un champ de recherche sur un tableau : chaque mot saisi doit apparaître dans
     * au moins un attribut de la ligne (sans tenir compte des majuscules ni des accents).
     * Renvoie la liste source à remplir avec les données chargées.
     */
    public static <T> javafx.collections.ObservableList<T> recherche(TableView<T> table, TextField champ,
                                                                     Function<T, java.util.List<Object>> attributs) {
        javafx.collections.ObservableList<T> source = javafx.collections.FXCollections.observableArrayList();
        javafx.collections.transformation.FilteredList<T> filtre = new javafx.collections.transformation.FilteredList<>(source, x -> true);
        champ.textProperty().addListener((obs, avant, texte) -> filtre.setPredicate(x -> correspond(attributs.apply(x), texte)));
        javafx.collections.transformation.SortedList<T> trie = new javafx.collections.transformation.SortedList<>(filtre);
        trie.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(trie);
        champ.setPromptText("Rechercher…");
        champ.getStyleClass().add("recherche");
        champ.setPrefWidth(300);
        return source;
    }

    private static boolean correspond(java.util.List<Object> attributs, String texte) {
        if (texte == null || texte.isBlank()) {
            return true;
        }
        String contenu = normaliser(attributs.stream().filter(java.util.Objects::nonNull)
                .map(String::valueOf).collect(java.util.stream.Collectors.joining(" ")));
        for (String mot : normaliser(texte).split("\\s+")) {
            if (!mot.isEmpty() && !contenu.contains(mot)) {
                return false;
            }
        }
        return true;
    }

    private static String normaliser(String s) {
        return java.text.Normalizer.normalize(s.toLowerCase(java.util.Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }

    /** Fenêtre de résultat : un contenu structuré (bandeau, champs, listes) plutôt qu'un paragraphe. */
    public static void resultat(String titre, String entete, Node contenu) {
        Dialog<Void> d = styliser(new Dialog<>());
        d.setTitle(titre);
        d.setHeaderText(entete);
        javafx.scene.layout.VBox boite = new javafx.scene.layout.VBox(contenu);
        boite.setMinWidth(560);
        d.getDialogPane().setContent(boite);
        d.getDialogPane().getButtonTypes().add(new ButtonType("Fermer", ButtonBar.ButtonData.OK_DONE));
        d.showAndWait();
    }

    public static Button bouton(String texte, String classe, Runnable action) {
        Button b = new Button(texte);
        if (classe != null) {
            b.getStyleClass().add(classe);
        }
        b.setOnAction(e -> action.run());
        return b;
    }

    public static void setBarreStatut(Consumer<String> barre) {
        barreStatut = barre;
    }

    public static void statut(String message) {
        Platform.runLater(() -> barreStatut.accept(message));
    }

    /** Exécute {@code appel} en arrière-plan puis {@code succes} sur le thread JavaFX ; les erreurs s'affichent. */
    public static <T> void async(String enCours, Callable<T> appel, Consumer<T> succes) {
        statut(enCours + "...");
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return appel.call();
            }
        };
        task.setOnSucceeded(e -> {
            statut(enCours + " : terminé.");
            succes.accept(task.getValue());
        });
        task.setOnFailed(e -> {
            statut(enCours + " : échec.");
            erreur(task.getException());
        });
        POOL.submit(task);
    }

    public static void erreur(Throwable t) {
        Alert a = styliser(new Alert(Alert.AlertType.ERROR));
        if (t instanceof ApiException api) {
            a.setTitle("DonSang");
            a.setHeaderText(api.titre());
            StringBuilder sb = new StringBuilder(api.getMessage());
            if (!api.getDetails().isEmpty()) {
                sb.append("\n");
                api.getDetails().forEach(d -> sb.append("\n • ").append(d));
            }
            a.setContentText(sb.toString());
        } else {
            a.setTitle("DonSang");
            a.setHeaderText("Une erreur inattendue est survenue");
            a.setContentText("Réessayez. Si le problème persiste, contactez l'administrateur.");
        }
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.getDialogPane().setPrefWidth(620);
        a.showAndWait();
    }

    public static void info(String titre, String entete, String texte) {
        Alert a = styliser(new Alert(Alert.AlertType.INFORMATION));
        a.setTitle(titre);
        a.setHeaderText(entete);
        TextArea zone = new TextArea(texte);
        zone.setEditable(false);
        zone.setWrapText(true);
        zone.getStyleClass().add("resultat-soap");
        zone.setPrefRowCount(Math.min(18, texte.split("\n").length + 2));
        zone.setPrefColumnCount(60);
        a.getDialogPane().setContent(zone);
        a.showAndWait();
    }

    public static void avertir(String message) {
        Alert a = styliser(new Alert(Alert.AlertType.WARNING, message));
        a.setHeaderText(null);
        a.showAndWait();
    }

    public static boolean confirmer(String message) {
        Alert a = styliser(new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO));
        a.setHeaderText(null);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    public static <T> TableColumn<T, Object> colonne(String titre, Function<T, Object> valeur, double largeur) {
        TableColumn<T, Object> c = new TableColumn<>(titre);
        c.setCellValueFactory(cd -> new SimpleObjectProperty<>(valeur.apply(cd.getValue())));
        c.setPrefWidth(largeur);
        return c;
    }

    public static <T> TableView<T> table() {
        TableView<T> t = new TableView<>();
        t.setPlaceholder(new Label("Aucune donnée (cliquez sur Actualiser)"));
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        return t;
    }

    /** Formulaire à deux colonnes (libellé / champ). */
    public static GridPane formulaire(Object... libellesEtChamps) {
        GridPane g = new GridPane();
        g.setHgap(14);
        g.setVgap(12);
        g.setPadding(new Insets(4));
        g.setMinWidth(460);
        for (int i = 0; i < libellesEtChamps.length; i += 2) {
            Label l = new Label((String) libellesEtChamps[i]);
            Node champ = (Node) libellesEtChamps[i + 1];
            GridPane.setHgrow(champ, Priority.ALWAYS);
            if (champ instanceof Control c) {
                c.setMaxWidth(Double.MAX_VALUE);
            }
            g.addRow(i / 2, l, champ);
        }
        return g;
    }

    public static <T> ComboBox<T> combo(Iterable<T> valeurs, T defaut) {
        ComboBox<T> c = new ComboBox<>();
        valeurs.forEach(c.getItems()::add);
        c.setValue(defaut);
        return c;
    }

    public static TextField champ(String valeur, String invite) {
        TextField t = new TextField(valeur == null ? "" : valeur);
        t.setPromptText(invite);
        return t;
    }

    public static String texte(TextField t) {
        return t.getText() == null || t.getText().isBlank() ? null : t.getText().trim();
    }

    /** Lit un nombre ; renvoie null si le champ est vide ou mal saisi (la validation serveur le signalera). */
    public static Double decimal(TextField t) {
        try {
            return t.getText() == null || t.getText().isBlank() ? null : Double.valueOf(t.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer entier(TextField t) {
        Double d = decimal(t);
        return d == null ? null : d.intValue();
    }

    public static String date(XMLGregorianCalendar c) {
        return c == null ? "-" : c.toGregorianCalendar().toZonedDateTime().toLocalDate().toString();
    }
}
