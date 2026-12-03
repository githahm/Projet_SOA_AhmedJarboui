package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;

/** Attestation officielle d'un don, produite par genererAttestationDon. */
@XmlRootElement(name = "attestationDon")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "attestationDon", propOrder = {"numero", "donneur", "cin", "groupeSanguin", "centre", "villeCentre",
        "dateDon", "typeDon", "volumeMl", "dateEmission", "message"})
public class AttestationDon {

    /** Numéro unique de l'attestation, ex. ATT-2026-000012. */
    @XmlAttribute(required = true)
    private String numero;

    @XmlElement(required = true)
    private String donneur;

    @XmlElement(required = true)
    private String cin;

    @XmlElement(required = true)
    private String groupeSanguin;

    @XmlElement(required = true)
    private String centre;

    @XmlElement(required = true)
    private String villeCentre;

    @XmlElement(required = true)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateDon;

    @XmlElement(required = true)
    private TypeDon typeDon;

    private int volumeMl;

    @XmlElement(required = true)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateEmission;

    @XmlElement(required = true)
    private String message;

    public AttestationDon() {
    }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getDonneur() { return donneur; }
    public void setDonneur(String donneur) { this.donneur = donneur; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }
    public String getCentre() { return centre; }
    public void setCentre(String centre) { this.centre = centre; }
    public String getVilleCentre() { return villeCentre; }
    public void setVilleCentre(String villeCentre) { this.villeCentre = villeCentre; }
    public LocalDate getDateDon() { return dateDon; }
    public void setDateDon(LocalDate dateDon) { this.dateDon = dateDon; }
    public TypeDon getTypeDon() { return typeDon; }
    public void setTypeDon(TypeDon typeDon) { this.typeDon = typeDon; }
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
