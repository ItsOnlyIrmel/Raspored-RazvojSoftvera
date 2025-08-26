package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Nastavnik;
import model.Raspored;
import model.Sala;

import java.time.LocalDate;
import java.time.LocalTime;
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

    public List<Raspored> findByNastavnik(Integer id) {
        TypedQuery<Raspored> query = em.createQuery(
                "SELECT r FROM Raspored r WHERE r.nastavnik.id = :id", Raspored.class);
        query.setParameter("id", id);
        return query.getResultList();
    }

    public boolean isTimeSlotOccupied(LocalDate datum, LocalTime pocetak, LocalTime kraj, Integer salaId, Integer nastavnikId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(r) FROM Raspored r " +
                        "WHERE r.datum = :datum AND " +
                        "((r.sala.id = :salaId OR r.nastavnik.id = :nastavnikId) AND " +
                        "(r.vrijemeKraja > :pocetak AND r.vrijemePocetka < :kraj))",
                Long.class);

        query.setParameter("datum", datum);
        query.setParameter("salaId", salaId);
        query.setParameter("nastavnikId", nastavnikId);
        query.setParameter("pocetak", pocetak);
        query.setParameter("kraj", kraj);

        return query.getSingleResult() > 0;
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