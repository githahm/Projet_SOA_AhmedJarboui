package tn.fss.donsang.soap.dto;

import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;

/** Résultat de l'opération calculerProchaineDateDon. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "prochainDon", propOrder = {"cin", "typeDon", "dateDernierDon", "prochaineDate", "joursRestants", "message"})
public class ProchainDon {

    @XmlElement(required = true)
    private String cin;

    @XmlElement(required = true)
    private TypeDon typeDon;

    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate dateDernierDon;

    /** Absente si aucun don n'est plus possible (refus définitif). */
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    @XmlSchemaType(name = "date")
    private LocalDate prochaineDate;

    private long joursRestants;

    @XmlElement(required = true)
    private String message;

    public ProchainDon() {
    }

    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public TypeDon getTypeDon() { return typeDon; }
    public void setTypeDon(TypeDon typeDon) { this.typeDon = typeDon; }
    public LocalDate getDateDernierDon() { return dateDernierDon; }
    public void setDateDernierDon(LocalDate dateDernierDon) { this.dateDernierDon = dateDernierDon; }
    public LocalDate getProchaineDate() { return prochaineDate; }
    public void setProchaineDate(LocalDate prochaineDate) { this.prochaineDate = prochaineDate; }
    public long getJoursRestants() { return joursRestants; }
    public void setJoursRestants(long joursRestants) { this.joursRestants = joursRestants; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
