package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Rezervacija;
import model.Nastavnik;
import model.Sala;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class RezervacijaDAO {
    private final EntityManager em;

    public RezervacijaDAO(EntityManager em) {
        this.em = em;
    }

    public void insert(Rezervacija rezervacija) {
        em.persist(rezervacija);
    }

    public Rezervacija findById(Integer id) {
        return em.find(Rezervacija.class, id);
    }

    public List<Rezervacija> findAll() {
        em.clear();
        TypedQuery<Rezervacija> query = em.createQuery("SELECT r FROM Rezervacija r", Rezervacija.class);
        return query.getResultList();
    }

    public List<Rezervacija> findByNastavnik(Nastavnik nastavnik) {
        em.clear();
        TypedQuery<Rezervacija> query = em.createQuery(
                "SELECT r FROM Rezervacija r WHERE r.nastavnik = :nastavnik", Rezervacija.class);
        query.setParameter("nastavnik", nastavnik);
        return query.getResultList();
    }

    public List<Rezervacija> findByDatum(LocalDate datum) {
        TypedQuery<Rezervacija> query = em.createQuery(
                "SELECT r FROM Rezervacija r WHERE r.datum = :datum", Rezervacija.class);
        query.setParameter("datum", datum);
        return query.getResultList();
    }

    public boolean postojiKonflikt(LocalDate datum, LocalTime pocetak, LocalTime kraj, Integer salaId, Integer nastavnikId) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(r) FROM Rezervacija r " +
                        "WHERE r.datum = :datum " +
                        "AND (r.sala.id = :salaId OR r.nastavnik.id = :nastavnikId) " +
                        "AND (r.vrijeme_pocetka < :kraj AND r.vrijeme_kraja > :pocetak)",
                Long.class);

        query.setParameter("datum", datum);
        query.setParameter("salaId", salaId);
        query.setParameter("nastavnikId", nastavnikId);
        query.setParameter("pocetak", pocetak);
        query.setParameter("kraj", kraj);

        return query.getSingleResult() > 0;
    }

    public void deleteById(Integer id) {
        Rezervacija r = findById(id);
        if (r != null) {
            em.remove(r);
        }
    }

    public void merge(Rezervacija r) {
        em.merge(r);
    }

    public void delete(Rezervacija r) {
        em.remove(em.contains(r) ? r : em.merge(r));
    }

}
