package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import model.Raspored;
import model.Sala;
import model.Zgrada;
import util.JPAUtil;

import java.util.List;

public class SalaDAO {
    private EntityManager em;

    public SalaDAO(EntityManager em) {
        this.em = em;
    }

    public void insert(Sala sala) {
        em.persist(sala);
    }

    public void merge(Sala sala) {em.merge(sala);}

    public Sala findById(Integer id) {
        return em.find(Sala.class, id);
    }

    public Sala findByNazivIZgrada(String naziv, String nazivZgrade) {
        TypedQuery<Sala> query = em.createQuery(
                "SELECT s FROM Sala s WHERE s.naziv = :naziv AND s.zgrada.naziv = :nazivZgrade",
                Sala.class
        );
        query.setParameter("naziv", naziv);
        query.setParameter("nazivZgrade", nazivZgrade);
        return query.getResultStream().findFirst().orElse(null);
    }

    public Sala findByNaziv(String naziv) {
        TypedQuery<Sala> query = em.createQuery(
                "SELECT s FROM Sala s WHERE s.naziv = :naziv",
                Sala.class
        );
        query.setParameter("naziv", naziv);
        return query.getResultStream().findFirst().orElse(null);
    }

    public List<Sala> findAll() {
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }

    public List<Sala> findByZgrada(Zgrada zgrada) {
    TypedQuery<Sala> query = em.createQuery(
            "SELECT s FROM Sala s WHERE s.zgrada = :zgrada",
            Sala.class
    );
    query.setParameter("zgrada", zgrada);
    return query.getResultList();
    }

    public void updateById(Integer id, String noviNaziv, String nazivZgrade) {
        Sala sala = em.find(Sala.class, id);
        if (sala != null) {
            if (noviNaziv != null && !noviNaziv.isBlank()) {
                sala.setNaziv(noviNaziv);
            }

            if (nazivZgrade != null && !nazivZgrade.isBlank()) {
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

    public void deleteById(Integer id) {
        Sala sala = findById(id);
        if (sala != null) {
            em.remove(sala);
        }
    }

    public void delete(Sala sala){em.remove(sala);}

    public boolean existsByNazivAndZgrada(String nazivSale, Zgrada zgrada, Integer kapacitet) {
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(s) FROM Sala s WHERE s.naziv = :naziv AND s.zgrada = :zgrada AND s.kapacitet = :kapacitet", Long.class);
        query.setParameter("naziv", nazivSale);
        query.setParameter("zgrada", zgrada);
        query.setParameter("kapacitet", kapacitet);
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
    public void izmijeniSalu(Integer salaId, String noviNaziv, Integer noviKapacitet) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Sala sala = em.find(Sala.class, salaId);
            if (sala == null) {
                throw new IllegalArgumentException("Sala sa ID " + salaId + " ne postoji!");
            }

            Long count = em.createQuery(
                            "SELECT COUNT(s) FROM Sala s WHERE s.zgrada = :zgrada AND lower(s.naziv) = :naziv AND s.id <> :id",
                            Long.class
                    )
                    .setParameter("zgrada", sala.getZgrada())
                    .setParameter("naziv", noviNaziv.toLowerCase())
                    .setParameter("id", salaId)
                    .getSingleResult();

            if (count > 0) {
                throw new IllegalArgumentException("U zgradi '" + sala.getZgrada().getNaziv()
                        + "' već postoji sala s nazivom '" + noviNaziv + "'.");
            }

            Integer stariKapacitet = sala.getKapacitet();
            // Provjeru vršimo samo ako se kapacitet smanjuje
            if (noviKapacitet < stariKapacitet) {
                TypedQuery<Raspored> konfliktQuery = em.createQuery(
                        "SELECT r FROM Raspored r WHERE r.sala = :sala AND r.grupa.brojStudenata > :noviKapacitet",
                        Raspored.class
                );
                konfliktQuery.setParameter("sala", sala);
                konfliktQuery.setParameter("noviKapacitet", noviKapacitet);

                List<Raspored> konfliktniTermini = konfliktQuery.getResultList();

                if (!konfliktniTermini.isEmpty()) {
                    StringBuilder errorMessage = new StringBuilder("Smanjenje kapaciteta nije moguće. Sljedeći termini imaju više studenata od novog kapaciteta (" + noviKapacitet + "):\n");
                    for (Raspored termin : konfliktniTermini) {
                        errorMessage.append("- Predmet: ").append(termin.getPredmet().getNaziv())
                                .append(", Grupa: ").append(termin.getGrupa().getOznaka())
                                .append(" (").append(termin.getGrupa().getBrojStudenata()).append(" studenata)\n");
                    }
                    throw new IllegalArgumentException(errorMessage.toString());
                }
            }
            sala.setNaziv(noviNaziv);
            sala.setKapacitet(noviKapacitet);

            em.merge(sala);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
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