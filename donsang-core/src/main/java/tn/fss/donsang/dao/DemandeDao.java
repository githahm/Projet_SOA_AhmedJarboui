package tn.fss.donsang.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tn.fss.donsang.model.DemandeUrgente;
import tn.fss.donsang.model.Enums.StatutDemande;
import tn.fss.donsang.model.GroupeSanguin;

import java.util.List;

public class DemandeDao extends GenericDao<DemandeUrgente> {

    public DemandeDao() {
        super(DemandeUrgente.class);
    }

    /** Filtres optionnels ; les demandes les plus urgentes d'abord. */
    public List<DemandeUrgente> rechercher(EntityManager em, StatutDemande statut, GroupeSanguin groupe) {
        StringBuilder jpql = new StringBuilder("SELECT d FROM DemandeUrgente d WHERE 1=1");
        if (statut != null) {
            jpql.append(" AND d.statut = :statut");
        }
        if (groupe != null) {
            jpql.append(" AND d.groupeSanguin = :groupe");
        }
        jpql.append(" ORDER BY d.niveau, d.dateDemande DESC");
        TypedQuery<DemandeUrgente> q = em.createQuery(jpql.toString(), DemandeUrgente.class);
        if (statut != null) {
            q.setParameter("statut", statut);
        }
        if (groupe != null) {
            q.setParameter("groupe", groupe);
        }
        return q.getResultList();
    }
}
