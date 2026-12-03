package tn.fss.donsang.model;

/** Petites énumérations du domaine, regroupées pour la lisibilité. */
public final class Enums {

    private Enums() {
    }

    public enum Sexe { M, F }

    /**
     * Type de don, avec le délai minimal (en jours) avant un nouveau don du même type
     * et la durée de conservation (en jours) du produit sanguin obtenu.
     */
    public enum TypeDon {
        SANG_TOTAL(56, 42),
        PLASMA(14, 365),
        PLAQUETTES(28, 5);

        private final int delaiMinJours;
        private final int conservationJours;

        TypeDon(int delaiMinJours, int conservationJours) {
            this.delaiMinJours = delaiMinJours;
            this.conservationJours = conservationJours;
        }

        public int getDelaiMinJours() {
            return delaiMinJours;
        }

        public int getConservationJours() {
            return conservationJours;
        }
    }

    public enum NiveauUrgence { CRITIQUE, HAUTE, NORMALE }

    public enum StatutDemande { OUVERTE, SATISFAITE, ANNULEE }
}
