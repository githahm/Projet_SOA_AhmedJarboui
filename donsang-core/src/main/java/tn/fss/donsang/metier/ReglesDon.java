package tn.fss.donsang.metier;

/**
 * Règles médicales du don de sang, centralisées pour pouvoir être ajustées facilement.
 * Valeurs indicatives inspirées des recommandations usuelles (à vérifier auprès du CNTS).
 * Les délais minimaux entre deux dons et la conservation sont définis dans Enums.TypeDon.
 */
public final class ReglesDon {

    public static final int AGE_MIN = 18;
    public static final int AGE_MAX = 65;
    public static final double POIDS_MIN_KG = 50.0;

    /** Nombre maximal de dons de sang total sur 12 mois glissants. */
    public static final int MAX_SANG_TOTAL_PAR_AN_HOMME = 6;
    public static final int MAX_SANG_TOTAL_PAR_AN_FEMME = 4;

    /** Volume prélevé autorisé (ml). */
    public static final int VOLUME_MIN_ML = 200;
    public static final int VOLUME_MAX_ML = 650;

    /** En dessous de ce nombre de poches disponibles, le stock d'un groupe est jugé critique. */
    public static final int SEUIL_STOCK_CRITIQUE = 3;

    private ReglesDon() {
    }
}
