package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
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

    public void izbrisiSalu(String nazivZgrade, String nazivSale) {
        try {
            em.getTransaction().begin();

            TypedQuery<Zgrada> zgradaQuery = em.createQuery(
                    "SELECT z FROM Zgrada z WHERE z.naziv = :nazivZgrade", Zgrada.class);
            zgradaQuery.setParameter("nazivZgrade", nazivZgrade);
            Zgrada zgrada = zgradaQuery.getSingleResult();

            TypedQuery<Sala> salaQuery = em.createQuery(
                    "SELECT s FROM Sala s WHERE s.naziv = :nazivSale AND s.zgrada = :zgrada", Sala.class);
            salaQuery.setParameter("nazivSale", nazivSale);
            salaQuery.setParameter("zgrada", zgrada);
            Sala salaZaBrisanje = salaQuery.getSingleResult();

            if (salaZaBrisanje != null) {
                em.remove(salaZaBrisanje);
            }

            em.getTransaction().commit();

        } catch (NoResultException e) {
            System.err.println("Nije moguće pronaći salu '" + nazivSale + "' u zgradi '" + nazivZgrade + "'.");
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        } catch (Exception e) {
            System.err.println("Greška prilikom brisanja sale: " + e.getMessage());
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
        }
    }
    public void izmijeniSalu(String nazivZgrade, String stariNaziv, String noviNaziv) {
        em.getTransaction().begin();
        try {
            Zgrada zgrada = em.createQuery("SELECT z FROM Zgrada z WHERE z.naziv = :nazivZgrade", Zgrada.class)
                    .setParameter("nazivZgrade", nazivZgrade)
                    .getSingleResult();

            List<Sala> postojeceSale = em.createQuery(
                            "SELECT s FROM Sala s WHERE s.naziv = :noviNaziv AND s.zgrada = :zgrada", Sala.class)
                    .setParameter("noviNaziv", noviNaziv)
                    .setParameter("zgrada", zgrada)
                    .getResultList();

            if (!postojeceSale.isEmpty()) {
                throw new IllegalArgumentException("Sala s nazivom '" + noviNaziv + "' već postoji u zgradi '" + nazivZgrade + "'.");
            }

            Sala salaZaIzmjenu = em.createQuery(
                            "SELECT s FROM Sala s WHERE s.naziv = :stariNaziv AND s.zgrada = :zgrada", Sala.class)
                    .setParameter("stariNaziv", stariNaziv)
                    .setParameter("zgrada", zgrada)
                    .getSingleResult();

            salaZaIzmjenu.setNaziv(noviNaziv);
            em.merge(salaZaIzmjenu);

            em.getTransaction().commit();
        } catch (IllegalArgumentException e) {
            em.getTransaction().rollback();
            throw e;
        }
    }

    public boolean salaExists(String nazivZgrade, String nazivSale) {
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(s) FROM Sala s WHERE LOWER(s.naziv) = LOWER(:nazivSale) AND LOWER(s.zgrada.naziv) = LOWER(:nazivZgrade)", Long.class);
            query.setParameter("nazivSale", nazivSale);
            query.setParameter("nazivZgrade", nazivZgrade);
            Long count = query.getSingleResult();
            return count > 0;
        } catch (NoResultException e) {
            return false;
        }
    }
    public boolean isSalaInUse(String nazivSale) {
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(r) FROM Raspored r WHERE r.sala.naziv = :nazivSale", Long.class);
            query.setParameter("nazivSale", nazivSale);
            Long count = query.getSingleResult();
            return count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }
    public void deleteByNaziv(String naziv){
        Sala sala = findByNaziv(naziv);
        if (sala != null){
            em.remove(sala);
        }
        else {
            System.out.println("Sala s imenom " + naziv + " nije pronađena.");
        }
    }

}