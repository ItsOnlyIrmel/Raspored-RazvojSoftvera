package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Semestar;

import java.util.List;

public class SemestarDAO {
    private EntityManager em;

    public SemestarDAO(EntityManager em) {
        this.em = em;
    }

    public void insert(Semestar semestar) {
        em.persist(semestar);
    }

    public Semestar findById(Integer id) {
        return em.find(Semestar.class, id);
    }

    public Semestar findByBroj(int broj) {
        TypedQuery<Semestar> query = em.createQuery(
                "SELECT s FROM Semestar s WHERE s.broj = :broj", Semestar.class);
        query.setParameter("broj", broj);
        return query.getResultStream().findFirst().orElse(null);
    }

    public List<Semestar> findAll() {
        TypedQuery<Semestar> query = em.createQuery("SELECT s FROM Semestar s", Semestar.class);
        return query.getResultList();
    }

    public void updateById(Integer id, int noviBroj) {
        Semestar s = findById(id);
        if (s != null) {
            s.setBroj(noviBroj);
            em.merge(s);
        }
    }

    public void deleteById(Integer id) {
        Semestar s = findById(id);
        if (s != null) {
            em.remove(s);
        }
    }

    public void delete(Semestar semestar) {em.remove(semestar);}


    public void update(Semestar postojeci) {em.merge(postojeci);}

    public boolean isSemestarInUse(Integer semestarId) {
        try {
            Semestar semestar = findById(semestarId);
            if (semestar == null) {
                System.err.println("Semestar s ID " + semestarId + " nije pronađen.");
                return false;
            }

            TypedQuery<Long> predmetQuery = em.createQuery(
                    "SELECT COUNT(p) FROM Predmet p WHERE p.semestar.id = :semestar", Long.class);
            predmetQuery.setParameter("semestar", semestar.getBroj());
            Long brojPredmeta = predmetQuery.getSingleResult();

            TypedQuery<Long> grupaQuery = em.createQuery(
                    "SELECT COUNT(g) FROM Grupa g WHERE g.semestar.id = :semestar", Long.class);
            grupaQuery.setParameter("semestar", semestar);
            Long brojGrupa = grupaQuery.getSingleResult();

            return brojPredmeta > 0 || brojGrupa > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }


}
