package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Rezervacija;

import java.time.LocalDate;
import java.util.List;

public class RezervacijaDAO {

    private final EntityManager em;

    public RezervacijaDAO(EntityManager em) {
        this.em = em;
    }

    // CREATE
    public void insert(Rezervacija r) {
        em.persist(r);
    }

    // READ
    public Rezervacija findById(Integer id) {
        return em.find(Rezervacija.class, id);
    }

    public List<Rezervacija> findAll() {
        return em.createQuery("SELECT r FROM Rezervacija r", Rezervacija.class).getResultList();
    }

    public List<Rezervacija> findByDatum(LocalDate datum) {
        TypedQuery<Rezervacija> query = em.createQuery(
                "SELECT r FROM Rezervacija r WHERE r.datum = :datum", Rezervacija.class);
        query.setParameter("datum", datum);
        return query.getResultList();
    }

    public List<Rezervacija> findByNastavnikId(Integer nastavnikId) {
        TypedQuery<Rezervacija> query = em.createQuery(
                "SELECT r FROM Rezervacija r WHERE r.nastavnik.id = :nastavnikId", Rezervacija.class);
        query.setParameter("nastavnikId", nastavnikId);
        return query.getResultList();
    }

    // UPDATE
    public void updateById(Integer id, String novaSvrha) {
        Rezervacija r = findById(id);
        if (r != null) {
            if (novaSvrha != null && !novaSvrha.isBlank()) {
                r.setSvrha(novaSvrha);
            }
            em.merge(r);
        } else {
            System.out.println("Rezervacija s ID " + id + " nije pronađena.");
        }
    }

    // DELETE
    public void deleteById(Integer id) {
        Rezervacija r = findById(id);
        if (r != null) {
            em.remove(r);
        }
    }
}
