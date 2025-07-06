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
}
