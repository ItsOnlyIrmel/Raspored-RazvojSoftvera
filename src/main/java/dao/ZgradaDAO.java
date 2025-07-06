package dao;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Zgrada;
import model.Sala;

import java.util.List;

public class ZgradaDAO {
    private EntityManager em;

    public ZgradaDAO(EntityManager em) {
        this.em = em;
    }

    // CREATE
    public void insert(Zgrada zgrada) {
        em.persist(zgrada);
    }
    public void merge(Zgrada zgrada) {em.merge(zgrada);}
    // READ
    public Zgrada findById(Integer id) {
        return em.find(Zgrada.class, id);
    }

    // Pronalazak po nazivu
    public Zgrada findByNaziv(String naziv) {
        TypedQuery<Zgrada> query = em.createQuery(
                "SELECT z FROM Zgrada z WHERE z.naziv = :naziv",
                Zgrada.class
        );
        query.setParameter("naziv", naziv);
        return query.getResultStream().findFirst().orElse(null);
    }

    // Pronadji sve
    public List<Zgrada> findAll() {
        return em.createQuery("SELECT z FROM Zgrada z", Zgrada.class).getResultList();
    }

    // UPDATE
    public void updateById(Integer id, String noviNaziv) {
        Zgrada zgrada = em.find(Zgrada.class, id);
        if (zgrada != null) {
            if (noviNaziv != null && !noviNaziv.isBlank()) {
                zgrada.setNaziv(noviNaziv);
            }
            em.merge(zgrada);
            System.out.println("Zgrada ažurirana po ID.");
        } else {
            System.out.println("Zgrada s ID " + id + " nije pronađena.");
        }
    }

    // DELETE
    public void deleteById(Integer id) {
        Zgrada zgrada = findById(id);
        if (zgrada != null) {
            em.remove(zgrada);
            System.out.println("Zgrada obrisana.");
        } else {
            System.out.println("Zgrada s ID " + id + " nije pronađena.");
        }
    }
    public void delete(Zgrada zgrada){em.remove(zgrada);}
}