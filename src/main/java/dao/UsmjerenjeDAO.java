package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Usmjerenje;

import java.util.List;

public class UsmjerenjeDAO {
    private EntityManager em;

    public UsmjerenjeDAO(EntityManager em) {
        this.em = em;
    }

    public void insert(Usmjerenje u) {
        em.persist(u);
    }

    public void merge(Usmjerenje usmjerenje) {em.merge(usmjerenje);}
    public Usmjerenje findByNaziv(String naziv) {
        TypedQuery<Usmjerenje> query = em.createQuery(
                "SELECT u FROM Usmjerenje u WHERE u.naziv = :naziv", Usmjerenje.class);
        query.setParameter("naziv", naziv);
        return query.getResultStream().findFirst().orElse(null);
    }

    public List<Usmjerenje> findAll() {
        TypedQuery<Usmjerenje> query = em.createQuery("SELECT u FROM Usmjerenje u", Usmjerenje.class);
        return query.getResultList();
    }

    public void delete(Usmjerenje usmjerenje){em.remove(usmjerenje);}

    public boolean isUsmjerenjeInUse(String nazivUsmjerenja) {
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(p) FROM Predmet p JOIN p.usmjerenja u WHERE u.naziv = :nazivUsmjerenja", Long.class);
            query.setParameter("nazivUsmjerenja", nazivUsmjerenja);
            Long count = query.getSingleResult();
            return count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }
}
