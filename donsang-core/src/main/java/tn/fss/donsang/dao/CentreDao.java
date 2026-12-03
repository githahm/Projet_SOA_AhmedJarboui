package tn.fss.donsang.dao;

import jakarta.persistence.EntityManager;
import tn.fss.donsang.model.CentreCollecte;

import java.util.List;
import java.util.Optional;

public class CentreDao extends GenericDao<CentreCollecte> {

    public CentreDao() {
        super(CentreCollecte.class);
    }

    public Optional<CentreCollecte> trouverParNom(EntityManager em, String nom) {
        return em.createQuery("SELECT c FROM CentreCollecte c WHERE LOWER(c.nom) = LOWER(:nom)", CentreCollecte.class)
                .setParameter("nom", nom)
                .getResultStream().findFirst();
    }

    public List<CentreCollecte> rechercherParVille(EntityManager em, String ville) {
        return em.createQuery("SELECT c FROM CentreCollecte c WHERE LOWER(c.ville) = LOWER(:ville) ORDER BY c.nom",
                        CentreCollecte.class)
                .setParameter("ville", ville)
                .getResultList();
    }
}
