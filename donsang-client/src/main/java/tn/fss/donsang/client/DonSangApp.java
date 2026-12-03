package tn.fss.donsang.client;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Duration;
import tn.fss.donsang.client.api.RestClient;
import tn.fss.donsang.client.api.SoapClient;
import tn.fss.donsang.client.ui.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

/**
 * Fenêtre principale. Les adresses des services sont configurables :
 *   -Ddonsang.rest.url=http://localhost:8080/donsang/api
 *   -Ddonsang.soap.url=http://localhost:8081/donsang/ServiceDonSang
 * L'en-tête indique en continu si chaque service répond (vérification toutes les 5 secondes).
 */
public class DonSangApp extends Application {

    private final HttpClient sonde = HttpClient.newBuilder().connectTimeout(java.time.Duration.ofSeconds(2)).build();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        String restUrl = System.getProperty("donsang.rest.url", "http://localhost:8080/donsang/api");
        String soapUrl = System.getProperty("donsang.soap.url", "http://localhost:8081/donsang/ServiceDonSang");
        Contexte ctx = new Contexte(new RestClient(restUrl), new SoapClient(soapUrl));
        String feuille = Objects.requireNonNull(getClass().getResource("/style.css")).toExternalForm();
        Ui.setFeuilleDeStyle(feuille);

        Label statut = new Label("Prêt.");
        Ui.setBarreStatut(statut::setText);

        TableauDeBordVue tableauDeBord = new TableauDeBordVue(ctx);
        Tab ongletAccueil = onglet("Tableau de bord", tableauDeBord);
        TabPane onglets = new TabPane(
                ongletAccueil,
                onglet("Donneurs", new DonneursVue(ctx)),
                onglet("Dons", new DonsVue(ctx)),
                onglet("Demandes urgentes", new DemandesVue(ctx)),
                onglet("Stocks", new StocksVue(ctx)),
                onglet("Centres", new CentresVue(ctx)),
                onglet("Vérifications", new ServicesSoapVue(ctx)));
        // Le tableau de bord est l'écran d'accueil ; il se met à jour chaque fois qu'on y revient
        onglets.getSelectionModel().select(ongletAccueil);
        onglets.getSelectionModel().selectedItemProperty().addListener((obs, avant, apres) -> {
            if (apres == ongletAccueil) {
                tableauDeBord.charger();
            }
        });

        // ---- en-tête : logo, titre, état des deux services
        SVGPath goutte = new SVGPath();
        goutte.setContent("M12 1 C12 1 3 12.5 3 17.5 a9 9 0 0 0 18 0 C21 12.5 12 1 12 1 Z");
        goutte.setStyle("-fx-fill: #FFFFFF;");
        Label titre = new Label("DonSang");
        titre.getStyleClass().add("titre");
        Label sousTitre = new Label("Réseau de don de sang");
        sousTitre.getStyleClass().add("sous-titre");
        VBox titres = new VBox(0, titre, sousTitre);
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        Label connexion = pastille();
        HBox entete = new HBox(goutte, titres, espace, connexion);
        entete.getStyleClass().add("entete");

        HBox pied = new HBox(statut);
        pied.getStyleClass().add("pied");

        BorderPane racine = new BorderPane(onglets, entete, null, pied, null);
        Scene scene = new Scene(racine, 1280, 760);
        scene.getStylesheets().add(feuille);
        stage.setTitle("DonSang - Réseau de don de sang");
        stage.setMinWidth(640);
        stage.setMinHeight(420);
        stage.setScene(scene);
        stage.show();

        // ---- surveillance de la connexion : les deux services doivent répondre
        Runnable verifier = () -> repondent(restUrl + "/centres")
                .thenCombine(repondent(soapUrl + "?wsdl"), (a, b) -> a ? (b ? 2 : 1) : (b ? 1 : 0))
                .thenAccept(n -> Platform.runLater(() -> afficherConnexion(connexion, n)));
        verifier.run();
        Timeline t = new Timeline(new KeyFrame(Duration.seconds(5), e -> verifier.run()));
        t.setCycleCount(Timeline.INDEFINITE);
        t.play();
    }

    /** Pastille « ● Connecté » dans l'en-tête. */
    private static Label pastille() {
        Circle point = new Circle(5);
        point.getStyleClass().add("point");
        Label l = new Label("Connexion…", point);
        l.getStyleClass().add("statut-service");
        return l;
    }

    /** n = nombre de services qui répondent (0, 1 ou 2). */
    private static void afficherConnexion(Label pastille, int n) {
        Node point = pastille.getGraphic();
        point.getStyleClass().removeAll("en-ligne", "hors-ligne");
        point.getStyleClass().add(n == 2 ? "en-ligne" : "hors-ligne");
        pastille.setText(n == 2 ? "Connecté" : n == 1 ? "Connexion partielle" : "Hors connexion");
    }

    /** Requête GET asynchrone : vrai si le service répond. */
    private java.util.concurrent.CompletableFuture<Boolean> repondent(String url) {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(java.time.Duration.ofSeconds(3)).GET().build();
        return sonde.sendAsync(req, HttpResponse.BodyHandlers.discarding())
                .handle((r, ex) -> ex == null && r.statusCode() < 500);
    }

    /**
     * Chaque écran est placé dans un ScrollPane : il occupe toute la place disponible,
     * et des barres de défilement apparaissent quand la fenêtre devient plus petite que son contenu.
     */
    private static Tab onglet(String titre, Region contenu) {
        contenu.setMinHeight(520);
        contenu.setMinWidth(860);
        ScrollPane defilement = new ScrollPane(contenu);
        defilement.setFitToWidth(true);
        defilement.setFitToHeight(true);
        defilement.getStyleClass().add("defilement");
        Tab t = new Tab(titre, defilement);
        t.setClosable(false);
        return t;
    }
}
