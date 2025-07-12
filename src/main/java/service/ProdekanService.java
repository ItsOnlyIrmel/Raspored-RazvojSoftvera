package service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import model.*;
import dao.*;
import util.JPAUtil;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProdekanService {

    private EntityManager em = JPAUtil.getEntityManager();
    private PredmetDAO predmetDAO = new PredmetDAO(em);
    private UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);
    private NastavnikDAO nastavnikDAO = new NastavnikDAO(em);


    public List<Predmet> getAllPredmeti() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            PredmetDAO predmetDAO = new PredmetDAO(em);
            return predmetDAO.findAll();
        } finally {
            em.close();
        }
    }

    public List<Nastavnik> getAllNastavnici() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            NastavnikDAO nastavnikDAO = new NastavnikDAO(em);
            return nastavnikDAO.findAll();
        } finally {
            em.close();
        }
    }

    public List<Semestar> getAllSemestri() {
        return em.createQuery("SELECT s FROM Semestar s", Semestar.class).getResultList();
    }//nije zavrsen


    public ProdekanService(EntityManager em) {
        this.em = em;
    }

    public void dodajZgradu(String nazivZgrade) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        em.getTransaction().begin();

        try {
            Zgrada zgrada = zgradaDAO.findByNaziv(nazivZgrade);

            if (zgrada != null) {
                System.out.println("Zgrada '" + nazivZgrade + "' već postoji.");//privremeno, treba ispisivati u GUI
                em.getTransaction().rollback();
                return;
            }

            zgrada = new Zgrada();
            zgrada.setNaziv(nazivZgrade);
            zgradaDAO.insert(zgrada);

            em.getTransaction().commit();
            System.out.println("Zgrada dodana: " + nazivZgrade);
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
    public void izbrisiZgradu(String nazivZgrade) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);

        em.getTransaction().begin();
        try {
            Zgrada z = zgradaDAO.findByNaziv(nazivZgrade);
            if (z == null) {
                System.out.println("Zgrada ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            zgradaDAO.delete(z);
            em.getTransaction().commit();
            System.out.println("Zgrada obrisana.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izmijeniZgradu(String stariNaziv, String noviNaziv) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);

        em.getTransaction().begin();
        try {
            Zgrada z = zgradaDAO.findByNaziv(stariNaziv);
            if (z == null) {
                System.out.println("Zgrada ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            z.setNaziv(noviNaziv);
            zgradaDAO.merge(z);
            em.getTransaction().commit();
            System.out.println("Zgrada ažurirana.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void dodajZgraduISalu(String nazivZgrade, String nazivSale) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        SalaDAO salaDAO = new SalaDAO(em);
        em.getTransaction().begin();

        try {
            Zgrada zgrada;
            zgrada = zgradaDAO.findByNaziv(nazivZgrade);
            if (zgrada == null){
                zgrada = new Zgrada();
                zgrada.setNaziv(nazivZgrade);
                zgradaDAO.insert(zgrada);
            }
            if (salaDAO.existsByNazivAndZgrada(nazivSale, zgrada)) {
                System.out.println("Sala '" + nazivSale + "' vec postoji u zgradi '" + nazivZgrade + "'");//privremeno, treba ispisivati u GUI
                em.getTransaction().rollback();
                return;
            }
            Sala sala = new Sala();
            sala.setNaziv(nazivSale);
            sala.setZgrada(zgrada);

            salaDAO.insert(sala);

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izbrisiSalu(String nazivSale) {
        EntityManager em = JPAUtil.getEntityManager();
        SalaDAO salaDAO = new SalaDAO(em);

        em.getTransaction().begin();
        try {
            Sala s = salaDAO.findByNaziv(nazivSale);
            if (s == null) {
                System.out.println("Sala ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            salaDAO.delete(s);
            em.getTransaction().commit();
            System.out.println("Sala obrisana.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izmijeniSalu(String stariNaziv, String noviNaziv) {
        EntityManager em = JPAUtil.getEntityManager();
        SalaDAO salaDAO = new SalaDAO(em);

        em.getTransaction().begin();
        try {
            Sala s = salaDAO.findByNaziv(stariNaziv);
            if (s == null) {
                System.out.println("Sala ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            s.setNaziv(noviNaziv);
            salaDAO.merge(s);
            em.getTransaction().commit();
            System.out.println("Sala ažurirana.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }


    //ja dodala
    public List<Zgrada> getAllZgrade() {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        try {
            return zgradaDAO.findAll();
        } finally {
            em.close();
        }
    }

    //ja dodala
    public List<Sala> getSaleZaZgradu(String nazivZgrade) {
        EntityManager em = JPAUtil.getEntityManager();
        SalaDAO salaDAO = new SalaDAO(em);
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        try {
            Zgrada zgrada = zgradaDAO.findByNaziv(nazivZgrade);
            if (zgrada == null) {
                return List.of();
            }
            return salaDAO.findByZgrada(zgrada);
        } finally {
            em.close();
        }
    }




    public void dodajPredmet(String nazivPredmeta, int semestar, String nazivUsmjerenja) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);

        em.getTransaction().begin();

        try {
            Usmjerenje usmjerenje = usmjerenjeDAO.findByNaziv(nazivUsmjerenja);
            if (usmjerenje == null) {
                System.out.println("Usmjerenje '" + nazivUsmjerenja + "' ne postoji.");
                em.getTransaction().rollback();
                return;
            }

            Predmet p = predmetDAO.findByNazivISemestar(nazivPredmeta, semestar);
            if (p != null) {
                System.out.println("Predmet već postoji.");
                em.getTransaction().rollback();
                return;
            }

            p = new Predmet();
            p.setNaziv(nazivPredmeta);
            p.setSemestar(semestar);
            p.getUsmjerenja().add(usmjerenje);

            predmetDAO.insert(p);
            em.getTransaction().commit();
            System.out.println("Predmet dodan.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izbrisiPredmet(String naziv, int semestar) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);

        em.getTransaction().begin();
        try {
            Predmet p = predmetDAO.findByNazivISemestar(naziv, semestar);
            if (p == null) {
                System.out.println("Predmet ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            predmetDAO.delete(p);
            em.getTransaction().commit();
            System.out.println("Predmet obrisan.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izmijeniPredmet(String naziv, int semestar, String noviNaziv, Integer noviSemestar) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);

        em.getTransaction().begin();
        try {
            Predmet p = predmetDAO.findByNazivISemestar(naziv, semestar);
            if (p == null) {
                System.out.println("Predmet ne postoji.");
                em.getTransaction().rollback();
                return;
            }

            if (noviNaziv != null) p.setNaziv(noviNaziv);
            if (noviSemestar != null) p.setSemestar(noviSemestar);

            predmetDAO.merge(p);
            em.getTransaction().commit();
            System.out.println("Predmet ažuriran.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void dodajUsmjerenje(String naziv) {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO dao = new UsmjerenjeDAO(em);

        em.getTransaction().begin();
        try {
            Usmjerenje postoji = dao.findByNaziv(naziv);
            if (postoji != null) {
                System.out.println("Usmjerenje već postoji.");
                em.getTransaction().rollback();
                return;
            }

            Usmjerenje u = new Usmjerenje();
            u.setNaziv(naziv);
            dao.insert(u);

            em.getTransaction().commit();
            System.out.println("Usmjerenje dodano.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izbrisiUsmjerenje(String naziv) {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);

        em.getTransaction().begin();
        try {
            Usmjerenje u = usmjerenjeDAO.findByNaziv(naziv);
            if (u == null) {
                System.out.println("Usmjerenje ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            usmjerenjeDAO.delete(u);
            em.getTransaction().commit();
            System.out.println("Usmjerenje obrisano.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izmijeniUsmjerenje(String stariNaziv, String noviNaziv) {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);

        em.getTransaction().begin();
        try {
            Usmjerenje u = usmjerenjeDAO.findByNaziv(stariNaziv);
            if (u == null) {
                System.out.println("Usmjerenje ne postoji.");
                em.getTransaction().rollback();
                return;
            }
            u.setNaziv(noviNaziv);
            usmjerenjeDAO.merge(u);
            em.getTransaction().commit();
            System.out.println("Usmjerenje ažurirano.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }


    public void dodajNastavnika(Nastavnik n) {
        em.getTransaction().begin();
        em.persist(n);
        em.getTransaction().commit();
    }


    //ja dodala
    public void delete(Nastavnik nastavnik) {
        EntityManager em = JPAUtil.getEntityManager();
        em.getTransaction().begin();
        em.remove(em.contains(nastavnik) ? nastavnik : em.merge(nastavnik));
        em.getTransaction().commit();
        em.close();
    }



    public void poveziPredmetIUsmjerenje(Integer predmetId, Integer usmjerenjeId) {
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

    //dodano

    public List<Usmjerenje> getUsmjerenjaZaPredmet(Integer predmetId) {
        Predmet predmet = em.find(Predmet.class, predmetId);
        if (predmet != null) {
            return new ArrayList<>(predmet.getUsmjerenja());
        }
        return Collections.emptyList();
    }

    // dodano
    public void ukloniPovezanostPredmetUsmjerenje(Integer predmetId, Integer usmjerenjeId) {
        em.getTransaction().begin();
        Predmet predmet = em.find(Predmet.class, predmetId);
        Usmjerenje usmjerenje = em.find(Usmjerenje.class, usmjerenjeId);
        if (predmet != null && usmjerenje != null) {
            predmet.getUsmjerenja().remove(usmjerenje);
            usmjerenje.getPredmeti().remove(predmet);
            em.merge(predmet);
            em.merge(usmjerenje);
        }
        em.getTransaction().commit();
    }


    public void dodajSemestar(Semestar s) {
        em.getTransaction().begin();
        em.persist(s);
        em.getTransaction().commit();
    }

    //dodano
    public List<Usmjerenje> getAllUsmjerenja() {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO dao = new UsmjerenjeDAO(em);
        try {
            return dao.findAll();
        } finally {
            em.close();
        }
    }


    public void kreirajGrupu(String oznaka, TipGrupe tip, Integer predmetId, Integer semestarId, Integer nastavnikId) {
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

    public void obrisiGrupu(int grupaId) {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO grupaDAO = new GrupaDAO(em);

        em.getTransaction().begin();
        try {
            grupaDAO.deleteById(grupaId);
            em.getTransaction().commit();
            System.out.println("✔ Grupa obrisana.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    //ja dodala

    public void izbrisiSemestar(Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Semestar semestar = em.find(Semestar.class, semestarId);
            if (semestar != null) {
                em.remove(semestar);
            }
            em.getTransaction().commit();
            System.out.println("Semestar obrisan.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    //ja dodala

    public List<Grupa> getGrupeZaPredmetISemestar(Integer predmetId, Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT g FROM Grupa g WHERE g.predmet.id = :pid AND g.semestar.id = :sid", Grupa.class)
                    .setParameter("pid", predmetId)
                    .setParameter("sid", semestarId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void dodajTerminURaspored(Integer predmetId, Integer salaId, Integer grupaId, Integer nastavnikId,
                                     String dan, LocalTime pocetak, LocalTime kraj, TipGrupe tipCasa) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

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

            if (!konflikti.isEmpty()) {
                em.getTransaction().rollback();
                throw new RuntimeException("Konflikt u rasporedu: sala, nastavnik ili grupa zauzeti u ovom terminu.");
            }


            Raspored r = new Raspored();
            r.setDan(dan);
            r.setVrijemePocetka(pocetak);
            r.setVrijemeKraja(kraj);
            r.setTipCasa(tipCasa);
            r.setPredmet(em.find(Predmet.class, predmetId));
            r.setSala(em.find(Sala.class, salaId));
            r.setGrupa(em.find(Grupa.class, grupaId));
            r.setNastavnik(em.find(Nastavnik.class, nastavnikId));

            em.persist(r);
            em.getTransaction().commit();

        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }



    //dodano

    public List<Raspored> getSviTerminiRasporeda() {
        return em.createQuery(
                "SELECT r FROM Raspored r " +
                        "JOIN FETCH r.sala " +
                        "JOIN FETCH r.grupa " +
                        "JOIN FETCH r.nastavnik",
                Raspored.class
        ).getResultList();
    }


    public List<Sala> getAllSale() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            SalaDAO salaDAO = new SalaDAO(em);
            return salaDAO.findAll();
        } finally {
            em.close();
        }
    }


    public List<Grupa> getAllGrupe() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            GrupaDAO grupaDAO = new GrupaDAO(em);
            return grupaDAO.findAll();
        } finally {
            em.close();
        }
    }


    public void obrisiSveTermine() {
        EntityManager em = JPAUtil.getEntityManager();
        em.getTransaction().begin();
        em.createQuery("DELETE FROM Raspored").executeUpdate();
        em.getTransaction().commit();
    }




}
