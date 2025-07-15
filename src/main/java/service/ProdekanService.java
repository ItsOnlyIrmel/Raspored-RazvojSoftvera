package service;

import dto.GrupaDTO;
import dto.PredmetDTO;
import dto.UsmjerenjeDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import mapper.PredmetMapper;
import mapper.UsmjerenjeMapper;
import model.*;
import dao.*;
import util.JPAUtil;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ProdekanService {

    private EntityManager em = JPAUtil.getEntityManager();
    private PredmetDAO predmetDAO = new PredmetDAO(em);
    private UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);
    private NastavnikDAO nastavnikDAO = new NastavnikDAO(em);

    public List<Predmet> getAllPredmeti() {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO dao = new PredmetDAO(em);
        try {
            PredmetDAO predmetDAO = new PredmetDAO(em);
            return new ArrayList<>(dao.findAll());
        } finally {
            em.close();
        }
    }

    public List<UsmjerenjeDTO> getAllUsmjerenja() {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO dao = new UsmjerenjeDAO(em);
        try {
            List<Usmjerenje> entiteti = dao.findAll();
            List<UsmjerenjeDTO> dtos = new ArrayList<>();
            for (Usmjerenje u : entiteti) {
                dtos.add(UsmjerenjeMapper.toDTO(u));
            }
            return dtos;
        } finally {
            em.close();
        }
    }


    public List<UsmjerenjeDTO> getUsmjerenjaZaPredmet(Integer predmetId) {
        EntityManager em = JPAUtil.getEntityManager();
        Predmet predmet = em.find(Predmet.class, predmetId);
        if (predmet != null) {
            return predmet.getUsmjerenja().stream()
                    .map(UsmjerenjeMapper::toDTO)
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public void dodajPredmet(PredmetDTO dto, String nazivUsmjerenja) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);

        em.getTransaction().begin();

        try {
            Usmjerenje usmjerenje = usmjerenjeDAO.findByNaziv(nazivUsmjerenja);
            if (usmjerenje == null) {
                em.getTransaction().rollback();
                return;
            }
            Predmet postojeci = predmetDAO.findByNazivISemestar(dto.getNaziv(), dto.getSemestar());
            if (postojeci != null) {
                em.getTransaction().rollback();
                return;
            }
            Predmet predmet = PredmetMapper.fromDTO(dto);
            predmet.getUsmjerenja().add(usmjerenje);
            predmetDAO.insert(predmet);
            em.getTransaction().commit();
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
                em.getTransaction().rollback();
                return;
            }
            predmetDAO.delete(p);
            em.getTransaction().commit();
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
                em.getTransaction().rollback();
                return;
            }
            if (noviNaziv != null) p.setNaziv(noviNaziv);
            if (noviSemestar != null) p.setSemestar(noviSemestar);

            predmetDAO.merge(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public List<PredmetDTO> filtrirajPredmetePoUsmjerenju(String nazivUsmjerenja) {
        return predmetDAO.findByUsmjerenje(nazivUsmjerenja).stream().map(PredmetMapper::toDTO).collect(Collectors.toList());
    }

    public List<PredmetDTO> filtrirajPredmetePoSemestru(int semestar) {
        return predmetDAO.findBySemestar(semestar).stream().map(PredmetMapper::toDTO).collect(Collectors.toList());
    }

    public void poveziPredmetIUsmjerenje(Integer predmetId, Integer usmjerenjeId) {
        EntityManager em = JPAUtil.getEntityManager();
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

    public void ukloniPovezanostPredmetUsmjerenje(Integer predmetId, Integer usmjerenjeId) {
        EntityManager em = JPAUtil.getEntityManager();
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

    public void dodajSemestar(Semestar semestar) {
        EntityManager em = JPAUtil.getEntityManager();
        SemestarDAO dao = new SemestarDAO(em);

        em.getTransaction().begin();
        try {
            Semestar postoji = dao.findByBroj(semestar.getBroj());
            if (postoji != null) {
                System.out.println("Semestar već postoji.");
                em.getTransaction().rollback();
                return;
            }

            dao.insert(semestar);
            em.getTransaction().commit();
            System.out.println("Semestar dodan.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izmijeniSemestar(Semestar semestar) {
        if (semestar.getId() == null) {
            throw new IllegalArgumentException("ID semestra mora biti postavljen za ažuriranje.");
        }
        EntityManager em = JPAUtil.getEntityManager();
        SemestarDAO dao = new SemestarDAO(em);

        em.getTransaction().begin();
        try {
            Semestar postojeci = dao.findById(semestar.getId());
            if (postojeci == null) {
                System.out.println("Semestar nije pronađen.");
                em.getTransaction().rollback();
                return;
            }

            postojeci.setTip(semestar.getTip());
            postojeci.setAkademskaGodina(semestar.getAkademskaGodina());
            postojeci.setBroj(semestar.getBroj());

            dao.update(postojeci);

            em.getTransaction().commit();
            System.out.println("Semestar ažuriran.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void obrisiSemestar(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        SemestarDAO dao = new SemestarDAO(em);

        em.getTransaction().begin();
        try {
            Semestar semestar = dao.findById(id);
            if (semestar == null) {
                System.out.println("Semestar nije pronađen.");
                em.getTransaction().rollback();
                return;
            }

            dao.delete(semestar);

            em.getTransaction().commit();
            System.out.println("Semestar obrisan.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public List<Usmjerenje> getSvaUsmjerenja() {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO dao = new UsmjerenjeDAO(em);

        try {
            return dao.findAll();
        } finally {
            em.close();
        }
    }

    public List<Semestar> getSviSemestri() {
        EntityManager em = JPAUtil.getEntityManager();
        SemestarDAO dao = new SemestarDAO(em);

        try {
            return dao.findAll();
        } finally {
            em.close();
        }
    }

    public List<Zgrada> getSveZgrade() {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO dao = new ZgradaDAO(em);

        try {
            return dao.findAll();
        } finally {
            em.close();
        }
    }

    public List<Sala> getSveSale() {
        EntityManager em = JPAUtil.getEntityManager();
        SalaDAO dao = new SalaDAO(em);

        try {
            return dao.findAll();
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

    public List<Raspored> getSviTerminiRasporeda() {
        EntityManager em = JPAUtil.getEntityManager();
        return em.createQuery(
                "SELECT r FROM Raspored r " +
                        "JOIN FETCH r.sala " +
                        "JOIN FETCH r.grupa " +
                        "JOIN FETCH r.nastavnik",
                Raspored.class
        ).getResultList();
    }

    public void dodajGrupu(String oznaka, TipGrupe tip, Integer predmetId, Integer semestarId, Integer nastavnikId) {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO grupaDAO = new GrupaDAO(em);
        PredmetDAO predmetDAO = new PredmetDAO(em);
        SemestarDAO semestarDAO = new SemestarDAO(em);
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);

        Predmet predmet = predmetDAO.findId(predmetId);
        Semestar semestar = semestarDAO.findById(semestarId);
        Nastavnik nastavnik = nastavnikDAO.findById(nastavnikId);

        if (predmet != null && semestar != null && nastavnik != null) {
            Grupa g = new Grupa();
            g.setOznaka(oznaka);
            g.setTip(tip);
            g.setPredmet(predmet);
            g.setSemestar(semestar);
            g.setNastavnik(nastavnik);

            em.getTransaction().begin();
            try {
                grupaDAO.insert(g);
                em.getTransaction().commit();
            } catch (Exception e) {
                em.getTransaction().rollback();
                e.printStackTrace();
            } finally {
                em.close();
            }
        }
    }

    public void obrisiGrupu(int grupaId) {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO grupaDAO = new GrupaDAO(em);

        em.getTransaction().begin();
        try {
            grupaDAO.deleteById(grupaId);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izmijeniGrupu(Grupa grupa) {
        if (grupa.getId() == null) {
            throw new IllegalArgumentException("ID grupe mora biti postavljen za ažuriranje.");
        }
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO dao = new GrupaDAO(em);

        em.getTransaction().begin();
        try {
            Grupa postojeca = dao.findById(grupa.getId());
            if (postojeca == null) {
                System.out.println("Grupa nije pronađena.");
                em.getTransaction().rollback();
                return;
            }
            postojeca.setOznaka(grupa.getOznaka());
            postojeca.setTip(grupa.getTip());
            postojeca.setPredmet(grupa.getPredmet());
            postojeca.setNastavnik(grupa.getNastavnik());
            postojeca.setSemestar(grupa.getSemestar());

            dao.update(postojeca);

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
    public List<Nastavnik> getSviNastavnici() {
        EntityManager em = JPAUtil.getEntityManager();
        NastavnikDAO dao = new NastavnikDAO(em);

        try {
            return dao.findAll();
        } finally {
            em.close();
        }
    }

    public List<Grupa> getSveGrupe() {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO dao = new GrupaDAO(em);

        try {
            return dao.findAll();
        } finally {
            em.close();
        }
    }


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
        RasporedDAO dao = new RasporedDAO(em);
        PredmetDAO predmetDAO = new PredmetDAO(em);
        SalaDAO salaDAO = new SalaDAO(em);
        GrupaDAO grupaDAO = new GrupaDAO(em);
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);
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
            r.setPredmet(predmetDAO.findId(predmetId));
            r.setSala(salaDAO.findById(salaId));
            r.setGrupa(grupaDAO.findById(grupaId));
            r.setNastavnik(nastavnikDAO.findById(nastavnikId));

            dao.insert(r);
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
            if (zgrada == null) {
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

    public List<Zgrada> getAllZgrade() {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        try {
            return zgradaDAO.findAll();
        } finally {
            em.close();
        }
    }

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


}
