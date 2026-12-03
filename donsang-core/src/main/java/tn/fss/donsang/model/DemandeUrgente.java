package tn.fss.donsang.model;

import jakarta.persistence.*;
import tn.fss.donsang.model.Enums.NiveauUrgence;
import tn.fss.donsang.model.Enums.StatutDemande;

import java.time.LocalDate;

@Entity
@Table(name = "demande_urgente")
public class DemandeUrgente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String hopital;

    @Column(nullable = false, length = 50)
    private String ville;

    @Column(name = "groupe_sanguin", nullable = false, length = 3)
    private GroupeSanguin groupeSanguin;

    @Column(name = "nb_poches", nullable = false)
    private int nbPoches;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private NiveauUrgence niveau;

    @Column(name = "date_demande", nullable = false)
    private LocalDate dateDemande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatutDemande statut = StatutDemande.OUVERTE;

    public DemandeUrgente() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getHopital() { return hopital; }
    public void setHopital(String hopital) { this.hopital = hopital; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public GroupeSanguin getGroupeSanguin() { return groupeSanguin; }
    public void setGroupeSanguin(GroupeSanguin groupeSanguin) { this.groupeSanguin = groupeSanguin; }
    public int getNbPoches() { return nbPoches; }
    public void setNbPoches(int nbPoches) { this.nbPoches = nbPoches; }
    public NiveauUrgence getNiveau() { return niveau; }
    public void setNiveau(NiveauUrgence niveau) { this.niveau = niveau; }
    public LocalDate getDateDemande() { return dateDemande; }
    public void setDateDemande(LocalDate dateDemande) { this.dateDemande = dateDemande; }
    public StatutDemande getStatut() { return statut; }
    public void setStatut(StatutDemande statut) { this.statut = statut; }
}
