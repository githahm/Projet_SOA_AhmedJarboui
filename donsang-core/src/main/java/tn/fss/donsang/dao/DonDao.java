package tn.fss.donsang.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tn.fss.donsang.model.Don;
import tn.fss.donsang.model.Enums.TypeDon;

import java.time.LocalDate;
import java.util.List;

public class DonDao extends GenericDao<Don> {

    public DonDao() {
        super(Don.class);
    }

    /** Filtres optionnels (null = ignoré), du plus récent au plus ancien. */
    public List<Don> rechercher(EntityManager em, Long donneurId, Long centreId, TypeDon type) {
        StringBuilder jpql = new StringBuilder("SELECT d FROM Don d WHERE 1=1");
        if (donneurId != null) {
            jpql.append(" AND d.donneur.id = :donneurId");
        }
        if (centreId != null) {
            jpql.append(" AND d.centre.id = :centreId");
        }
        if (type != null) {
            jpql.append(" AND d.typeDon = :type");
        }
        jpql.append(" ORDER BY d.dateDon DESC, d.id DESC");
        TypedQuery<Don> q = em.createQuery(jpql.toString(), Don.class);
        if (donneurId != null) {
            q.setParameter("donneurId", donneurId);
        }
        if (centreId != null) {
            q.setParameter("centreId", centreId);
        }
        if (type != null) {
            q.setParameter("type", type);
        }
        return q.getResultList();
    }

    public long compterParDonneur(EntityManager em, Long donneurId) {
        return em.createQuery("SELECT COUNT(d) FROM Don d WHERE d.donneur.id = :id", Long.class)
                .setParameter("id", donneurId).getSingleResult();
    }

    public long compterParCentre(EntityManager em, Long centreId) {
        return em.createQuery("SELECT COUNT(d) FROM Don d WHERE d.centre.id = :id", Long.class)
                .setParameter("id", centreId).getSingleResult();
    }

    /** Dons dont la date est >= depuis (utilisé pour le calcul des stocks). */
    public List<Don> depuis(EntityManager em, LocalDate depuis) {
        return em.createQuery("SELECT d FROM Don d WHERE d.dateDon >= :depuis", Don.class)
                .setParameter("depuis", depuis).getResultList();
    }
}
