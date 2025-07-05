package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Nastavnik;

import java.util.List;

public class NastavnikDAO {
    private EntityManager em;

    public NastavnikDAO(EntityManager em) {
        this.em = em;
    }

    public void insert(Nastavnik n) {
        em.persist(n);
    }

    public Nastavnik findById(Long id) {
        return em.find(Nastavnik.class, id);
    }

    public List<Nastavnik> findAll() {
        return em.createQuery("SELECT n FROM Nastavnik n", Nastavnik.class).getResultList();
    }

    public Nastavnik findByUsername(String username) {
        TypedQuery<Nastavnik> query = em.createQuery(
                "SELECT n FROM Nastavnik n WHERE n.username = :username",
                Nastavnik.class
        );
        query.setParameter("username", username);
        return query.getResultStream().findFirst().orElse(null);
    }

    public void deleteById(Long id) {
        Nastavnik n = findById(id);
        if (n != null) {
            em.remove(n);
        }
    }
}
