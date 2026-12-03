package tn.fss.donsang.soap.serveur;

import jakarta.xml.ws.Endpoint;
import tn.fss.donsang.dao.JpaUtil;
import tn.fss.donsang.soap.service.ServiceDonSang;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Publication du service SOAP avec Endpoint.publish (serveur HTTP intégré au JDK).
 * Une fois lancé :
 *   - contrat WSDL : http://localhost:8081/donsang/ServiceDonSang?wsdl
 *   - XSD généré   : http://localhost:8081/donsang/ServiceDonSang?xsd=1
 */
public class ServeurJWS {

    public static void main(String[] args) {
        String url = args.length > 0 ? args[0] : "http://localhost:8081/donsang/ServiceDonSang";

        // Initialise JPA dès le démarrage pour signaler tout de suite un problème de connexion MySQL.
        // En cas d'échec, le service est quand même publié (WSDL consultable) et chaque appel
        // renverra un SOAP Fault ERREUR_TECHNIQUE jusqu'à ce que la base soit accessible.
        System.out.println("Connexion à la base de données...");
        try {
            JpaUtil.verifierConnexion();
            System.out.println("Base de données OK.");
        } catch (RuntimeException e) {
            System.err.println("ATTENTION : base de données inaccessible (" + e.getMessage() + ")");
            System.err.println("Vérifiez donsang-core/src/main/resources/db.properties et le script database/donsang.sql");
        }

        // Les requêtes sont traitées par un pool de threads qui héritent du classloader de l'application
        // (nécessaire quand le serveur est lancé via "mvn exec:java").
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        ExecutorService pool = Executors.newFixedThreadPool(8, r -> {
            Thread t = new Thread(r, "soap-worker");
            t.setContextClassLoader(cl);
            return t;
        });

        Endpoint endpoint = Endpoint.create(new ServiceDonSang());
        endpoint.setExecutor(pool);
        endpoint.publish(url);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            endpoint.stop();
            pool.shutdown();
            JpaUtil.fermer();
        }));

        System.out.println("Service SOAP DonSang publié : " + endpoint.isPublished());
        System.out.println("  Endpoint : " + url);
        System.out.println("  WSDL     : " + url + "?wsdl");
        System.out.println("  XSD      : " + url + "?xsd=1");
        System.out.println("Ctrl+C pour arrêter.");
    }
}
