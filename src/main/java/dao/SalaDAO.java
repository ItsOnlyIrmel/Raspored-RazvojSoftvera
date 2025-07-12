package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import model.Sala;
import model.Zgrada;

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
    public void merge(Sala sala) {em.merge(sala);}
    //READ
    public Sala findById(Integer id) {
        return em.find(Sala.class, id);
    }

    // Pronalazak po nazivu + zgradi
    public Sala findByNazivIZgrada(String naziv, String nazivZgrade) {
        TypedQuery<Sala> query = em.createQuery(
                "SELECT s FROM Sala s WHERE s.naziv = :naziv AND s.zgrada.naziv = :nazivZgrade",
                Sala.class
        );
        query.setParameter("naziv", naziv);
        query.setParameter("nazivZgrade", nazivZgrade);
        return query.getResultStream().findFirst().orElse(null);
    }

    // Pronalazak po nazivu
    public Sala findByNaziv(String naziv) {
        TypedQuery<Sala> query = em.createQuery(
                "SELECT s FROM Sala s WHERE s.naziv = :naziv",
                Sala.class
        );
        query.setParameter("naziv", naziv);
        return query.getResultStream().findFirst().orElse(null);
    }

    //Pronadji sve
    public List<Sala> findAll() {
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }


    //ja dodala
    // Pronalazak svih sala za datu zgradu
    public List<Sala> findByZgrada(Zgrada zgrada) {
    TypedQuery<Sala> query = em.createQuery(
            "SELECT s FROM Sala s WHERE s.zgrada = :zgrada",
            Sala.class
    );
    query.setParameter("zgrada", zgrada);
    return query.getResultList();
    }


    //UPDATE
    public void updateById(Integer id, String noviNaziv, String nazivZgrade) {
        Sala sala = em.find(Sala.class, id);
        if (sala != null) {
            // Ažuriraj naziv sale
            if (noviNaziv != null && !noviNaziv.isBlank()) {
                sala.setNaziv(noviNaziv);
            }

            // Ažuriraj zgradu ako je potrebno
            if (nazivZgrade != null && !nazivZgrade.isBlank()) {
                // Pronađi zgradu po nazivu (ili kreiraj novu)
                Zgrada zgrada = em.createQuery("SELECT z FROM Zgrada z WHERE z.naziv = :naziv", Zgrada.class)
                        .setParameter("naziv", nazivZgrade)
                        .getResultStream()
                        .findFirst()
                        .orElse(null);

                if (zgrada == null) {
                    zgrada = new Zgrada();
                    zgrada.setNaziv(nazivZgrade);
                    em.persist(zgrada);
                }
                sala.setZgrada(zgrada);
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

    public void delete(Sala sala){em.remove(sala);}

    public boolean existsByNazivAndZgrada(String nazivSale, Zgrada zgrada) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(s) FROM Sala s WHERE s.naziv = :naziv AND s.zgrada = :zgrada", Long.class);
        query.setParameter("naziv", nazivSale);
        query.setParameter("zgrada", zgrada);
        Long count = query.getSingleResult();
        return count > 0;
    }
}