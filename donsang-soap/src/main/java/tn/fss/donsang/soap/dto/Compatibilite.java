package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/** Résultat de l'opération verifierCompatibilite. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "compatibilite", propOrder = {"groupeDonneur", "groupeReceveur", "compatible", "explication",
        "groupesDonneursAcceptes"})
public class Compatibilite {

    @XmlElement(required = true)
    private String groupeDonneur;

    @XmlElement(required = true)
    private String groupeReceveur;

    private boolean compatible;

    @XmlElement(required = true)
    private String explication;

    @XmlElementWrapper(name = "groupesDonneursAcceptes")
    @XmlElement(name = "groupe")
    private List<String> groupesDonneursAcceptes = new ArrayList<>();

    public Compatibilite() {
    }

    public String getGroupeDonneur() { return groupeDonneur; }
    public void setGroupeDonneur(String groupeDonneur) { this.groupeDonneur = groupeDonneur; }
    public String getGroupeReceveur() { return groupeReceveur; }
    public void setGroupeReceveur(String groupeReceveur) { this.groupeReceveur = groupeReceveur; }
    public boolean isCompatible() { return compatible; }
    public void setCompatible(boolean compatible) { this.compatible = compatible; }
    public String getExplication() { return explication; }
    public void setExplication(String explication) { this.explication = explication; }
    public List<String> getGroupesDonneursAcceptes() { return groupesDonneursAcceptes; }
    public void setGroupesDonneursAcceptes(List<String> groupesDonneursAcceptes) { this.groupesDonneursAcceptes = groupesDonneursAcceptes; }
}
