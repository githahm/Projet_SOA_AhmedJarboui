package tn.fss.donsang.xml;

import java.net.URL;
import java.util.List;

/**
 * Partie A1 : démonstration XML / XSD / XPath.
 *  1. validation du document valide puis d'un document volontairement invalide ;
 *  2. une série de requêtes XPath sur le réseau de don de sang.
 */
public class MainXml {

    public static void main(String[] args) throws Exception {
        URL xsd = ressource("reseau-don-sang.xsd");
        URL xml = ressource("reseau-don-sang.xml");
        URL xmlInvalide = ressource("reseau-don-sang-invalide.xml");

        titre("1. Validation XML / XSD");
        ValidateurXsd validateur = new ValidateurXsd(xsd);
        afficherValidation("reseau-don-sang.xml", validateur.valider(xml));
        afficherValidation("reseau-don-sang-invalide.xml", validateur.valider(xmlInvalide));

        titre("2. Requêtes XPath");
        RequetesXPath q = new RequetesXPath(xml);

        liste("Q1 - Noms de tous les centres de collecte",
                q.noeuds("/reseauDonSang/centres/centre/nom"));

        // XPath 1.0 (JAXP) ne permet pas concat() sur un ensemble de nœuds : on combine prénoms et noms en Java
        liste("Q2 - Donneurs universels (groupe O-)", combiner(q,
                "//donneur[groupeSanguin='O-']/prenom", "//donneur[groupeSanguin='O-']/nom"));

        liste("Q3 - Donneurs de Sfax pesant au moins 60 kg (nom)",
                q.noeuds("//donneur[ville='Sfax' and poids >= 60]/nom"));

        liste("Q4 - Donneurs inactifs (attribut actif='false')",
                q.noeuds("//donneur[@actif='false']/nom"));

        System.out.println("Q5 - Nombre de dons de sang total : "
                + (int) q.nombre("count(//don[type='SANG_TOTAL'])"));

        System.out.println("Q6 - Volume total collecté (ml) : "
                + (int) q.nombre("sum(//don/volumeMl)"));

        System.out.println("Q7 - Volume collecté au centre C1 (ml) : "
                + (int) q.nombre("sum(//don[@centre='C1']/volumeMl)"));

        liste("Q8 - Dates des dons de Amine Trabelsi (jointure par @donneur = @id)",
                q.noeuds("//don[@donneur = //donneur[prenom='Amine' and nom='Trabelsi']/@id]/date"));

        liste("Q9 - Hôpitaux ayant une demande CRITIQUE encore ouverte",
                q.noeuds("//demande[@niveau='CRITIQUE' and not(@statut='SATISFAITE' or @statut='ANNULEE')]/hopital"));

        liste("Q10 - Donneurs n'ayant jamais donné",
                q.noeuds("//donneur[not(@id = //don/@donneur)]/nom"));

        System.out.println("Q11 - Centre du dernier don listé : "
                + q.texte("//centre[@id = //don[last()]/@centre]/nom"));

        liste("Q12 - Donneurs compatibles pour un receveur A+ (O-, O+, A-, A+)",
                q.noeuds("//donneur[groupeSanguin='O-' or groupeSanguin='O+' or groupeSanguin='A-' or groupeSanguin='A+']/nom"));
    }

    private static List<String> combiner(RequetesXPath q, String exprPrenoms, String exprNoms) throws Exception {
        List<String> prenoms = q.noeuds(exprPrenoms);
        List<String> noms = q.noeuds(exprNoms);
        return java.util.stream.IntStream.range(0, prenoms.size())
                .mapToObj(i -> prenoms.get(i) + " " + noms.get(i)).toList();
    }

    private static URL ressource(String nom) {
        URL url = MainXml.class.getClassLoader().getResource(nom);
        if (url == null) {
            throw new IllegalStateException("Ressource introuvable : " + nom);
        }
        return url;
    }

    private static void afficherValidation(String fichier, List<String> erreurs) {
        if (erreurs.isEmpty()) {
            System.out.println("[OK] " + fichier + " est VALIDE par rapport au schéma.");
        } else {
            System.out.println("[KO] " + fichier + " est INVALIDE (" + erreurs.size() + " erreur(s)) :");
            erreurs.forEach(e -> System.out.println("    " + e));
        }
    }

    private static void titre(String t) {
        System.out.println();
        System.out.println("=== " + t + " ===");
    }

    private static void liste(String titre, List<String> valeurs) {
        System.out.println(titre + " : " + valeurs);
    }
}
