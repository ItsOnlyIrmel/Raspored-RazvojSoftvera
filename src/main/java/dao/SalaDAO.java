package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import model.Sala;

import java.util.List;

public class SalaDAO {
    private EntityManager em;

    public SalaDAO(EntityManager em) {
        this.em = em;
    }

    //CREATE
    public void insert(Sala sala) {
        em.persist(sala);
    }

    //READ
    public Sala findById(Integer id) {
        return em.find(Sala.class, id);
    }

    // Pronalazak po nazivu + zgradi
    public Sala findByNazivIZgrada(String naziv, String zgrada) {
        TypedQuery<Sala> query = em.createQuery(
                "SELECT s FROM Sala s WHERE s.naziv = :naziv AND s.zgrada = :zgrada",
                Sala.class
        );
        query.setParameter("naziv", naziv);
        query.setParameter("zgrada", zgrada);
        return query.getResultStream().findFirst().orElse(null);
    }
    //Pronadji sve
    public List<Sala> findAll() {
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }

    //UPDATE
    public void updateById(Integer id, String noviNaziv, String novaZgrada) {
        Sala sala = findById(id);
        if (sala != null) {
            if (noviNaziv != null && !noviNaziv.isBlank()) {
                sala.setNaziv(noviNaziv);
            }
            if (novaZgrada != null && !novaZgrada.isBlank()) {
                sala.setZgrada(novaZgrada);
            }
            em.merge(sala);
            System.out.println("Sala ažurirana po ID.");
        } else {
            System.out.println("Sala s ID " + id + " nije pronađena.");
        }
    }

    // DELETE
    public void deleteById(Integer id) {
        Sala sala = findById(id);
        if (sala != null) {
            em.remove(sala);
        }
    }
}
