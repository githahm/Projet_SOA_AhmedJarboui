package tn.fss.donsang.client.api;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.WebServiceException;
import tn.fss.donsang.client.soap.*;

import java.util.List;

/**
 * Client SOAP : utilise le PROXY (stub) généré par wsimport à partir du WSDL.
 * Le proxy transforme chaque appel de méthode Java en message SOAP, l'envoie au service,
 * puis reconvertit la réponse XML en objets Java (JAXB). Le client ne voit jamais le XML.
 */
public class SoapClient {

    private final String endpoint;
    private ServiceDonSang port;

    public SoapClient(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getEndpoint() {
        return endpoint;
    }

    /** Création paresseuse du proxy ; le WSDL est lu depuis le jar, l'adresse du service est configurable. */
    private synchronized ServiceDonSang port() {
        if (port == null) {
            ServiceDonSang p = new ServiceDonSangService().getServiceDonSangPort();
            BindingProvider bp = (BindingProvider) p;
            bp.getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endpoint);
            bp.getRequestContext().put("com.sun.xml.ws.connect.timeout", 5000);
            bp.getRequestContext().put("com.sun.xml.ws.request.timeout", 15000);
            port = p;
        }
        return port;
    }

    public Eligibilite verifierEligibilite(String cin, String typeDon) {
        return appel(() -> port().verifierEligibilite(cin, type(typeDon)));
    }

    public Compatibilite verifierCompatibilite(String groupeDonneur, String groupeReceveur) {
        return appel(() -> port().verifierCompatibilite(groupeDonneur, groupeReceveur));
    }

    public List<DonneurInfo> trouverDonneursCompatibles(String groupeReceveur, String ville) {
        return appel(() -> port().trouverDonneursCompatibles(groupeReceveur, ville));
    }

    public ProchainDon calculerProchaineDateDon(String cin, String typeDon) {
        return appel(() -> port().calculerProchaineDateDon(cin, type(typeDon)));
    }

    public AttestationDon genererAttestationDon(long idDon) {
        return appel(() -> port().genererAttestationDon(idDon));
    }

    // ------------------------------------------------------------------ utilitaires

    @FunctionalInterface
    private interface AppelSoap<T> {
        T executer() throws DonSangFault;
    }

    /** Convertit le SOAP Fault déclaré (DonSangFault) et les erreurs de transport en ApiException. */
    private <T> T appel(AppelSoap<T> appel) {
        try {
            return appel.executer();
        } catch (DonSangFault f) {
            FaultInfo info = f.getFaultInfo();
            String code = info != null ? info.getCode() : "FAULT";
            String message = info != null ? info.getMessage() : f.getMessage();
            return lever("Fault " + code, message, info != null ? info.getDetail() : null);
        } catch (WebServiceException e) {
            return lever("injoignable", "Le service de vérification ne répond pas.\nVérifiez votre connexion ou réessayez dans un instant.", null);
        }
    }

    private static <T> T lever(String code, String message, List<String> details) {
        throw new ApiException("SOAP", code, message, details);
    }

    private static TypeDon type(String t) {
        return t == null || t.isBlank() ? TypeDon.SANG_TOTAL : TypeDon.fromValue(t);
    }
}
