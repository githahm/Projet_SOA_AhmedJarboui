package tn.fss.donsang.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.donsang.model.Enums.TypeDon;
import tn.fss.donsang.soap.dto.AttestationDon;
import tn.fss.donsang.soap.dto.Compatibilite;
import tn.fss.donsang.soap.dto.DonneurInfo;
import tn.fss.donsang.soap.dto.Eligibilite;
import tn.fss.donsang.soap.dto.ProchainDon;

import java.util.List;

/**
 * Contrat du service SOAP (Service Endpoint Interface).
 * Le WSDL est généré à partir de cette interface : chaque @WebMethod devient une <wsdl:operation>,
 * chaque @WebParam un élément du message d'entrée, chaque type de retour un type XSD via JAXB.
 *
 * Le service expose les RÈGLES MÉTIER du don de sang (éligibilité, compatibilité, attestation),
 * tandis que la gestion des données (CRUD) est assurée par l'API REST.
 */
@WebService(name = "ServiceDonSang", targetNamespace = IServiceDonSang.NS)
public interface IServiceDonSang {

    String NS = "http://soap.donsang.fss.tn/";

    @WebMethod(operationName = "verifierEligibilite")
    @WebResult(name = "eligibilite")
    Eligibilite verifierEligibilite(
            @WebParam(name = "cin") String cin,
            @WebParam(name = "typeDon") TypeDon typeDon) throws DonSangFault;

    @WebMethod(operationName = "verifierCompatibilite")
    @WebResult(name = "compatibilite")
    Compatibilite verifierCompatibilite(
            @WebParam(name = "groupeDonneur") String groupeDonneur,
            @WebParam(name = "groupeReceveur") String groupeReceveur) throws DonSangFault;

    @WebMethod(operationName = "trouverDonneursCompatibles")
    @WebResult(name = "donneur")
    List<DonneurInfo> trouverDonneursCompatibles(
            @WebParam(name = "groupeReceveur") String groupeReceveur,
            @WebParam(name = "ville") String ville) throws DonSangFault;

    @WebMethod(operationName = "calculerProchaineDateDon")
    @WebResult(name = "prochainDon")
    ProchainDon calculerProchaineDateDon(
            @WebParam(name = "cin") String cin,
            @WebParam(name = "typeDon") TypeDon typeDon) throws DonSangFault;

    @WebMethod(operationName = "genererAttestationDon")
    @WebResult(name = "attestation")
    AttestationDon genererAttestationDon(
            @WebParam(name = "idDon") long idDon) throws DonSangFault;
}
