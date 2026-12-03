package tn.fss.donsang.client.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import tn.fss.donsang.client.model.Modeles.Stock;

import java.util.List;

/** Écran Stocks : GET /stocks, lignes colorées selon le niveau (CRITIQUE / BAS / OK). */
public class StocksVue extends BorderPane {

    private final Contexte ctx;
    private final TableView<Stock> table = Ui.table();

    public StocksVue(Contexte ctx) {
        this.ctx = ctx;
        table.getColumns().addAll(List.of(
                Ui.colonne("Groupe", Stock::groupe, 70),
                Ui.colonne("Poches sang total (≤ 42 j)", Stock::pochesSangTotal, 170),
                Ui.colonne("Plasma (≤ 1 an)", Stock::pochesPlasma, 120),
                Ui.colonne("Plaquettes (≤ 5 j)", Stock::pochesPlaquettes, 130),
                Ui.colonne("Besoins ouverts", Stock::besoinsOuverts, 120),
                Ui.colonne("Niveau", Stock::niveau, 90)));
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Stock s, boolean vide) {
                super.updateItem(s, vide);
                getStyleClass().removeAll("ligne-critique", "ligne-bas", "ligne-ok");
                if (!vide && s != null) {
                    getStyleClass().add(switch (s.niveau()) {
                        case "CRITIQUE" -> "ligne-critique";
                        case "BAS" -> "ligne-bas";
                        default -> "ligne-ok";
                    });
                }
            }
        });

        Button actualiser = new Button("Actualiser");
        actualiser.setOnAction(e -> charger());
        Label aide = new Label("Stock calculé à partir des dons encore conservables, comparé aux demandes ouvertes.");
        var barre = Ui.barre(actualiser, aide);
        setTop(barre);
        setCenter(Ui.encadrer(table));
        charger();
    }

    public void charger() {
        Ui.async("Calcul des stocks", ctx.rest()::stocks, l -> table.getItems().setAll(l));
    }
}
