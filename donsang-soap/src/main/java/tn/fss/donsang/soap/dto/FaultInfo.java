package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/** Détail structuré transporté dans l'élément <detail> du SOAP Fault. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "faultInfo", propOrder = {"code", "message", "details"})
public class FaultInfo {

    /** INTROUVABLE, DONNEES_INVALIDES, CONFLIT ou ERREUR_TECHNIQUE. */
    @XmlElement(required = true)
    private String code;

    @XmlElement(required = true)
    private String message;

    @XmlElement(name = "detail")
    private List<String> details = new ArrayList<>();

    public FaultInfo() {
    }

    public FaultInfo(String code, String message, List<String> details) {
        this.code = code;
        this.message = message;
        this.details = details == null ? new ArrayList<>() : new ArrayList<>(details);
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<String> getDetails() { return details; }
    public void setDetails(List<String> details) { this.details = details; }
}
