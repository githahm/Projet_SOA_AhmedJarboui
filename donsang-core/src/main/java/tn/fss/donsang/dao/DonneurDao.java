package tn.fss.donsang.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tn.fss.donsang.model.Donneur;
import tn.fss.donsang.model.GroupeSanguin;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class DonneurDao extends GenericDao<Donneur> {

    public DonneurDao() {
        super(Donneur.class);
    }

    public Optional<Donneur> trouverParCin(EntityManager em, String cin) {
        return em.createQuery("SELECT d FROM Donneur d WHERE d.cin = :cin", Donneur.class)
                .setParameter("cin", cin)
                .getResultStream().findFirst();
    }

    /** Filtres optionnels (null = ignoré). */
    public List<Donneur> rechercher(EntityManager em, GroupeSanguin groupe, String ville) {
        StringBuilder jpql = new StringBuilder("SELECT d FROM Donneur d WHERE 1=1");
        if (groupe != null) {
            jpql.append(" AND d.groupeSanguin = :groupe");
        }
        if (ville != null) {
            jpql.append(" AND LOWER(d.ville) = LOWER(:ville)");
        }
        jpql.append(" ORDER BY d.nom, d.prenom");
        TypedQuery<Donneur> q = em.createQuery(jpql.toString(), Donneur.class);
        if (groupe != null) {
            q.setParameter("groupe", groupe);
        }
        if (ville != null) {
            q.setParameter("ville", ville);
        }
        return q.getResultList();
    }

    public List<Donneur> rechercherParGroupes(EntityManager em, Collection<GroupeSanguin> groupes, String ville) {
        String jpql = "SELECT d FROM Donneur d WHERE d.groupeSanguin IN :groupes"
                + (ville != null ? " AND LOWER(d.ville) = LOWER(:ville)" : "")
                + " ORDER BY d.nom, d.prenom";
        TypedQuery<Donneur> q = em.createQuery(jpql, Donneur.class).setParameter("groupes", groupes);
        if (ville != null) {
            q.setParameter("ville", ville);
        }
        return q.getResultList();
    }
}
