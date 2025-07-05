package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Sala;

import java.util.List;

public class SalaDAO {
    private EntityManager em;

    public SalaDAO(EntityManager em) {
        this.em = em;
    }

    // ✅ Unos sale
    public void insert(Sala sala) {
        em.persist(sala);
    }

    // ✅ Pronalazak po ID-u
    public Sala findById(Long id) {
        return em.find(Sala.class, id);
    }

    // ✅ Pronalazak po nazivu + zgradi
    public Sala findByNazivIZgrada(String naziv, String zgrada) {
        TypedQuery<Sala> query = em.createQuery(
                "SELECT s FROM Sala s WHERE s.naziv = :naziv AND s.zgrada = :zgrada",
                Sala.class
        );
        query.setParameter("naziv", naziv);
        query.setParameter("zgrada", zgrada);
        return query.getResultStream().findFirst().orElse(null);
    }

    // ✅ Brisanje po ID-u
    public void deleteById(Long id) {
        Sala sala = findById(id);
        if (sala != null) {
            em.remove(sala);
        }
    }

    // ✅ Dohvati sve
    public List<Sala> findAll() {
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }
}
