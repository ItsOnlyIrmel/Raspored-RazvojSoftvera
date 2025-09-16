package service;

import dto.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import mapper.GrupaMapper;
import mapper.PredmetMapper;
import mapper.SalaMapper;
import mapper.UsmjerenjeMapper;
import model.*;
import dao.*;
import util.JPAUtil;
import util.PasswordUtil;

import javax.swing.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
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

    public Usmjerenje getUsmjerenjeByNaziv(String naziv) {
        if (naziv == null || naziv.isBlank()) {
            return null;
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Usmjerenje> query = em.createQuery(
                    "SELECT u FROM Usmjerenje u WHERE u.naziv = :naziv", Usmjerenje.class);
            query.setParameter("naziv", naziv);

            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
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
            Predmet postojeci = predmetDAO.findByNazivISemestar(dto.getNaziv(), dto.getSemestar().getBroj());
            if (postojeci != null) {
                em.getTransaction().rollback();
                throw new RuntimeException("Predmet '" + postojeci.getNaziv() + "' vec postoji.");
            }
            Predmet predmet = PredmetMapper.fromDTO(dto);
            predmet.getUsmjerenja().add(usmjerenje);
            predmetDAO.insert(predmet);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void izbrisiPredmet(String naziv, Semestar semestar) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);

        try {
            em.getTransaction().begin();
            if (predmetDAO.isPredmetInUse(naziv, semestar.getBroj()))
                throw new IllegalArgumentException("Nije moguće obrisati predmet '" + naziv + "', u semestru " + semestar.getBroj() + ", jer su za njega zakazani termini.");
            Predmet p = predmetDAO.findByNazivISemestar(naziv, semestar.getBroj());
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

    public void izmijeniPredmet(String stariNaziv, Semestar stariSemestar, String noviNaziv, Semestar noviSemestar) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO predmetDAO = new PredmetDAO(em);

        try {
            em.getTransaction().begin();
            Predmet predmetZaIzmjenu = predmetDAO.findByNazivISemestar(stariNaziv, stariSemestar.getBroj());
            if (predmetZaIzmjenu == null) {
                System.err.println("Predmet koji pokušavate izmijeniti ne postoji.");
                em.getTransaction().rollback();
                return;
            }

            Predmet postojeciPredmet = predmetDAO.findByNazivISemestar(noviNaziv, noviSemestar.getBroj());

            if (postojeciPredmet != null && !postojeciPredmet.getId().equals(predmetZaIzmjenu.getId())) {
                throw new IllegalStateException("Predmet sa nazivom '" + noviNaziv + "' već postoji u semestru " + noviSemestar.getBroj() + ".");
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
                em.getTransaction().rollback();
                throw new RuntimeException("Usmjerenje već postoji.");
            }

            Usmjerenje u = new Usmjerenje();
            u.setNaziv(naziv);
            dao.insert(u);

            em.getTransaction().commit();
            System.out.println("Usmjerenje dodano.");
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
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

    public void izmijeniUsmjerenje(Integer usmjerenjeId, String noviNaziv) {
        EntityManager em = JPAUtil.getEntityManager();
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);

        try {
            em.getTransaction().begin();

            Usmjerenje u = em.find(Usmjerenje.class, usmjerenjeId);
            if (u == null) {
                em.getTransaction().rollback();
                throw new IllegalArgumentException("Usmjerenje sa ID " + usmjerenjeId + " ne postoji.");
            }
            Long count = em.createQuery(
                            "SELECT COUNT(um) FROM Usmjerenje um WHERE lower(um.naziv) = :naziv AND um.id <> :id",
                            Long.class)
                    .setParameter("naziv", noviNaziv.toLowerCase())
                    .setParameter("id", usmjerenjeId)
                    .getSingleResult();

            if (count > 0) {
                em.getTransaction().rollback();
                throw new IllegalArgumentException("Usmjerenje sa nazivom '" + noviNaziv + "' već postoji.");
            }

            u.setNaziv(noviNaziv);
            usmjerenjeDAO.merge(u);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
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
        em.clear();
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


    public void dodajGrupu(String oznaka, TipGrupe tip, Integer semestarId, Integer nastavnikId, Integer predmetId, Integer brojStudenata) {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO grupaDAO = new GrupaDAO(em);
        PredmetDAO predmetDAO = new PredmetDAO(em);
        SemestarDAO semestarDAO = new SemestarDAO(em);
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);

        Semestar semestar = semestarDAO.findById(semestarId);
        Nastavnik nastavnik = nastavnikDAO.findById(nastavnikId);
        Predmet predmet = predmetDAO.findId(predmetId);

        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(g) FROM Grupa g WHERE g.oznaka = :oznaka", Long.class
        );
        query.setParameter("oznaka", oznaka);

        Long count = query.getSingleResult();
        if (count > 0) {
            throw new RuntimeException("Grupa sa oznakom '" + oznaka + "' već postoji. ");
        }

        if (semestar != null && nastavnik != null && predmet != null) {
            Grupa g = new Grupa();
            g.setOznaka(oznaka);
            g.setTip(tip);
            g.setSemestar(semestar);
            g.setPredmet(predmet);
            g.setNastavnik(nastavnik);
            g.setBrojStudenata(brojStudenata);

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

    public void izmijeniGrupu(GrupaDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Grupa grupaIzBaze = em.find(Grupa.class, dto.getId());

            if (grupaIzBaze == null) {
                throw new RuntimeException("Grupa sa ID " + dto.getId() + " ne postoji.");
            }

            TypedQuery<Long> query = em.createQuery(
                    "SELECT count(g) FROM Grupa g WHERE g.predmet = :predmet AND g.oznaka = :oznaka AND g.id != :id", Long.class);
            query.setParameter("predmet", dto.getPredmet());
            query.setParameter("oznaka", dto.getOznaka());
            query.setParameter("id", dto.getId());
            if (query.getSingleResult() > 0) {
                throw new RuntimeException("Grupa sa oznakom '" + dto.getOznaka() + "' već postoji za ovaj predmet.");
            }

            grupaIzBaze.setOznaka(dto.getOznaka());
            grupaIzBaze.setTip(dto.getTip());
            grupaIzBaze.setBrojStudenata(dto.getBrojStudenata());
            grupaIzBaze.setNastavnik(dto.getNastavnik());

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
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

    public List<Grupa> getGrupeZaOznakuITipISemestar(String oznaka, TipGrupe tip, Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        GrupaDAO dao = new GrupaDAO(em);
        return dao.findByOznakaITipISemestar(oznaka, tip, semestarId);
    }

    public void dodajTerminURaspored(Integer predmetId, Integer salaId, Integer grupaId, Integer nastavnikId,
                                     String dan, LocalTime pocetak, LocalTime kraj, TipGrupe tipCasa, int akademskaGodina) {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Sala sala = em.find(Sala.class, salaId);
            Nastavnik nastavnik = em.find(Nastavnik.class, nastavnikId);
            Grupa grupa = em.find(Grupa.class, grupaId);
            Predmet predmet = em.find(Predmet.class, predmetId);

            if (sala == null || nastavnik == null || grupa == null || predmet == null) {
                throw new RuntimeException("Jedan od proslijeđenih ID-jeva nije validan.");
            }
            String konfliktUpit = "SELECT r FROM Raspored r JOIN r.grupa g " +
                    "WHERE r.akademskaGodina = :godina " +
                    "AND g.semestar.naziv = :semestarNaziv " +
                    "AND r.dan = :dan " +
                    "AND r.vrijeme_pocetka < :kraj AND r.vrijeme_kraja > :pocetak " +
                    "AND (r.sala.id = :salaId OR r.nastavnik.id = :nastId OR r.grupa.id = :grupaId)";

            TypedQuery<Raspored> query = em.createQuery(konfliktUpit, Raspored.class);
            query.setParameter("godina", akademskaGodina);
            query.setParameter("semestarNaziv", grupa.getSemestar().getNaziv());
            query.setParameter("dan", dan);
            query.setParameter("pocetak", pocetak);
            query.setParameter("kraj", kraj);
            query.setParameter("salaId", salaId);
            query.setParameter("nastId", nastavnikId);
            query.setParameter("grupaId", grupaId);

            List<Raspored> konfliktiRaspored = query.getResultList();
            if (!konfliktiRaspored.isEmpty()) {
                Raspored postojeci = konfliktiRaspored.get(0);
                String poruka = String.format("Konflikt! Termin se preklapa sa postojećim stalnim terminom za '%s' (%s) od %s do %s.",
                        postojeci.getPredmet().getNaziv(), postojeci.getGrupa().getOznaka(),
                        postojeci.getVrijemePocetka(), postojeci.getVrijemeKraja());
                throw new RuntimeException(poruka);
            }

            LocalDate[] graniceSemestra = getGraniceSemestra(akademskaGodina, grupa.getSemestar());
            String jpqlRezervacije = "SELECT r FROM Rezervacija r WHERE r.datum BETWEEN :pocetakSemestra AND :krajSemestra " +
                    "AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj) " +
                    "AND (r.sala.id = :salaId OR r.nastavnik.id = :nastId)";

            TypedQuery<Rezervacija> rezQuery = em.createQuery(jpqlRezervacije, Rezervacija.class);
            rezQuery.setParameter("pocetakSemestra", graniceSemestra[0]);
            rezQuery.setParameter("krajSemestra", graniceSemestra[1]);
            rezQuery.setParameter("pocetak", pocetak);
            rezQuery.setParameter("kraj", kraj);
            rezQuery.setParameter("salaId", salaId);
            rezQuery.setParameter("nastId", nastavnikId);

            List<Rezervacija> potencijalniKonflikti = rezQuery.getResultList();

            DayOfWeek danTermina = konvertujDan(dan);
            for (Rezervacija rez : potencijalniKonflikti) {
                if (rez.getDatum().getDayOfWeek() == danTermina) {
                    String poruka = String.format("Konflikt! Termin se preklapa sa postojećom rezervacijom (%s) na dan %s od %s do %s.",
                            rez.getSvrha(), rez.getDatum(), rez.getVrijemePocetka(), rez.getVrijemeKraja());
                    throw new RuntimeException(poruka);
                }
            }

            Raspored novoPravilo = new Raspored();
            novoPravilo.setDan(dan);
            novoPravilo.setVrijemePocetka(pocetak);
            novoPravilo.setVrijemeKraja(kraj);
            novoPravilo.setTipCasa(tipCasa);
            novoPravilo.setPredmet(predmet);
            novoPravilo.setSala(sala);
            novoPravilo.setGrupa(grupa);
            novoPravilo.setNastavnik(nastavnik);
            novoPravilo.setAkademskaGodina(akademskaGodina);

            em.persist(novoPravilo);
            em.getTransaction().commit();

        } catch (RuntimeException e) {
            if (em.getTransaction() != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    private DayOfWeek konvertujDan(String danString) {
        if (danString == null) return null;
        switch (danString.toUpperCase()) {
            case "PONEDJELJAK": return DayOfWeek.MONDAY;
            case "UTORAK": return DayOfWeek.TUESDAY;
            case "SRIJEDA": return DayOfWeek.WEDNESDAY;
            case "ČETVRTAK": return DayOfWeek.THURSDAY;
            case "PETAK": return DayOfWeek.FRIDAY;
            case "SUBOTA": return DayOfWeek.SATURDAY;
            default: return null;
        }
    }

    private LocalDate[] getGraniceSemestra(int akademskaGodina, Semestar semestar) {
        LocalDate pocetak, kraj;

        if (semestar.getNaziv().equalsIgnoreCase("Zimski")) {
            pocetak = LocalDate.of(akademskaGodina, 10, 1);
            kraj = LocalDate.of(akademskaGodina + 1, 1, 31);
        } else {
            pocetak = LocalDate.of(akademskaGodina + 1, 2, 15);
            kraj = LocalDate.of(akademskaGodina + 1, 5, 31);
        }
        return new LocalDate[]{pocetak, kraj};
    }
    public void dodajZgradu(String nazivZgrade) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        em.getTransaction().begin();

        try {
            Zgrada zgrada = zgradaDAO.findByNaziv(nazivZgrade);

            if (zgrada != null) {
                em.getTransaction().rollback();
                throw new RuntimeException("Zgrada '" + nazivZgrade + "' već postoji.");
            }

            zgrada = new Zgrada();
            zgrada.setNaziv(nazivZgrade);
            zgradaDAO.insert(zgrada);

            em.getTransaction().commit();
            System.out.println("Zgrada dodana: " + nazivZgrade);
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void izbrisiZgradu(Integer zgradaId) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Zgrada z = em.find(Zgrada.class, zgradaId);
            if (z == null) {
                System.out.println("Zgrada sa ID " + zgradaId + " ne postoji.");
                tx.rollback();
                return;
            }

            em.remove(z);
            tx.commit();
            System.out.println("Zgrada obrisana.");
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void dodajZgraduISalu(SalaDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        SalaDAO salaDAO = new SalaDAO(em);
        em.getTransaction().begin();

        try {
            Zgrada zgrada = zgradaDAO.findById(dto.getZgradaId());
            // Provjera da li sala vec postoji u toj zgradi
            if (salaDAO.existsByNazivAndZgrada(dto.getNaziv(), zgrada, dto.getKapacitet())) {
                em.getTransaction().rollback();
                throw new RuntimeException("Sala '" + dto.getNaziv() + "' vec postoji u zgradi '" + zgrada.getNaziv() + "'");
            }
            // Kreiraj salu
            Sala sala = new Sala();
            sala.setNaziv(dto.getNaziv());
            sala.setZgrada(zgrada);
            sala.setKapacitet(dto.getKapacitet());
            salaDAO.insert(sala);

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw new RuntimeException(e.getMessage());
        } finally {
            em.close();
        }
    }

    public void izbrisiSalu(Integer salaId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Sala salaZaBrisanje = em.find(Sala.class, salaId);
            if (salaZaBrisanje == null) {
                throw new RuntimeException("Sala sa ID-om " + salaId + " ne postoji.");
            }

            TypedQuery<Long> rasporedQuery = em.createQuery(
                    "SELECT COUNT(r) FROM Raspored r WHERE r.sala.id = :salaId", Long.class);
            rasporedQuery.setParameter("salaId", salaId);
            if (rasporedQuery.getSingleResult() > 0) {
                throw new RuntimeException("Sala se koristi u " + rasporedQuery.getSingleResult() + " termina u rasporedu i ne može biti obrisana.");
            }

            TypedQuery<Long> rezervacijaQuery = em.createQuery(
                    "SELECT COUNT(r) FROM Rezervacija r WHERE r.sala.id = :salaId", Long.class);
            rezervacijaQuery.setParameter("salaId", salaId);
            if (rezervacijaQuery.getSingleResult() > 0) {
                throw new RuntimeException("Sala se koristi za rezervacije i ne može biti obrisana.");
            }

            em.remove(salaZaBrisanje);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e.getMessage());
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public void izmijeniSalu(Integer salaId, String noviNaziv) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            TypedQuery<Sala> query = em.createQuery(
                    "SELECT s FROM Sala s WHERE s.naziv = :noviNaziv AND s.id != :salaId", Sala.class);
            query.setParameter("noviNaziv", noviNaziv);
            query.setParameter("salaId", salaId);

            if (!query.getResultList().isEmpty()) {
                throw new RuntimeException("Greška: Sala sa nazivom '" + noviNaziv + "' već postoji.");
            }

            Sala salaZaIzmjenu = em.find(Sala.class, salaId);
            if (salaZaIzmjenu == null) {
                throw new RuntimeException("Greška: Sala koju pokušavate izmijeniti ne postoji.");
            }

            salaZaIzmjenu.setNaziv(noviNaziv);
            em.merge(salaZaIzmjenu);

            em.getTransaction().commit();
            System.out.println("Sala ažurirana.");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e.getMessage());
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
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

    public List<Raspored> filtrirajPoNastavniku(String imeNastavnika) {
        EntityManager em = JPAUtil.getEntityManager();
        RasporedDAO dao = new RasporedDAO(em);
        NastavnikDAO ndao = new NastavnikDAO(em);
        Nastavnik n = ndao.findByUsername(imeNastavnika);
        try {
            return dao.findByNastavnik(n.getId());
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

    public List<Raspored> filtrirajPoKombinaciji(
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
                    "LEFT JOIN FETCH r.nastavnik n " +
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
            return rezultati;

        } finally {
            em.close();
        }
    }

    public List<Rezervacija> filtrirajRezervacije(
            List<String> svrhe,
            List<Integer> nastavnikIds,
            List<Integer> zgradaIds,
            List<Integer> salaIds
    ) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder sb = new StringBuilder("SELECT DISTINCT r FROM Rezervacija r " +
                    "LEFT JOIN FETCH r.nastavnik n " +
                    "LEFT JOIN FETCH r.sala s " +
                    "LEFT JOIN FETCH s.zgrada z ");

            sb.append("WHERE 1=1 ");

            if (svrhe != null && !svrhe.isEmpty()) {
                sb.append("AND r.svrha IN :svrhe ");
            }
            if (nastavnikIds != null && !nastavnikIds.isEmpty()) {
                sb.append("AND n.id IN :nastavnikIds ");
            }
            if (zgradaIds != null && !zgradaIds.isEmpty()) {
                sb.append("AND z.id IN :zgradaIds ");
            }
            if (salaIds != null && !salaIds.isEmpty()) {
                sb.append("AND s.id IN :salaIds ");
            }

            TypedQuery<Rezervacija> query = em.createQuery(sb.toString(), Rezervacija.class);

            if (svrhe != null && !svrhe.isEmpty()) {
                query.setParameter("svrhe", svrhe);
            }
            if (nastavnikIds != null && !nastavnikIds.isEmpty()) {
                query.setParameter("nastavnikIds", nastavnikIds);
            }
            if (zgradaIds != null && !zgradaIds.isEmpty()) {
                query.setParameter("zgradaIds", zgradaIds);
            }
            if (salaIds != null && !salaIds.isEmpty()) {
                query.setParameter("salaIds", salaIds);
            }

            return query.getResultList();

        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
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

    public List<Integer> getSveGodineStudija() {
        List<Integer> godine = new ArrayList<>();
        EntityManager em = JPAUtil.getEntityManager();
        SemestarDAO dao = new SemestarDAO(em);
        List<Semestar> semestri = dao.findAll();
        for (Semestar s : semestri) {
            godine.add(s.getAkademskaGodina());
        }
        return godine;
    }

    public void izbrisiSalu(String nazivZgrade, String nazivSale) {
        salaDAO.izbrisiSalu(nazivZgrade, nazivSale);
    }

    public void izmijeniSalu(Integer salaId, String noviNaziv, Integer noviKapacitet) {
        salaDAO.izmijeniSalu(salaId, noviNaziv, noviKapacitet);
    }

    public void izmijeniZgradu(Integer zgradaId, String noviNaziv){
        zgradaDAO.izmijeniZgradu(zgradaId, noviNaziv);
    }
    public List<Rezervacija> getSveRezervacije() {
        return em.createQuery("SELECT r FROM Rezervacija r", Rezervacija.class).getResultList();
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

    public List<Zgrada> findZgrade(String searchTerm) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT z FROM Zgrada z WHERE 1=1";
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                jpql += " AND lower(z.naziv) LIKE :searchTerm";
            }
            jpql += " ORDER BY z.naziv";

            TypedQuery<Zgrada> query = em.createQuery(jpql, Zgrada.class);

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                query.setParameter("searchTerm", "%" + searchTerm.toLowerCase() + "%");
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Sala> findSale(Integer zgradaId, String searchTerm) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT s FROM Sala s WHERE s.zgrada.id = :zgradaId";
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                jpql += " AND lower(s.naziv) LIKE :searchTerm";
            }
            jpql += " ORDER BY s.naziv";

            TypedQuery<Sala> query = em.createQuery(jpql, Sala.class);
            query.setParameter("zgradaId", zgradaId);

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                query.setParameter("searchTerm", "%" + searchTerm.toLowerCase() + "%");
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Predmet> findPredmeti(Integer godinaStudija, Integer usmjerenjeId, Integer brojSemestra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT DISTINCT p FROM Predmet p JOIN p.semestar s LEFT JOIN p.usmjerenja u WHERE 1=1 ");

            if (godinaStudija != null) {
                jpql.append("AND s.akademska_godina = :godinaStudija ");
            }
            if (usmjerenjeId != null) {
                jpql.append("AND u.id = :usmjerenjeId ");
            }
            if (brojSemestra != null){
                jpql.append("And s.broj = :brojSemestra ");
            }
            jpql.append("ORDER BY p.naziv");

            TypedQuery<Predmet> query = em.createQuery(jpql.toString(), Predmet.class);

            if (godinaStudija != null) {
                query.setParameter("godinaStudija", godinaStudija);
            }
            if (usmjerenjeId != null) {
                query.setParameter("usmjerenjeId", usmjerenjeId);
            }
            if (brojSemestra != null){
                query.setParameter("brojSemestra", brojSemestra);
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public List<Grupa> findGrupe(Integer semestarBroj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT g FROM Grupa g JOIN g.semestar s WHERE 1=1 ");

            if (semestarBroj != null) {
                jpql.append("AND s.broj = :semestarBroj ");
            }
            jpql.append("ORDER BY g.oznaka");

            TypedQuery<Grupa> query = em.createQuery(jpql.toString(), Grupa.class);

            if (semestarBroj != null) {
                query.setParameter("semestarBroj", semestarBroj);
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Nastavnik> findNastavniciByUsmjerenje(Integer usmjerenjeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Ako nije zadan filter vrati sve nastavnike
            if (usmjerenjeId == null) {
                TypedQuery<Nastavnik> allQuery = em.createQuery("SELECT n FROM Nastavnik n ORDER BY n.prezime, n.ime", Nastavnik.class);
                return allQuery.getResultList();
            }

            String jpql = "SELECT DISTINCT r.nastavnik FROM Raspored r " +
                    "JOIN r.predmet p " +
                    "JOIN p.usmjerenja u " +
                    "WHERE u.id = :usmjerenjeId " +
                    "ORDER BY r.nastavnik.prezime, r.nastavnik.ime";

            TypedQuery<Nastavnik> query = em.createQuery(jpql, Nastavnik.class);
            query.setParameter("usmjerenjeId", usmjerenjeId);

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Predmet> findPredmeti(Integer godinaStudija, Integer usmjerenjeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT DISTINCT p FROM Predmet p JOIN p.semestar s LEFT JOIN p.usmjerenja u WHERE 1=1 ");

            if (godinaStudija != null) {
                jpql.append("AND s.akademska_godina = :godinaStudija ");
            }
            if (usmjerenjeId != null) {
                jpql.append("AND u.id = :usmjerenjeId ");
            }
            jpql.append("ORDER BY p.naziv");

            TypedQuery<Predmet> query = em.createQuery(jpql.toString(), Predmet.class);

            if (godinaStudija != null) {
                query.setParameter("godinaStudija", godinaStudija);
            }
            if (usmjerenjeId != null) {
                query.setParameter("usmjerenjeId", usmjerenjeId);
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public List<Predmet> findPredmetiFilter(Integer usmjerenjeId, Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder sb = new StringBuilder("SELECT DISTINCT p FROM Predmet p " + "LEFT JOIN FETCH p.nastavnici ");
            if (usmjerenjeId != null) {
                sb.append("JOIN p.usmjerenja u ");
            }
            sb.append("WHERE 1=1 ");

            if (usmjerenjeId != null) {
                sb.append("AND u.id = :usmjerenjeId ");
            }
            if (semestarId != null) {
                sb.append("AND p.semestar.id = :semestarId ");
            }
            sb.append("ORDER BY p.naziv");

            TypedQuery<Predmet> query = em.createQuery(sb.toString(), Predmet.class);

            if (usmjerenjeId != null) {
                query.setParameter("usmjerenjeId", usmjerenjeId);
            }
            if (semestarId != null) {
                query.setParameter("semestarId", semestarId);
            }

            List<Predmet> rezultati = query.getResultList();

            return rezultati;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public Integer getPrimarnoUsmjerenje(Integer predmetId){
        Predmet p = predmetDAO.findId(predmetId);
        Usmjerenje u =  p.getPrimarnoUsmjerenje();
        return u.getId();
    }

    public List<Nastavnik> findNastavnici(Integer predmetId, String searchTerm) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            if (predmetId == null) {
                return findAllNastavniciByTerm(searchTerm, em);
            }

            TypedQuery<String> usmjerenjaQuery = em.createQuery(
                    "SELECT u.naziv FROM Predmet p JOIN p.usmjerenja u WHERE p.id = :predmetId", String.class);
            usmjerenjaQuery.setParameter("predmetId", predmetId);
            List<String> naziviUsmjerenja = usmjerenjaQuery.getResultList();

            if (naziviUsmjerenja.isEmpty()) {
                return findAllNastavniciByTerm(searchTerm, em);
            }

            StringBuilder jpql = new StringBuilder(
                    "SELECT n FROM Nastavnik n WHERE n.odsjek IN :naziviUsmjerenja"
            );

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                jpql.append(" AND (lower(n.ime) LIKE :term OR lower(n.prezime) LIKE :term OR lower(n.username) LIKE :term)");
            }
            jpql.append(" ORDER BY n.prezime, n.ime");

            TypedQuery<Nastavnik> query = em.createQuery(jpql.toString(), Nastavnik.class);
            query.setParameter("naziviUsmjerenja", naziviUsmjerenja);

            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                query.setParameter("term", "%" + searchTerm.toLowerCase() + "%");
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }
    private List<Nastavnik> findAllNastavniciByTerm(String searchTerm, EntityManager em) {
        String jpql = "SELECT n FROM Nastavnik n WHERE 1=1";
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            jpql += " AND (lower(n.ime) LIKE :term OR lower(n.prezime) LIKE :term OR lower(n.username) LIKE :term)";
        }
        jpql += " ORDER BY n.prezime, n.ime";

        TypedQuery<Nastavnik> query = em.createQuery(jpql, Nastavnik.class);
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            query.setParameter("term", "%" + searchTerm.toLowerCase() + "%");
        }
        return query.getResultList();
    }

    public List<Nastavnik> getNastavniciZaPredmet(Integer predmetId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Predmet predmet = em.find(Predmet.class, predmetId);
            if (predmet == null) {
                return new ArrayList<>();
            }
            List<Nastavnik> tim = new ArrayList<>(predmet.getNastavnici());
            tim.sort(Comparator.comparing(Nastavnik::getPrezime));
            return tim;
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public void dodajNastavnikaNaPredmet(Integer predmetId, Integer nastavnikId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Predmet predmet = em.find(Predmet.class, predmetId);
            Nastavnik nastavnik = em.find(Nastavnik.class, nastavnikId);
            if (predmet != null && nastavnik != null) {
                predmet.getNastavnici().add(nastavnik);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Greška pri dodavanju nastavnika na predmet.", e);
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public void ukloniNastavnikaSaPredmeta(Integer predmetId, Integer nastavnikId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Predmet predmet = em.find(Predmet.class, predmetId);
            Nastavnik nastavnik = em.find(Nastavnik.class, nastavnikId);
            if (predmet != null && nastavnik != null) {
                predmet.getNastavnici().remove(nastavnik);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Greška pri uklanjanju nastavnika sa predmeta.", e);
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public Grupa getPotpunaGrupaZaIzmjenu(Integer grupaId) {
        if (grupaId == null) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Grupa> query = em.createQuery(
                    "SELECT g FROM Grupa g " +
                            "JOIN FETCH g.predmet p " +
                            "LEFT JOIN FETCH p.nastavnici " +
                            "WHERE g.id = :id", Grupa.class);
            query.setParameter("id", grupaId);
            List<Grupa> results = query.getResultList();
            return results.isEmpty() ? null : results.get(0);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Predmet> getAllPredmetiSaNastavnicima() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT DISTINCT p FROM Predmet p LEFT JOIN FETCH p.nastavnici";

            TypedQuery<Predmet> query = em.createQuery(jpql, Predmet.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Predmet> findPredmetiByUsmjerenjeAndSemestar(Integer usmjerenjeId, Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT DISTINCT p FROM Predmet p ");

            if (usmjerenjeId != null) {
                jpql.append("JOIN p.usmjerenja u ");
            }

            jpql.append("WHERE 1=1 ");

            if (usmjerenjeId != null) {
                jpql.append("AND u.id = :usmjerenjeId ");
            }
            if (semestarId != null) {
                jpql.append("AND p.semestar.id = :semestarId ");
            }

            jpql.append("ORDER BY p.naziv");

            TypedQuery<Predmet> query = em.createQuery(jpql.toString(), Predmet.class);

            if (usmjerenjeId != null) {
                query.setParameter("usmjerenjeId", usmjerenjeId);
            }
            if (semestarId != null) {
                query.setParameter("semestarId", semestarId);
            }

            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Raspored> getSvaPravilaRasporeda() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT DISTINCT r FROM Raspored r " +
                    "LEFT JOIN FETCH r.grupa g " +
                    "LEFT JOIN FETCH g.semestar " +
                    "LEFT JOIN FETCH r.sala " +
                    "LEFT JOIN FETCH r.nastavnik " +
                    "LEFT JOIN FETCH r.predmet";

            TypedQuery<Raspored> query = em.createQuery(jpql, Raspored.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public void azurirajPraviloRasporeda(RasporedDTO dto, Integer stariKapacitet) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Raspored praviloIzBaze = em.find(Raspored.class, dto.getId());
            if (praviloIzBaze == null) {
                throw new RuntimeException("Termin koji pokušavate ažurirati više ne postoji.");
            }
            Sala novaSala = em.find(Sala.class, dto.getSalaId());
            Grupa novaGrupa = em.find(Grupa.class, dto.getGrupaId());
            if (novaSala == null || novaGrupa == null) {
                throw new RuntimeException("Odabrana sala ili grupa nije validna.");
            }
            if (novaSala.getKapacitet() < stariKapacitet) {
                throw new RuntimeException("Nova sala nema dovoljan kapacitet za odabranu grupu studenata.");
            }
            int akademskaGodina = praviloIzBaze.getAkademskaGodina();
            Nastavnik noviNastavnik = novaGrupa.getNastavnik();

            String konfliktUpit = "SELECT r FROM Raspored r JOIN r.grupa g JOIN g.semestar s " +
                    "WHERE r.akademskaGodina = :godina " +
                    "AND s.naziv = :semestarNaziv " +
                    "AND r.dan = :dan " +
                    "AND r.vrijeme_pocetka < :kraj AND r.vrijeme_kraja > :pocetak " +
                    "AND (r.sala.id = :salaId OR r.nastavnik.id = :nastId OR r.grupa.id = :grupaId) " +
                    "AND r.id != :idZaIzuzeti";

            TypedQuery<Raspored> query = em.createQuery(konfliktUpit, Raspored.class);
            query.setParameter("godina", akademskaGodina);
            query.setParameter("semestarNaziv", novaGrupa.getSemestar().getNaziv());
            query.setParameter("dan", dto.getDan());
            query.setParameter("pocetak", dto.getVrijemePocetka());
            query.setParameter("kraj", dto.getVrijemeKraja());
            query.setParameter("salaId", novaSala.getId());
            query.setParameter("nastId", noviNastavnik.getId());
            query.setParameter("grupaId", novaGrupa.getId());
            query.setParameter("idZaIzuzeti", dto.getId());

            if (!query.getResultList().isEmpty()) {
                throw new RuntimeException("Konflikt! Izmjena bi dovela do preklapanja sa drugim terminom.");
            }

            LocalDate[] graniceSemestra = getGraniceSemestra(akademskaGodina, novaGrupa.getSemestar());
            String jpqlRezervacije = "SELECT r FROM Rezervacija r WHERE r.datum BETWEEN :pocetakSemestra AND :krajSemestra " +
                    "AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj) " +
                    "AND (r.sala.id = :salaId OR r.nastavnik.id = :nastId)";

            TypedQuery<Rezervacija> rezQuery = em.createQuery(jpqlRezervacije, Rezervacija.class);
            rezQuery.setParameter("pocetakSemestra", graniceSemestra[0]);
            rezQuery.setParameter("krajSemestra", graniceSemestra[1]);
            rezQuery.setParameter("pocetak", dto.getVrijemePocetka());
            rezQuery.setParameter("kraj", dto.getVrijemeKraja());
            rezQuery.setParameter("salaId", novaSala.getId());
            rezQuery.setParameter("nastId", noviNastavnik.getId());

            List<Rezervacija> potencijalniKonflikti = rezQuery.getResultList();
            DayOfWeek danTermina = konvertujDan(dto.getDan());
            for (Rezervacija rez : potencijalniKonflikti) {
                if (rez.getDatum().getDayOfWeek() == danTermina) {
                    String poruka = String.format("Konflikt! Termin se preklapa sa postojećom rezervacijom (%s) na dan %s od %s do %s.",
                            rez.getSvrha(), rez.getDatum(), rez.getVrijemePocetka(), rez.getVrijemeKraja());
                    throw new RuntimeException(poruka);
                }
            }

            praviloIzBaze.setDan(dto.getDan());
            praviloIzBaze.setVrijemePocetka(dto.getVrijemePocetka());
            praviloIzBaze.setVrijemeKraja(dto.getVrijemeKraja());
            praviloIzBaze.setSala(novaSala);
            praviloIzBaze.setGrupa(novaGrupa);
            praviloIzBaze.setNastavnik(noviNastavnik);

            em.merge(praviloIzBaze);
            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction() != null && em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public void izbrisiPraviloRasporeda(Integer praviloId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Raspored pravilo = em.find(Raspored.class, praviloId);
            if (pravilo != null) {
                em.remove(pravilo);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Greška pri brisanju termina: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public void dodajNastavnika(NastavnikDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            TypedQuery<Long> query = em.createQuery("SELECT COUNT(k) FROM Korisnik k WHERE k.username = :username", Long.class);
            query.setParameter("username", dto.getUsername());
            if (query.getSingleResult() > 0) {
                throw new RuntimeException("Korisničko ime '" + dto.getUsername() + "' je već zauzeto.");
            }
            Nastavnik noviNastavnik = new Nastavnik();
            noviNastavnik.setIme(dto.getIme());
            noviNastavnik.setPrezime(dto.getPrezime());
            noviNastavnik.setZvanje(dto.getZvanje());
            noviNastavnik.setOdsjek(dto.getOdsjek());
            noviNastavnik.setUsername(dto.getUsername());

            String privremenaLozinka = "promijeni.me123";
            String hesiranaLozinka = PasswordUtil.hashPassword(privremenaLozinka);
            noviNastavnik.setPassword(hesiranaLozinka);
            noviNastavnik.setPotrebnaPromjenaLozinke(true);

            em.persist(noviNastavnik);
            em.getTransaction().commit();

            JOptionPane.showMessageDialog(null,
                    "Nastavnik je uspješno dodan.\nPrivremena lozinka je: " + privremenaLozinka,
                    "Uspjeh", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public void azurirajNastavnika(NastavnikDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Nastavnik nastavnikIzBaze = em.find(Nastavnik.class, dto.getId());
            if (nastavnikIzBaze == null) {
                throw new RuntimeException("Nastavnik sa ID-om " + dto.getId() + " ne postoji.");
            }

            if (!nastavnikIzBaze.getUsername().equals(dto.getUsername())) {
                TypedQuery<Long> query = em.createQuery(
                        "SELECT COUNT(k) FROM Korisnik k WHERE k.username = :username AND k.id != :id", Long.class);
                query.setParameter("username", dto.getUsername());
                query.setParameter("id", dto.getId());
                if (query.getSingleResult() > 0) {
                    throw new RuntimeException("Korisničko ime '" + dto.getUsername() + "' je već zauzeto.");
                }
            }

            nastavnikIzBaze.setIme(dto.getIme());
            nastavnikIzBaze.setPrezime(dto.getPrezime());
            nastavnikIzBaze.setZvanje(dto.getZvanje());
            nastavnikIzBaze.setOdsjek(dto.getOdsjek());
            nastavnikIzBaze.setUsername(dto.getUsername());

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public void obrisiNastavnika(Integer nastavnikId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            TypedQuery<Long> grupaQuery = em.createQuery(
                    "SELECT COUNT(g) FROM Grupa g WHERE g.nastavnik.id = :nastavnikId", Long.class);
            grupaQuery.setParameter("nastavnikId", nastavnikId);
            if (grupaQuery.getSingleResult() > 0) {
                throw new RuntimeException("Nastavnik se ne može obrisati jer je dodijeljen jednoj ili više grupa.");
            }

            TypedQuery<Long> rasporedQuery = em.createQuery(
                    "SELECT COUNT(r) FROM Raspored r WHERE r.nastavnik.id = :nastavnikId", Long.class);
            rasporedQuery.setParameter("nastavnikId", nastavnikId);
            if (rasporedQuery.getSingleResult() > 0) {
                throw new RuntimeException("Nastavnik se ne može obrisati jer ima zakazane termine u rasporedu.");
            }

            Nastavnik nastavnik = em.find(Nastavnik.class, nastavnikId);
            if (nastavnik != null) {
                em.remove(nastavnik);
                JOptionPane.showMessageDialog(null, "Nastavnik je uspješno obrisan.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
            } else {
                throw new RuntimeException("Nastavnik sa ID-om " + nastavnikId + " ne postoji.");
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException(e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public List<Nastavnik> getSviNastavnici() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Nastavnik> query = em.createQuery(
                    "SELECT n FROM Nastavnik n ORDER BY n.prezime, n.ime", Nastavnik.class
            );
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<String> getSviOdsjeci() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<String> query = em.createQuery("SELECT DISTINCT n.odsjek FROM Nastavnik n WHERE n.odsjek IS NOT NULL ORDER BY n.odsjek", String.class);
            return query.getResultList();
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }

    public Nastavnik getNastavnikById(Integer nastavnikId) {
        if (nastavnikId == null) {
            return null;
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Nastavnik.class, nastavnikId);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Object> findTerminiForPreview(LocalDate pocetakSedmice, LocalDate krajSedmice, Integer usmjerenjeId, Integer semestarBroj) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object> sviTermini = new ArrayList<>();

            StringBuilder jpqlRaspored = new StringBuilder(
                    "SELECT DISTINCT r FROM Raspored r JOIN r.grupa g JOIN g.semestar s LEFT JOIN r.predmet p LEFT JOIN p.usmjerenja u WHERE 1=1 ");

            if (usmjerenjeId != null) {
                jpqlRaspored.append("AND u.id = :usmjerenjeId ");
            }
            if (semestarBroj != null) {
                jpqlRaspored.append("AND s.broj = :semestarBroj ");
            }
            TypedQuery<Raspored> rasporedQuery = em.createQuery(jpqlRaspored.toString(), Raspored.class);
            if (usmjerenjeId != null) {
                rasporedQuery.setParameter("usmjerenjeId", usmjerenjeId);
            }
            if (semestarBroj != null) {
                rasporedQuery.setParameter("semestarBroj", semestarBroj);
            }
            sviTermini.addAll(rasporedQuery.getResultList());

            TypedQuery<Rezervacija> rezQuery = em.createQuery(
                    "SELECT r FROM Rezervacija r WHERE r.datum BETWEEN :pocetak AND :kraj", Rezervacija.class);
            rezQuery.setParameter("pocetak", pocetakSedmice);
            rezQuery.setParameter("kraj", krajSedmice);
            sviTermini.addAll(rezQuery.getResultList());

            return sviTermini;
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }


    public void izmijeniRezervaciju(RezervacijaDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        em.clear();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Rezervacija r = em.find(Rezervacija.class, dto.getId());

            if (r == null) {
                throw new RuntimeException("Rezervacija sa ID-om " + dto.getId() + " ne postoji.");
            }

            postojiKonflikt(dto.getDatum(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), dto.getSalaId(), dto.getNastavnikId(), dto.getId());

            Sala novaSala = em.find(Sala.class, dto.getSalaId());
            if (novaSala == null) throw new RuntimeException("Odabrana sala ne postoji.");

            r.setDatum(dto.getDatum());
            r.setVrijemePocetka(dto.getVrijemePocetka());
            r.setVrijemeKraja(dto.getVrijemeKraja());
            r.setSvrha(dto.getSvrha());
            r.setSala(novaSala);

            em.merge(r);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                throw e;
            }
            throw new RuntimeException("Greška prilikom izmjene rezervacije: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public void postojiKonflikt(LocalDate datum, LocalTime vrijemePocetka, LocalTime vrijemeKraja, Integer salaId, Integer nastavnikId, Integer idRezervacijeZaIzuzeti) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpqlRezervacijeBuilder = new StringBuilder(
                    "SELECT COUNT(r) FROM Rezervacija r WHERE r.datum = :datum " +
                            "AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj) " +
                            "AND ("
            );
            jpqlRezervacijeBuilder.append("r.sala.id = :salaId");
            if (nastavnikId != null) {
                jpqlRezervacijeBuilder.append(" OR r.nastavnik.id = :nastavnikId");
            }
            jpqlRezervacijeBuilder.append(")");

            if (idRezervacijeZaIzuzeti != null) {
                jpqlRezervacijeBuilder.append(" AND r.id != :rezervacijaId");
            }

            TypedQuery<Long> queryRezervacije = em.createQuery(jpqlRezervacijeBuilder.toString(), Long.class);
            queryRezervacije.setParameter("datum", datum);
            queryRezervacije.setParameter("salaId", salaId);
            queryRezervacije.setParameter("pocetak", vrijemePocetka);
            queryRezervacije.setParameter("kraj", vrijemeKraja);
            if (nastavnikId != null) {
                queryRezervacije.setParameter("nastavnikId", nastavnikId);
            }
            if (idRezervacijeZaIzuzeti != null) {
                queryRezervacije.setParameter("rezervacijaId", idRezervacijeZaIzuzeti);
            }

            if (queryRezervacije.getSingleResult() > 0) {
                throw new RuntimeException("Konflikt pronađen: Sala ili nastavnik su već zauzeti drugom rezervacijom u to vrijeme.");
            }


            DayOfWeek danOfWeek = datum.getDayOfWeek();
            String danUSedmiciString = mapirajDan(danOfWeek);
            if (danUSedmiciString == null) return;

            StringBuilder jpqlRasporedBuilder = new StringBuilder(
                    "SELECT rasp FROM Raspored rasp WHERE rasp.dan = :dan " +
                            "AND NOT (rasp.vrijeme_kraja <= :pocetak OR rasp.vrijeme_pocetka >= :kraj) " +
                            "AND ("
            );
            jpqlRasporedBuilder.append("rasp.sala.id = :salaId");
            if (nastavnikId != null) {
                jpqlRasporedBuilder.append(" OR rasp.nastavnik.id = :nastavnikId");
            }
            jpqlRasporedBuilder.append(")");

            TypedQuery<Raspored> queryRaspored = em.createQuery(jpqlRasporedBuilder.toString(), Raspored.class);
            queryRaspored.setParameter("dan", danUSedmiciString);
            queryRaspored.setParameter("salaId", salaId);
            queryRaspored.setParameter("pocetak", vrijemePocetka);
            queryRaspored.setParameter("kraj", vrijemeKraja);
            if (nastavnikId != null) {
                queryRaspored.setParameter("nastavnikId", nastavnikId);
            }

            List<Raspored> potencijalniKonflikti = queryRaspored.getResultList();

            if (potencijalniKonflikti.isEmpty()) {
            }

            for (Raspored pravilo : potencijalniKonflikti) {
                LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());

                if (!datum.isBefore(graniceSemestra[0]) && !datum.isAfter(graniceSemestra[1])) {
                    throw new RuntimeException("Konflikt pronađen: Sala ili nastavnik su već zauzeti drugim terminom u to vrijeme.");
                }
            }
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    private String mapirajDan(DayOfWeek dan) {
        return switch (dan) {
            case MONDAY -> "PONEDJELJAK";
            case TUESDAY -> "UTORAK";
            case WEDNESDAY -> "SRIJEDA";
            case THURSDAY -> "ČETVRTAK";
            case FRIDAY -> "PETAK";
            case SATURDAY -> "SUBOTA";
            case SUNDAY -> "NEDJELJA";
        };
    }

    public void obrisiRezervaciju(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();

            Rezervacija rezervacija = em.find(Rezervacija.class, id);

            if (rezervacija == null) {
                throw new RuntimeException("Rezervacija sa ID " + id + " ne postoji i ne može biti obrisana.");
            }

            em.remove(rezervacija);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Greška prilikom brisanja rezervacije: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public List<Sala> findDostupneSale(int akademskaGodina, String dan, LocalTime pocetak, LocalTime kraj, int potrebanKapacitet, Integer semestarId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpqlRaspored = "SELECT DISTINCT r.sala.id FROM Raspored r JOIN r.grupa g " +
                    "WHERE r.akademskaGodina = :godina AND g.semestar.id = :semestarId " +
                    "AND r.dan = :dan AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj)";

            TypedQuery<Integer> rasporedQuery = em.createQuery(jpqlRaspored, Integer.class);
            rasporedQuery.setParameter("godina", akademskaGodina);
            rasporedQuery.setParameter("semestarId", semestarId);
            rasporedQuery.setParameter("dan", dan);
            rasporedQuery.setParameter("pocetak", pocetak);
            rasporedQuery.setParameter("kraj", kraj);
            List<Integer> zauzeteSalePoRasporedu = rasporedQuery.getResultList();

            DayOfWeek danSedmice = konvertujDan(dan);
            LocalDate[] granice = getGraniceSemestra(akademskaGodina, em.find(Semestar.class, semestarId));
            List<LocalDate> relevantniDatumi = new ArrayList<>();
            LocalDate trenutniDatum = granice[0];
            while (!trenutniDatum.isAfter(granice[1])) {
                if (trenutniDatum.getDayOfWeek() == danSedmice) {
                    relevantniDatumi.add(trenutniDatum);
                }
                trenutniDatum = trenutniDatum.plusDays(1);
            }

            List<Integer> zauzeteSalePoRezervacijama = new ArrayList<>();
            if (!relevantniDatumi.isEmpty()) {
                String jpqlRezervacije = "SELECT DISTINCT r.sala.id FROM Rezervacija r " +
                        "WHERE r.datum IN :datumi AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj)";
                TypedQuery<Integer> rezQuery = em.createQuery(jpqlRezervacije, Integer.class);
                rezQuery.setParameter("datumi", relevantniDatumi);
                rezQuery.setParameter("pocetak", pocetak);
                rezQuery.setParameter("kraj", kraj);
                zauzeteSalePoRezervacijama = rezQuery.getResultList();
            }

            Set<Integer> sviZauzetiIdjevi = new HashSet<>();
            sviZauzetiIdjevi.addAll(zauzeteSalePoRasporedu);
            sviZauzetiIdjevi.addAll(zauzeteSalePoRezervacijama);

            String jpqlSlobodneSale;
            if (sviZauzetiIdjevi.isEmpty()) {
                jpqlSlobodneSale = "SELECT s FROM Sala s WHERE s.kapacitet >= :kapacitet ORDER BY s.naziv";
            } else {
                jpqlSlobodneSale = "SELECT s FROM Sala s WHERE s.kapacitet >= :kapacitet AND s.id NOT IN :zauzetiIdjevi ORDER BY s.naziv";
            }

            TypedQuery<Sala> querySlobodneSale = em.createQuery(jpqlSlobodneSale, Sala.class);
            querySlobodneSale.setParameter("kapacitet", potrebanKapacitet);
            if (!sviZauzetiIdjevi.isEmpty()) {
                querySlobodneSale.setParameter("zauzetiIdjevi", sviZauzetiIdjevi);
            }

            return querySlobodneSale.getResultList();
        } finally {
            if (em != null && em.isOpen()) em.close();
        }
    }
}
