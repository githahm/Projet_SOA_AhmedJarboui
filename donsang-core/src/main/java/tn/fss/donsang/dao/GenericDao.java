package tn.fss.donsang.dao;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/** Opérations CRUD communes à toutes les entités. L'EntityManager vient de la couche métier. */
public class GenericDao<T> {

    protected final Class<T> type;

    public GenericDao(Class<T> type) {
        this.type = type;
    }

    public Optional<T> trouver(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(type, id));
    }

    public List<T> lister(EntityManager em) {
        return em.createQuery("SELECT e FROM " + type.getSimpleName() + " e ORDER BY e.id", type)
                .getResultList();
    }

    public T ajouter(EntityManager em, T entite) {
        em.persist(entite);
        return entite;
    }

    public T modifier(EntityManager em, T entite) {
        return em.merge(entite);
    }

    public void supprimer(EntityManager em, T entite) {
        em.remove(em.contains(entite) ? entite : em.merge(entite));
    }
}
