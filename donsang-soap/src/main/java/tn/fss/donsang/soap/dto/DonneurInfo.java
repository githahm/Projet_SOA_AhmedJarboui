package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.*;

/**
 * Vue d'un donneur exposée par SOAP : seulement ce dont un hôpital a besoin pour le contacter
 * (pas de date de naissance ni de poids : principe de minimisation des données).
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "donneurInfo", propOrder = {"cin", "nom", "prenom", "groupeSanguin", "ville", "telephone"})
public class DonneurInfo {

    @XmlAttribute(required = true)
    private long id;

    @XmlElement(required = true)
    private String cin;

    @XmlElement(required = true)
    private String nom;

    @XmlElement(required = true)
    private String prenom;

    @XmlElement(required = true)
    private String groupeSanguin;

    @XmlElement(required = true)
    private String ville;

    private String telephone;

    public DonneurInfo() {
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
}
