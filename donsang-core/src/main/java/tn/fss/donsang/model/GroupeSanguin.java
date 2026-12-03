package tn.fss.donsang.model;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * Groupes sanguins du système ABO / Rhésus.
 * Le libellé ("O-", "AB+", ...) est la forme utilisée en base, en XML et en JSON.
 */
public enum GroupeSanguin {
    A_POS("A+"), A_NEG("A-"),
    B_POS("B+"), B_NEG("B-"),
    AB_POS("AB+"), AB_NEG("AB-"),
    O_POS("O+"), O_NEG("O-");

    private final String libelle;

    GroupeSanguin(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean isRhesusPositif() {
        return libelle.endsWith("+");
    }

    /** Partie ABO du groupe : "A", "B", "AB" ou "O". */
    public String getAbo() {
        return libelle.substring(0, libelle.length() - 1);
    }

    /**
     * Règle de compatibilité des globules rouges (sang total) :
     *  - ABO : O donne à tous ; A donne à A et AB ; B donne à B et AB ; AB donne à AB.
     *  - Rhésus : un donneur Rh- peut donner à Rh+ et Rh- ; un donneur Rh+ uniquement à Rh+.
     */
    public boolean peutDonnerA(GroupeSanguin receveur) {
        boolean aboOk = switch (getAbo()) {
            case "O" -> true;
            case "A" -> receveur.getAbo().equals("A") || receveur.getAbo().equals("AB");
            case "B" -> receveur.getAbo().equals("B") || receveur.getAbo().equals("AB");
            case "AB" -> receveur.getAbo().equals("AB");
            default -> false;
        };
        boolean rhesusOk = !isRhesusPositif() || receveur.isRhesusPositif();
        return aboOk && rhesusOk;
    }

    /** Ensemble des groupes donneurs compatibles pour ce receveur. */
    public Set<GroupeSanguin> donneursCompatibles() {
        Set<GroupeSanguin> res = EnumSet.noneOf(GroupeSanguin.class);
        for (GroupeSanguin g : values()) {
            if (g.peutDonnerA(this)) {
                res.add(g);
            }
        }
        return res;
    }

    /** Convertit "O-" (ou "O_NEG") en enum ; lève IllegalArgumentException si invalide. */
    public static GroupeSanguin fromLibelle(String valeur) {
        if (valeur == null) {
            throw new IllegalArgumentException("Groupe sanguin manquant");
        }
        String v = valeur.trim().toUpperCase();
        return Arrays.stream(values())
                .filter(g -> g.libelle.equals(v) || g.name().equals(v))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Groupe sanguin invalide : '" + valeur + "' (attendu : A+, A-, B+, B-, AB+, AB-, O+, O-)"));
    }

    @Override
    public String toString() {
        return libelle;
    }
}
