package service;

import dto.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import mapper.GrupaMapper;
import mapper.PredmetMapper;
import mapper.SalaMapper;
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
    private SalaDAO salaDAO = new SalaDAO(em);
    private ZgradaDAO zgradaDAO = new ZgradaDAO(em);
    private GrupaDAO grupaDAO = new GrupaDAO(em);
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

        try {
            em.getTransaction().begin();
            if (predmetDAO.isPredmetInUse(naziv, semestar))
                throw new IllegalArgumentException("Nije moguće obrisati predmet '" + naziv + "', u semestru " + semestar + ", jer su za njega zakazani termini.");
            Predmet p = predmetDAO.findByNazivISemestar(naziv, semestar);
            if (p == null) {
                em.getTransaction().rollback();
                return;
            }
            predmetDAO.delete(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void izmijeniPredmet(String stariNaziv, int stariSemestar, String noviNaziv, Integer noviSemestar) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);

        try {
            em.getTransaction().begin();
            Predmet predmetZaIzmjenu = predmetDAO.findByNazivISemestar(stariNaziv, stariSemestar);
            if (predmetZaIzmjenu == null) {
                System.err.println("Predmet koji pokušavate izmijeniti ne postoji.");
                em.getTransaction().rollback();
                return;
            }

            Predmet postojeciPredmet = predmetDAO.findByNazivISemestar(noviNaziv, noviSemestar);

            if (postojeciPredmet != null && !postojeciPredmet.getId().equals(predmetZaIzmjenu.getId())) {
                throw new IllegalStateException("Predmet sa nazivom '" + noviNaziv + "' već postoji u semestru " + noviSemestar + ".");
            }

            if (noviNaziv != null) predmetZaIzmjenu.setNaziv(noviNaziv);
            if (noviSemestar != null) predmetZaIzmjenu.setSemestar(noviSemestar);

            predmetDAO.merge(predmetZaIzmjenu);
            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Greška prilikom izmjene predmeta: " + e.getMessage(), e);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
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

        try {
            em.getTransaction().begin();
            if (usmjerenjeDAO.isUsmjerenjeInUse(naziv))
                throw new IllegalArgumentException("Nije moguće obrisati usmjerenje '" + naziv + ", jer su u njemu aktivni predmeti.");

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
            throw e;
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

        try {
            em.getTransaction().begin();
            if (dao.isSemestarInUse(id))
                throw new IllegalArgumentException("Nije moguće obrisati semestar jer su u njemu aktivni predmeti ili grupe.");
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
            throw e;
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
        return (em.createQuery(
                "SELECT r FROM Raspored r " +
                        "JOIN FETCH r.sala " +
                        "JOIN FETCH r.grupa ",
                Raspored.class
        ).getResultList());
    }

    public List<RasporedDTO> getSviTerminiRasporedaDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Raspored> termini = em.createQuery(
                "SELECT r FROM Raspored r " +
                        "JOIN FETCH r.sala " +
                        "JOIN FETCH r.grupa ",
                Raspored.class
        ).getResultList();

        List<RasporedDTO> dtoList = new ArrayList<>();
        for (Raspored r : termini) {
            RasporedDTO dto = new RasporedDTO();
            dto.setId(r.getId());
            dto.setDan(r.getDan());
            dto.setVrijemePocetka(r.getVrijemePocetka());
            dto.setVrijemeKraja(r.getVrijemeKraja());
            dto.setTipCasa(r.getTipCasa());
            dto.setPredmetId(r.getPredmet() != null ? r.getPredmet().getId() : null);
            dto.setSalaId(r.getSala() != null ? r.getSala().getId() : null);
            dto.setGrupaId(r.getGrupa() != null ? r.getGrupa().getId() : null);
            dto.setNastavnikId(r.getNastavnik() != null ? r.getNastavnik().getId() : null);


            dto.setNazivPredmeta(r.getPredmet() != null ? r.getPredmet().getNaziv() : null);
            dto.setOznakaGrupe(r.getGrupa() != null ? r.getGrupa().getOznaka() : null);
            dto.setNazivSale(r.getSala() != null ? r.getSala().getNaziv() : null);
            dto.setUsernameNastavnika(r.getNastavnik() != null ? r.getNastavnik().getUsername() : null);

            dto.setGrupa(r.getGrupa() != null ? GrupaMapper.toDTO(r.getGrupa()) : null);
            dtoList.add(dto);
        }

        em.close();
        return dtoList;
    }



    public void dodajGrupu(String oznaka, TipGrupe tip, Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO grupaDAO = new GrupaDAO(em);
        PredmetDAO predmetDAO = new PredmetDAO(em);
        SemestarDAO semestarDAO = new SemestarDAO(em);
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);

        Semestar semestar = semestarDAO.findById(semestarId);

        if (semestar != null) {
            Grupa g = new Grupa();
            g.setOznaka(oznaka);
            g.setTip(tip);
            g.setSemestar(semestar);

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

        try {
            em.getTransaction().begin();
            if (grupaDAO.isGrupaInUse(grupaId))
                throw new IllegalArgumentException("Nije moguće obrisati grupu jer su za nju zakazani termini.");
            grupaDAO.deleteById(grupaId);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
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

    public List<Grupa> getGrupeZaSemestar(Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT g FROM Grupa g WHERE g.semestar.id = :sid", Grupa.class)
                    .setParameter("sid", semestarId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Grupa> getGrupeZaPredmet(Integer predmetId) {
        return grupaDAO.findGrupeByPredmetId(predmetId);
    }

    public List<Grupa> getGrupeZaOznakuITipISemestar(String oznaka, TipGrupe tip, Integer semestarId){
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO dao = new GrupaDAO(em);
        return dao.findByOznakaITipISemestar(oznaka, tip, semestarId);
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
                    "SELECT r FROM Raspored r JOIN FETCH r.grupa g WHERE r.dan = :dan AND " +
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
                System.out.println("Zgrada '" + nazivZgrade + "' već postoji.");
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

<<<<<<< HEAD
    public List<Zgrada> getAllZgrade() {
=======

    public void dodajPredmet(String nazivPredmeta, int semestar, String nazivUsmjerenja) {
>>>>>>> 7a0bb0e80a2f868417faa2190433c4dfecb78927
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        try {
<<<<<<< HEAD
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

    public List<Raspored> filtrirajPoNastavniku(String imeNastavnika) {
        EntityManager em = JPAUtil.getEntityManager();
        RasporedDAO dao = new RasporedDAO(em);
        try {
            return dao.findByNastavnik(imeNastavnika);
        } finally {
            em.close();
        }
    }

    public List<Raspored> filtrirajPoPredmetu(String nazivPredmeta) {
        EntityManager em = JPAUtil.getEntityManager();
        RasporedDAO dao = new RasporedDAO(em);
        try {
            return dao.findByPredmet(nazivPredmeta);
        } finally {
            em.close();
        }
    }

    public List<Raspored> filtrirajPoUsmjerenju(String nazivUsmjerenja) {
        EntityManager em = JPAUtil.getEntityManager();
        RasporedDAO dao = new RasporedDAO(em);
        try {
            return dao.findByUsmjerenje(nazivUsmjerenja);
        } finally {
            em.close();
        }
    }

    public List<Raspored> filtrirajPoSali(String nazivSale) {
        EntityManager em = JPAUtil.getEntityManager();
        RasporedDAO dao = new RasporedDAO(em);
        try {
            return dao.findBySala(nazivSale);
        } finally {
            em.close();
        }
    }

    public List<RasporedDTO> filtrirajPoKombinaciji(
            List<Integer> predmetIds,
            List<Integer> nastavnikIds,
            List<Integer> grupaIds,
            List<Integer> semestarIds,
            List<TipGrupe> tipoviCasa,
            List<Integer> godineIds,
            List<Integer> usmjerenjeIds,
            List<Integer> zgradaIds,
            List<Integer> salaIds
    ) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder sb = new StringBuilder("SELECT DISTINCT r FROM Raspored r " +
                    "JOIN r.grupa g " +
                    "JOIN g.semestar s " +
                    "JOIN r.predmet p ");

            // Dodaj join prema usmjerenjima samo ako je potrebno
            if (usmjerenjeIds != null && !usmjerenjeIds.isEmpty()) {
                sb.append("JOIN p.usmjerenja u ");
            }

            sb.append("WHERE 1=1 ");

            if (predmetIds != null && !predmetIds.isEmpty()) {
                sb.append("AND r.predmet.id IN :predmetIds ");
            }
            if (nastavnikIds != null && !nastavnikIds.isEmpty()) {
                sb.append("AND r.nastavnik.id IN :nastavnikIds ");
            }
            if (grupaIds != null && !grupaIds.isEmpty()) {
                sb.append("AND g.id IN :grupaIds ");
            }
            if (semestarIds != null && !semestarIds.isEmpty()) {
                sb.append("AND s.id IN :semestarIds ");
            }
            if (tipoviCasa != null && !tipoviCasa.isEmpty()) {
                sb.append("AND r.tipCasa IN :tipoviCasa ");
            }
            if (zgradaIds != null && !zgradaIds.isEmpty()) {
                sb.append("AND r.sala.zgrada.id IN :zgradaIds ");
            }
            if (salaIds != null && !salaIds.isEmpty()) {
                sb.append("AND r.sala.id IN :salaIds ");
            }
            if (godineIds != null && !godineIds.isEmpty()) {
                sb.append("AND s.akademska_godina IN :godineIds ");
            }
            if (usmjerenjeIds != null && !usmjerenjeIds.isEmpty()) {
                sb.append("AND u.id IN :usmjerenjeIds ");
            }

            TypedQuery<Raspored> query = em.createQuery(sb.toString(), Raspored.class);

            if (predmetIds != null && !predmetIds.isEmpty()) {
                query.setParameter("predmetIds", predmetIds);
            }
            if (nastavnikIds != null && !nastavnikIds.isEmpty()) {
                query.setParameter("nastavnikIds", nastavnikIds);
            }
            if (grupaIds != null && !grupaIds.isEmpty()) {
                query.setParameter("grupaIds", grupaIds);
            }
            if (semestarIds != null && !semestarIds.isEmpty()) {
                query.setParameter("semestarIds", semestarIds);
            }
            if (tipoviCasa != null && !tipoviCasa.isEmpty()) {
                query.setParameter("tipoviCasa", tipoviCasa);
            }
            if (zgradaIds != null && !zgradaIds.isEmpty()) {
                query.setParameter("zgradaIds", zgradaIds);
            }
            if (salaIds != null && !salaIds.isEmpty()) {
                query.setParameter("salaIds", salaIds);
            }
            if (godineIds != null && !godineIds.isEmpty()) {
                query.setParameter("godineIds", godineIds);
            }
            if (usmjerenjeIds != null && !usmjerenjeIds.isEmpty()) {
                query.setParameter("usmjerenjeIds", usmjerenjeIds);
            }

            List<Raspored> rezultati = query.getResultList();

            // Mapiranje u DTO
            return rezultati.stream().map(r -> {
                RasporedDTO dto = new RasporedDTO();
                dto.setId(r.getId());
                dto.setDan(r.getDan());
                dto.setVrijemePocetka(r.getVrijemePocetka());
                dto.setVrijemeKraja(r.getVrijemeKraja());
                dto.setTipCasa(r.getTipCasa());

                dto.setPredmetId(r.getPredmet().getId());
                dto.setNastavnikId(r.getNastavnik().getId());
                dto.setGrupaId(r.getGrupa().getId());
                dto.setSalaId(r.getSala().getId());

                dto.setNazivPredmeta(r.getPredmet().getNaziv());
                dto.setOznakaGrupe(r.getGrupa().getOznaka());
                dto.setNazivSale(r.getSala().getNaziv());

                dto.setGrupa(GrupaMapper.toDTO(r.getGrupa()));
                dto.setGrupaId(r.getGrupa().getId());
                dto.setOznakaGrupe(r.getGrupa().getOznaka());
                return dto;
            }).toList();

=======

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
>>>>>>> 7a0bb0e80a2f868417faa2190433c4dfecb78927
        } finally {
            em.close();
        }
    }


    public List<PredmetDTO> getSviPredmetiDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Predmet> predmeti = em.createQuery("SELECT p FROM Predmet p", Predmet.class).getResultList();
        List<PredmetDTO> dtoList = new ArrayList<>();
        for (Predmet p : predmeti) {
            PredmetDTO dto = new PredmetDTO();
            dto.setId(p.getId());
            dto.setNaziv(p.getNaziv());
            dtoList.add(dto);
        }
        return dtoList;
    }

    public List<NastavnikDTO> getSviNastavniciDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Nastavnik> nastavnici = em.createQuery("SELECT n FROM Nastavnik n", Nastavnik.class).getResultList();
        List<NastavnikDTO> dtoList = new ArrayList<>();
        for (Nastavnik n : nastavnici) {
            NastavnikDTO dto = new NastavnikDTO();
            dto.setId(n.getId());
            dto.setUsername(n.getUsername());
        }
        return dtoList;
    }

    public List<GrupaDTO> getSveGrupeDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Grupa> grupe = em.createQuery("SELECT g FROM Grupa g JOIN FETCH g.semestar", Grupa.class).getResultList();
        List<GrupaDTO> dtoList = new ArrayList<>();
        for (Grupa g : grupe) {
            GrupaDTO dto = new GrupaDTO();
            dto.setId(g.getId());
            dto.setOznaka(g.getOznaka());
            dto.setTip(g.getTip());
            dto.setSemestar(g.getSemestar());
            dtoList.add(dto);
        }
        return dtoList;
    }

    public String getNazivPredmetaById(Integer predmetId) {
        if (predmetId == null) return "";
        EntityManager em = JPAUtil.getEntityManager();
        try {
            model.Predmet predmet = em.find(model.Predmet.class, predmetId);
            return predmet != null ? predmet.getNaziv() : "";
        } finally {
            em.close();
        }
    }

    public String getNazivSaleById(Integer salaId) {
        if (salaId == null) return "";
        EntityManager em = JPAUtil.getEntityManager();
        try {
            model.Sala sala = em.find(model.Sala.class, salaId);
            return sala != null ? sala.getNaziv() : "";
        } finally {
            em.close();
        }
    }

    public String getOznakaGrupeById(Integer grupaId) {
        if (grupaId == null) return "";
        EntityManager em = JPAUtil.getEntityManager();
        try {
            model.Grupa grupa = em.find(model.Grupa.class, grupaId);
            return grupa != null ? grupa.getOznaka() : "";
        } finally {
            em.close();
        }
    }

    public PredmetDTO findPredmetById(Integer id) {
        if (id == null) return null;
        Predmet predmet = predmetDAO.findId(id);
        if (predmet == null) return null;
        return PredmetMapper.toDTO(predmet);
    }

    public SalaDTO findSalaById(Integer id) {
        if (id == null) return null;
        Sala sala = salaDAO.findById(id);
        if (sala == null) return null;
        return SalaMapper.toDTO(sala);
    }

    public GrupaDTO findGrupaById(Integer id) {
        if (id == null) return null;
        Grupa grupa = grupaDAO.findById(id);
        if (grupa == null) return null;
        return GrupaMapper.toDTO(grupa);
    }

    public List<model.Grupa> getGrupeZaPredmete(List<Integer> predmetIds) {
        if (predmetIds == null || predmetIds.isEmpty()) {
            return getSveGrupe();
        }
        return grupaDAO.findGrupeByPredmetIds(predmetIds);
    }

    public List<Nastavnik> getNastavniciZaPredmet(Integer predmetId) {
        if (predmetId == null) {
            return List.of();
        }
        return nastavnikDAO.findNastavniciByPredmetId(predmetId);
    }

    public List<Integer> getSveGodineStudija() {
        List<Integer> godine = new ArrayList<>();
        EntityManager em = JPAUtil.getEntityManager();
        SemestarDAO dao = new SemestarDAO(em);
        List<Semestar> semestri = dao.findAll();
        for(Semestar s: semestri){
            godine.add(s.getAkademskaGodina());
        }
        return godine;
    }

    public void azurirajTermin(Raspored termin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(termin);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
        } finally {
            em.close();
        }
    }

    public void izbrisiTermin(Raspored termin) {
        EntityManager em = JPAUtil.getEntityManager();
        RasporedDAO dao = new RasporedDAO(em);
        try {
            em.getTransaction().begin();

            Raspored managedTermin = em.find(Raspored.class, termin.getId());
            if (managedTermin != null) {
                dao.delete(managedTermin);
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void izbrisiSalu(String nazivZgrade, String nazivSale) {
        salaDAO.izbrisiSalu(nazivZgrade, nazivSale);
    }

    public void izmijeniSalu(String nazivZgrade, String stariNaziv, String noviNaziv) {
        salaDAO.izmijeniSalu(nazivZgrade, stariNaziv, noviNaziv);
    }


    public boolean zgradaExists(String naziv) {
        return zgradaDAO.zgradaExists(naziv);
    }

    public boolean salaExists(String nazivZgrade, String nazivSale) {
        return salaDAO.salaExists(nazivZgrade, nazivSale);
    }

    public void izbrisiZgraduPoNazivu(String naziv) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);

        try {
            em.getTransaction().begin();

            if (zgradaDAO.isZgradaInUse(naziv)) {
                throw new IllegalStateException("Nije moguće obrisati zgradu '" + naziv + "', jer postoje zakazani termini u njenim salama.");
            }

            zgradaDAO.deleteByNaziv(naziv);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void izbrisiSaluPoNazivu(String naziv) {
        EntityManager em = JPAUtil.getEntityManager();
        SalaDAO salaDAO = new SalaDAO(em);

        try {
            em.getTransaction().begin();

            if (salaDAO.isSalaInUse(naziv)) {
                throw new IllegalStateException("Nije moguće obrisati salu '" + naziv + "', jer u njoj postoje zakazani termini.");
            }

            salaDAO.deleteByNaziv(naziv);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
