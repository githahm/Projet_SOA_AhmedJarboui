package tn.fss.donsang.model;

import jakarta.persistence.*;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;

@Entity
@Table(name = "don")
public class Don {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "donneur_id", nullable = false)
    private Donneur donneur;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "centre_id", nullable = false)
    private CentreCollecte centre;

    @Column(name = "date_don", nullable = false)
    private LocalDate dateDon;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_don", nullable = false, length = 15)
    private TypeDon typeDon;

    @Column(name = "volume_ml", nullable = false)
    private int volumeMl;

    public Don() {
    }

    /** Un produit sanguin reste utilisable pendant sa durée de conservation. */
    public boolean isEncoreConservable(LocalDate aujourdHui) {
        return !dateDon.plusDays(typeDon.getConservationJours()).isBefore(aujourdHui);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Donneur getDonneur() { return donneur; }
    public void setDonneur(Donneur donneur) { this.donneur = donneur; }
    public CentreCollecte getCentre() { return centre; }
    public void setCentre(CentreCollecte centre) { this.centre = centre; }
    public LocalDate getDateDon() { return dateDon; }
    public void setDateDon(LocalDate dateDon) { this.dateDon = dateDon; }
    public TypeDon getTypeDon() { return typeDon; }
    public void setTypeDon(TypeDon typeDon) { this.typeDon = typeDon; }
    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
}
