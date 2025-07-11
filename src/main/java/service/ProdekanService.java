package service;

import dto.PredmetDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import mapper.PredmetMapper;
import model.*;
import dao.*;
import util.JPAUtil;

import java.time.LocalTime;
import java.util.List;

public class ProdekanService {

    private EntityManager em = JPAUtil.getEntityManager();
    private PredmetDAO predmetDAO = new PredmetDAO(em);
    private UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);
    private NastavnikDAO nastavnikDAO = new NastavnikDAO(em);
    public List<Predmet> getAllPredmeti() {
        return predmetDAO.findAll();
    }

    public List<Nastavnik> getAllNastavnici() {
        return  nastavnikDAO.findAll();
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
                // Ako ne postoji u bazi
                zgrada = new Zgrada();
                zgrada.setNaziv(nazivZgrade);
                zgradaDAO.insert(zgrada);
            }
            // Provjera da li sala vec postoji u toj zgradi
            if (salaDAO.existsByNazivAndZgrada(nazivSale, zgrada)) {
                System.out.println("Sala '" + nazivSale + "' vec postoji u zgradi '" + nazivZgrade + "'");//privremeno, treba ispisivati u GUI
                em.getTransaction().rollback();
                return;
            }
            // Kreiraj salu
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


    public void dodajPredmet(String nazivPredmeta, int semestar, String nazivUsmjerenja) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);

        em.getTransaction().begin();

        try {

            // Provjeri da li postoji usmjerenje
            Usmjerenje usmjerenje = usmjerenjeDAO.findByNaziv(nazivUsmjerenja);
            if (usmjerenje == null) {
                System.out.println("Usmjerenje '" + nazivUsmjerenja + "' ne postoji.");
                em.getTransaction().rollback();
                return;
            }


            // Provjeri da li već postoji taj predmet u tom semestru
            Predmet p = predmetDAO.findByNazivISemestar(nazivPredmeta, semestar);
            if (p != null) {
                System.out.println("Predmet već postoji.");
                em.getTransaction().rollback();
                return;
            }

            // Mapper iz DTO u entitet
            Predmet predmet = PredmetMapper.fromDTO(dto);
            predmet.getUsmjerenja().add(usmjerenje);
            predmetDAO.insert(predmet);
            // Kreiraj novi predmet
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

    public void dodajSemestar(Semestar s) {
        em.getTransaction().begin();
        em.persist(s);
        em.getTransaction().commit();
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
    public List<Predmet> filtrirajPredmetePoUsmjerenju(String nazivUsmjerenja) {
        return predmetDAO.findByUsmjerenje(nazivUsmjerenja);
    }

    public List<Predmet> filtrirajPredmetePoSemestru(int semestar) {
        return predmetDAO.findBySemestar(semestar);
    }

}
