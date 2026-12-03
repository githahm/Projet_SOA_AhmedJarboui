package tn.fss.donsang.client;

/**
 * Point d'entrée. Une classe qui n'hérite pas de javafx.application.Application permet de lancer
 * l'interface depuis IntelliJ ou un jar sans configurer le module-path JavaFX.
 */
public class Lanceur {

    public static void main(String[] args) {
        DonSangApp.main(args);
    }
}
