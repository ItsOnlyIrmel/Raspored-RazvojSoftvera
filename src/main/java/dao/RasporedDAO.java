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

    public List<Raspored> findByNastavnik(String ime) {
        return em.createQuery("SELECT r FROM Raspored r WHERE r.nastavnik.ime = :ime", Raspored.class)
                .setParameter("ime", ime)
                .getResultList();
    }

    public List<Raspored> findByPredmet(String naziv) {
        return em.createQuery("SELECT r FROM Raspored r WHERE r.predmet.naziv = :naziv", Raspored.class)
                .setParameter("naziv", naziv)
                .getResultList();
    }

    public List<Raspored> findByUsmjerenje(String usmjerenje) {
        return em.createQuery("SELECT r FROM Raspored r WHERE r.grupa.usmjerenje.naziv = :usmjerenje", Raspored.class)
                .setParameter("usmjerenje", usmjerenje)
                .getResultList();
    }

    public List<Raspored> findBySala(String naziv) {
        return em.createQuery("SELECT r FROM Raspored r WHERE r.sala.naziv = :naziv", Raspored.class)
                .setParameter("naziv", naziv)
                .getResultList();
    }

}