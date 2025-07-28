package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Grupa;
import model.TipGrupe;
import util.JPAUtil;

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

    public List<Grupa> findByOznakaITipISemestar(String oznaka, TipGrupe tip, Integer semestarId) {
        TypedQuery<Grupa> query = em.createQuery("SELECT g FROM Grupa g WHERE g.oznaka = :oznaka AND g.tip = :tip AND g.semestar.id = :semestarId", Grupa.class);
        query.setParameter("oznaka", oznaka);
        query.setParameter("tip", tip);
        query.setParameter("semestarId", semestarId);
        return query.getResultList();
    }

    public void update(Grupa grupa) {em.merge(grupa);}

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

    public List<Grupa> findGrupeByPredmetId(Integer predmetId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT g FROM Grupa g WHERE g.predmet.id = :pid", Grupa.class)
                    .setParameter("pid", predmetId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<model.Grupa> findGrupeByPredmetIds(List<Integer> predmetIds) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT g FROM Grupa g WHERE g.predmet.id IN :ids", model.Grupa.class)
                    .setParameter("ids", predmetIds)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean isGrupaInUse(Integer grupaId) {
        try {
            Grupa grupa = findById(grupaId);
            if (grupa == null) {
                System.err.println("Grupa s ID " + grupaId + " nije pronađena.");
                return false;
            }

            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(r) FROM Raspored r WHERE r.grupa.id = :grupaId", Long.class);
            query.setParameter("grupaId", grupa.getId());
            Long count = query.getSingleResult();
            return count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }
}
