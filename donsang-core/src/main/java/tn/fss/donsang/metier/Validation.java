package tn.fss.donsang.metier;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Petit utilitaire pour accumuler les erreurs de validation puis les lever en une fois. */
final class Validation {

    static final Pattern CIN = Pattern.compile("\\d{8}");
    static final Pattern TELEPHONE = Pattern.compile("[2-9]\\d{7}");

    private final List<String> erreurs = new ArrayList<>();

    Validation exiger(boolean condition, String message) {
        if (!condition) {
            erreurs.add(message);
        }
        return this;
    }

    Validation texte(String valeur, String champ, int max) {
        if (valeur == null || valeur.isBlank()) {
            erreurs.add(champ + " est obligatoire");
        } else if (valeur.trim().length() > max) {
            erreurs.add(champ + " ne doit pas dépasser " + max + " caractères");
        }
        return this;
    }

    Validation telephoneOptionnel(String valeur) {
        if (valeur != null && !valeur.isBlank() && !TELEPHONE.matcher(valeur.trim()).matches()) {
            erreurs.add("telephone doit contenir 8 chiffres et commencer par 2 à 9");
        }
        return this;
    }

    void verifier() {
        if (!erreurs.isEmpty()) {
            throw new DonSangException.DonneesInvalides(erreurs);
        }
    }

    static String nettoyer(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }
}
