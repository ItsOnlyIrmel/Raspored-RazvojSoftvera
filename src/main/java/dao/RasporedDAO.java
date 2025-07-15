package dao;

import jakarta.persistence.EntityManager;
import model.Raspored;

import java.util.List;

public class RasporedDAO {
    private final EntityManager em;

    public RasporedDAO(EntityManager em) {this.em = em;}

    public void insert(Raspored raspored) {em.persist(raspored);}

    public void update(Raspored raspored){em.merge(raspored);}
    public void delete(Raspored raspored) {em.remove(raspored);}

    public Raspored findById(Integer id) {
        return em.find(Raspored.class, id);
    }

    public List<Raspored> findAll() {
        return em.createQuery("SELECT r FROM Raspored r", Raspored.class).getResultList();
    }
}