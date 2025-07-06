package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Grupa;

import java.util.List;

public class GrupaDAO {
    private EntityManager em;

    public GrupaDAO(EntityManager em) {
        this.em = em;
    }

    public void insert(Grupa grupa) {
        em.persist(grupa);
    }

    public Grupa findById(Integer id) {
        return em.find(Grupa.class, id);
    }

    public List<Grupa> findAll() {
        TypedQuery<Grupa> query = em.createQuery("SELECT g FROM Grupa g", Grupa.class);
        return query.getResultList();
    }

    public List<Grupa> findByOznaka(String oznaka) {
        TypedQuery<Grupa> query = em.createQuery("SELECT g FROM Grupa g WHERE g.oznaka = :oznaka", Grupa.class);
        query.setParameter("oznaka", oznaka);
        return query.getResultList();
    }

    public void update(Integer id, String novaOznaka) {
        Grupa grupa = findById(id);
        if (grupa != null) {
            grupa.setOznaka(novaOznaka);
            em.merge(grupa);
        }
    }

    public void deleteById(Integer id) {
        Grupa grupa = findById(id);
        if (grupa != null) {
            em.remove(grupa);
        }
    }

    public boolean existsByOznakaIPredmet(String oznaka, Integer predmetId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(g) FROM Grupa g WHERE g.oznaka = :oznaka AND g.predmet.id = :predmetId",
                Long.class);
        query.setParameter("oznaka", oznaka);
        query.setParameter("predmetId", predmetId);
        return query.getSingleResult() > 0;
    }
}
