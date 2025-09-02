package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Predmet;
import model.Semestar;

import java.util.List;

public class PredmetDAO {
    private EntityManager em;

    public PredmetDAO(EntityManager em) {
        this.em = em;
    }
    public void insert(Predmet predmet) {
        em.persist(predmet);
    }

    public Predmet findId(int id) {
        return em.createQuery(
                        "SELECT p FROM Predmet p LEFT JOIN FETCH p.usmjerenja WHERE p.id = :id", Predmet.class
                ).setParameter("id", id)
                .getSingleResult();
    }

    public void merge(Predmet predmet) {em.merge(predmet);}

    public Predmet findByNazivISemestar(String naziv, int semestar) {
        TypedQuery<Predmet> query = em.createQuery(
                "SELECT p FROM Predmet p WHERE p.naziv = :naziv AND p.semestar.broj = :semestar",
                Predmet.class
        );
        query.setParameter("naziv", naziv);
        query.setParameter("semestar", semestar);

        return query.getResultStream().findFirst().orElse(null);
    }
    public List<Predmet> findAll() {
        String jpql = "SELECT DISTINCT p FROM Predmet p " +
                "LEFT JOIN FETCH p.usmjerenja " +
                "LEFT JOIN FETCH p.nastavnici";

        return em.createQuery(jpql, Predmet.class).getResultList();
    }

    public void updateById(Integer id, String noviNaziv, Semestar noviSemestar) {
        Predmet p = findId(id);
        if (p != null) {
            if (noviNaziv != null) p.setNaziv(noviNaziv);
            if (noviSemestar != null) p.setSemestar(noviSemestar);
            em.merge(p);
            System.out.println("Predmet ažuriran po ID.");
        } else {
            System.out.println("Predmet s ID " + id + " nije pronađen.");
        }
    }

    public void deleteById(Integer id) {
        Predmet p = findId(id);
        if (p != null) {
            em.remove(p);
            System.out.println("Obrisan predmet s ID: " + id);
        } else {
            System.out.println("Predmet s ID " + id + " ne postoji.");
        }
    }

    public void delete(Predmet predmet){em.remove(predmet);}


    public List<Predmet> findByUsmjerenje(String nazivUsmjerenja) {
        TypedQuery<Predmet> query = em.createQuery(
                "SELECT p FROM Predmet p JOIN p.usmjerenja u WHERE u.naziv = :naziv", Predmet.class);
        query.setParameter("naziv", nazivUsmjerenja);
        return query.getResultList();
    }

    public List<Predmet> findBySemestar(int semestar) {
        TypedQuery<Predmet> query = em.createQuery(
                "SELECT p FROM Predmet p WHERE p.semestar = :semestar", Predmet.class);
        query.setParameter("semestar", semestar);
        return query.getResultList();
    }

    public boolean isPredmetInUse(String nazivPredmeta, int semestar) {
        try {
            TypedQuery<Long> query = em.createQuery(
                    "SELECT COUNT(r) FROM Raspored r WHERE r.predmet.naziv = :nazivPredmeta AND r.predmet.semestar.id = :semestar", Long.class);
            query.setParameter("nazivPredmeta", nazivPredmeta);
            query.setParameter("semestar", semestar);
            Long count = query.getSingleResult();
            return count > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }
}
