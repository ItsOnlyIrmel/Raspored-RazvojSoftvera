package service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.*;

import java.time.LocalTime;
import java.util.List;

public class ProdekanService {

    private final EntityManager em;
    public List<Predmet> getAllPredmeti() {
        return em.createQuery("SELECT p FROM Predmet p", Predmet.class).getResultList();
    }

    public List<Nastavnik> getAllNastavnici() {
        return em.createQuery("SELECT n FROM Nastavnik n", Nastavnik.class).getResultList();
    }

    public List<Semestar> getAllSemestri() {
        return em.createQuery("SELECT s FROM Semestar s", Semestar.class).getResultList();
    }


    public ProdekanService(EntityManager em) {
        this.em = em;
    }

    public void dodajZgraduISalu(String nazivZgrade, String nazivSale) {
        Zgrada zgrada = new Zgrada();
        zgrada.setNaziv(nazivZgrade);
        //ZEntityManager em = JPAUtil.getEntityManager();
        //ZgradaDAO dao = new ZgradaDAO(em);
        Sala sala = new Sala();
        sala.setNaziv(nazivSale);
        sala.setZgrada(zgrada);

        em.getTransaction().begin();
        em.persist(zgrada);              //dao.insert(zgrada)
        em.persist(sala);               //dao.insert(sala)
        em.getTransaction().commit();
    }

    public void dodajPredmet(Predmet p) {
        em.getTransaction().begin();
        em.persist(p);
        em.getTransaction().commit();
    }

    public void dodajUsmjerenje(Usmjerenje u) {
        em.getTransaction().begin();
        em.persist(u);
        em.getTransaction().commit();
    }

    public void dodajNastavnika(Nastavnik n) {
        em.getTransaction().begin();
        em.persist(n);
        em.getTransaction().commit();
    }

    public void poveziPredmetIUsmjerenje(Long predmetId, Long usmjerenjeId) {
        Predmet predmet = em.find(Predmet.class, predmetId);
        Usmjerenje usmjerenje = em.find(Usmjerenje.class, usmjerenjeId);

        if (predmet != null && usmjerenje != null) {
            predmet.getUsmjerenja().add(usmjerenje);
            usmjerenje.getPredmeti().add(predmet);

            em.getTransaction().begin();
            em.merge(predmet);
            em.merge(usmjerenje);
            em.getTransaction().commit();
        }
    }

    public void dodajSemestar(Semestar s) {
        em.getTransaction().begin();
        em.persist(s);
        em.getTransaction().commit();
    }

    public void kreirajGrupu(String oznaka, TipGrupe tip, Long predmetId, Long semestarId, Long nastavnikId) {
        Predmet predmet = em.find(Predmet.class, predmetId);
        Semestar semestar = em.find(Semestar.class, semestarId);
        Nastavnik nastavnik = em.find(Nastavnik.class, nastavnikId);

        if (predmet != null && semestar != null && nastavnik != null) {
            Grupa g = new Grupa();
            g.setOznaka(oznaka);
            g.setTip(tip);
            g.setPredmet(predmet);
            g.setSemestar(semestar);
            g.setNastavnik(nastavnik);

            em.getTransaction().begin();
            em.persist(g);
            em.getTransaction().commit();
        }
    }

    public void dodajTerminURaspored(Integer predmetId, Integer salaId, Integer grupaId, Integer nastavnikId,
                                     String dan, LocalTime pocetak, LocalTime kraj, TipGrupe tipCasa) {
        // Provjera konflikta
        TypedQuery<Raspored> query = em.createQuery(
                "SELECT r FROM Raspored r WHERE r.dan = :dan AND " +
                        "((r.vrijemePocetka < :kraj AND r.vrijemeKraja > :pocetak) AND " +
                        "(r.sala.id = :salaId OR r.nastavnik.id = :nastId OR r.grupa.id = :grupaId))",
                Raspored.class);
        query.setParameter("dan", dan);
        query.setParameter("pocetak", pocetak);
        query.setParameter("kraj", kraj);
        query.setParameter("salaId", salaId);
        query.setParameter("nastId", nastavnikId);
        query.setParameter("grupaId", grupaId);

        List<Raspored> konflikti = query.getResultList();

        if (konflikti.isEmpty()) {
            Raspored r = new Raspored();
            r.setDan(dan);
            r.setVrijemePocetka(pocetak);
            r.setVrijemeKraja(kraj);
            r.setTipCasa(tipCasa);
            r.setPredmet(em.find(Predmet.class, predmetId));
            r.setSala(em.find(Sala.class, salaId));
            r.setGrupa(em.find(Grupa.class, grupaId));
            r.setNastavnik(em.find(Nastavnik.class, nastavnikId));
            em.getTransaction().begin();
            em.persist(r);
            em.getTransaction().commit();
        } else {
            System.out.println("Konflikt u rasporedu: sala, nastavnik ili grupa zauzeti.");
        }
    }
}
