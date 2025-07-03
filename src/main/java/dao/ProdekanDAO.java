package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Predmet;
import model.Prodekan;

import java.util.List;

public class ProdekanDAO {
    private EntityManager em;

    public ProdekanDAO(EntityManager em) {
        this.em = em;
    }

    // ✅ Dodavanje prodekana
    public void insert(Prodekan p) {
        em.persist(p);
    }

    public Prodekan findById(Integer id) {
        return em.find(Prodekan.class, id);
    }

    public Prodekan findByUsernameAndPassword(String username, String password) {
        TypedQuery<Prodekan> query = em.createQuery(
                "SELECT p FROM Prodekan p WHERE p.username = :username AND p.password = :password",
                Prodekan.class
        );
        query.setParameter("username", username);
        query.setParameter("password", password);

        return query.getResultStream().findFirst().orElse(null);
    }


    public Prodekan findByUsername(String username) {
        TypedQuery<Prodekan> query = em.createQuery(
                "SELECT p FROM Prodekan p WHERE p.username = :username", Prodekan.class
        );
        query.setParameter("username", username);
        return query.getResultStream().findFirst().orElse(null);
    }

    public List<Prodekan> findAll() {
        return em.createQuery("SELECT p FROM Prodekan p", Prodekan.class).getResultList();
    }

    public void updateById(Integer id, String noviUsername, String novaLozinka) {
        Prodekan p = findById(id);
        if (p != null) {
            if (noviUsername != null && !noviUsername.isBlank()) {
                p.setUsername(noviUsername);
            }
            if (novaLozinka != null && !novaLozinka.isBlank()) {
                p.setPassword(novaLozinka);
            }
            em.merge(p);
            System.out.println("Prodekan apdejtan.");
        } else {
            System.out.println("Prodekan s ID " + id + " nije pronađen.");
        }
    }


    public void deleteById(Integer id) {
        Prodekan p = findById(id);
        if (p != null) {
            em.remove(p);
            System.out.println("Prodekan uspjesno obrisan.");
        }
    }
}
