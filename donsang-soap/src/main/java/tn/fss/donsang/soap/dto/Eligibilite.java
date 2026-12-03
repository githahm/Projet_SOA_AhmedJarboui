package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Résultat de l'opération verifierEligibilite, converti en XML par JAXB. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "eligibilite", propOrder = {"cin", "nomComplet", "groupeSanguin", "typeDon", "dateEvaluee",
        "eligible", "motifs", "prochaineDatePossible"})
public class Eligibilite {

    @XmlElement(required = true)
    private String cin;

    @XmlElement(required = true)
    private String nomComplet;

    @XmlElement(required = true)
    private String groupeSanguin;

    @XmlElement(required = true)
    private TypeDon typeDon;

    @XmlElement(required = true)
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateEvaluee;

    private boolean eligible;

    /** Raisons du refus : une balise <motif> par raison. */
    @XmlElementWrapper(name = "motifs")
    @XmlElement(name = "motif")
    private List<String> motifs = new ArrayList<>();

    /** Absente si le refus est définitif (âge maximal, poids insuffisant). */
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate prochaineDatePossible;

    public Eligibilite() {
    }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getNomComplet() { return nomComplet; }
    public void setNomComplet(String nomComplet) { this.nomComplet = nomComplet; }
    public String getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(String groupeSanguin) { this.groupeSanguin = groupeSanguin; }
    public TypeDon getTypeDon() { return typeDon; }
    public void setTypeDon(TypeDon typeDon) { this.typeDon = typeDon; }
    public LocalDate getDateEvaluee() { return dateEvaluee; }
    public void setDateEvaluee(LocalDate dateEvaluee) { this.dateEvaluee = dateEvaluee; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public List<String> getMotifs() { return motifs; }
    public void setMotifs(List<String> motifs) { this.motifs = motifs; }
    public LocalDate getProchaineDatePossible() { return prochaineDatePossible; }
    public void setProchaineDatePossible(LocalDate prochaineDatePossible) { this.prochaineDatePossible = prochaineDatePossible; }
}
