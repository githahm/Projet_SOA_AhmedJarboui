package tn.fss.donsang.soap.service;

import jakarta.xml.ws.WebFault;
import tn.fss.donsang.soap.dto.FaultInfo;

/**
 * Exception métier déclarée dans le WSDL (élément <wsdl:fault>).
 * JAX-WS la transforme en SOAP Fault dont le <detail> contient un FaultInfo sérialisé par JAXB.
 */
@WebFault(name = "DonSangFault", targetNamespace = IServiceDonSang.NS)
public class DonSangFault extends Exception {

    private final FaultInfo faultInfo;

    public DonSangFault(String message, FaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public DonSangFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    /** Méthode exigée par JAX-WS pour récupérer le bean de détail. */
    public FaultInfo getFaultInfo() {
        return faultInfo;
    }
}
