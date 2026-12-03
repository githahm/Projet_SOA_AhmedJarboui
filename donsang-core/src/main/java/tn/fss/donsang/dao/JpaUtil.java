package tn.fss.donsang.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

/**
 * Point d'accès unique à JPA : crée l'EntityManagerFactory une seule fois
 * et exécute chaque opération métier dans une transaction.
 */
public final class JpaUtil {

    private static EntityManagerFactory emf;

    private JpaUtil() {
    }

    public static synchronized EntityManagerFactory getEmf() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("donsangPU", lireConfiguration());
        }
        return emf;
    }

    /** Exécute {@code travail} dans une transaction ; rollback en cas d'exception. */
    public static <T> T executer(Function<EntityManager, T> travail) {
        EntityManager em = getEmf().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultat = travail.apply(em);
            tx.commit();
            return resultat;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** Exécute "SELECT 1" pour vérifier que la base est joignable avec les identifiants configurés. */
    public static void verifierConnexion() {
        executer(em -> em.createNativeQuery("SELECT 1").getSingleResult());
    }

    public static synchronized void fermer() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }

    /** Ordre de priorité : propriété système > variable d'environnement > db.properties. */
    private static Map<String, String> lireConfiguration() {
        Properties fichier = new Properties();
        try (InputStream in = JpaUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                fichier.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de db.properties impossible", e);
        }
        Map<String, String> config = new HashMap<>();
        config.put("jakarta.persistence.jdbc.url", valeur("donsang.db.url", "DONSANG_DB_URL", fichier));
        config.put("jakarta.persistence.jdbc.user", valeur("donsang.db.user", "DONSANG_DB_USER", fichier));
        config.put("jakarta.persistence.jdbc.password", valeur("donsang.db.password", "DONSANG_DB_PASSWORD", fichier));
        return config;
    }

    private static String valeur(String cle, String env, Properties fichier) {
        String v = System.getProperty(cle);
        if (v == null) {
            v = System.getenv(env);
        }
        if (v == null) {
            v = fichier.getProperty(cle, "");
        }
        return v;
    }
}
