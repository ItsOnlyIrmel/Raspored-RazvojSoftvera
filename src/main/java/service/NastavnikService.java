package service;

import dao.NastavnikDAO;
import dao.RasporedDAO;
import dao.RezervacijaDAO;
import dao.SalaDAO;
import dto.RezervacijaDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import mapper.RezervacijaMapper;
import model.Nastavnik;
import model.Raspored;
import model.Rezervacija;
import model.Sala;
import util.JPAUtil;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class NastavnikService {
    private final EntityManager em;
    private final RezervacijaDAO rezervacijaDAO;
    private final RasporedDAO rasporedDAO;
    private final SalaDAO salaDAO;
    private final NastavnikDAO nastavnikDAO;

    public NastavnikService() {
        this.em = JPAUtil.getEntityManager();
        this.rezervacijaDAO = new RezervacijaDAO(em);
        this.rasporedDAO = new RasporedDAO(em);
        this.salaDAO = new SalaDAO(em);
        this.nastavnikDAO = new NastavnikDAO(em);
    }

    public NastavnikService(Nastavnik nastavnik) {
        this.em = JPAUtil.getEntityManager();
        this.rezervacijaDAO = new RezervacijaDAO(em);
        this.rasporedDAO = new RasporedDAO(em);
        this.salaDAO = new SalaDAO(em);
        this.nastavnikDAO = new NastavnikDAO(em);
    }

    public boolean dodajRezervaciju(RezervacijaDTO dto) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Nastavnik nastavnik = nastavnikDAO.findById(dto.getNastavnikId());
            Sala sala = salaDAO.findById(dto.getSalaId());

            if (nastavnik == null) {
                System.err.println("Greska: Nastavnik sa ID " + dto.getNastavnikId() + " nije pronađen.");
                transaction.rollback();
                return false;
            }

            if (sala == null) {
                System.err.println("Greska: Sala sa ID " + dto.getSalaId() + " nije pronađena.");
                transaction.rollback();
                return false;
            }

            if (postojiKonflikt(dto.getDatum(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), sala.getId(), nastavnik.getId())) {
                System.err.println("Greska: Vremenski slot je zauzet.");
                transaction.rollback();
                return false;
            }

            Rezervacija novaRezervacija = RezervacijaMapper.fromDTO(dto, nastavnik, sala);
            rezervacijaDAO.insert(novaRezervacija);

            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            return false;
        }
    }


    public boolean obrisiRezervaciju(Integer id) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Rezervacija rezervacija = rezervacijaDAO.findById(id);
            if (rezervacija != null) {
                rezervacijaDAO.delete(rezervacija);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            return false;
        }
    }

    public boolean izmijeniRezervaciju(RezervacijaDTO dto) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Rezervacija r = rezervacijaDAO.findById(dto.getId());

            if (r != null) {
                r.setDatum(dto.getDatum());
                r.setVrijemePocetka(dto.getVrijemePocetka());
                r.setVrijemeKraja(dto.getVrijemeKraja());
                r.setSvrha(dto.getSvrha());

                rezervacijaDAO.merge(r);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            System.err.println("Greška prilikom izmjene rezervacije: " + e.getMessage());
            return false;
        }
    }

    public boolean postojiKonflikt(LocalDate datum, LocalTime pocetak, LocalTime kraj, Integer salaId, Integer nastavnikId) {
        boolean rasporedKonflikt = rasporedDAO.isTimeSlotOccupied(datum, pocetak, kraj, salaId, nastavnikId);
        boolean rezervacijaKonflikt = rezervacijaDAO.postojiKonflikt(datum, pocetak, kraj, salaId, nastavnikId);
        return rasporedKonflikt || rezervacijaKonflikt;
    }

    public Rezervacija findRezervacijaById(Integer id) {
        return rezervacijaDAO.findById(id);
    }

    public List<Raspored> getRasporedZaNastavnika(int nastavnikId) {
        return rasporedDAO.findByNastavnik(nastavnikId);
    }

    public List<Rezervacija> getMojeRezervacije(Integer nastavnikId) {
        Nastavnik n = nastavnikDAO.findById(nastavnikId);
        if (n != null) {
            return rezervacijaDAO.findByNastavnik(n);
        }
        return List.of();
    }

    public List<Rezervacija> getSveRezervacije() {
        return rezervacijaDAO.findAll();
    }

    public List<Sala> getSveSale() {
        return salaDAO.findAll();
    }

    public Sala getSalaByNaziv(String naziv) {
        return salaDAO.findByNaziv(naziv);
    }

    private String mapirajDan(DayOfWeek dan) {
        return switch (dan) {
            case MONDAY -> "PON";
            case TUESDAY -> "UTO";
            case WEDNESDAY -> "SRI";
            case THURSDAY -> "CET";
            case FRIDAY -> "PET";
            case SATURDAY -> "SUB";
            case SUNDAY -> "NEDJELJA";
        };
    }
    public Set<String> getDayNamesForMonth(int mjesec, int godina) {
        EntityManager em = JPAUtil.getEntityManager();
        YearMonth ym = YearMonth.of(godina, mjesec);
        return ym.atDay(1).datesUntil(ym.atEndOfMonth().plusDays(1))
                .map(LocalDate::getDayOfWeek)
                .map(this::mapirajDan)
                .collect(Collectors.toSet());
    }

    public List<Raspored> getRasporedZaMjesec(int nastavnikId, int mjesec, int godina) {
        EntityManager em = JPAUtil.getEntityManager();
        YearMonth ym = YearMonth.of(godina, mjesec);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        return em.createQuery("""
        SELECT r FROM Raspored r
        WHERE r.nastavnik.id = :nastavnikId
        AND r.datum >= :start AND r.datum <= :end
        ORDER BY r.datum, r.vrijemePocetka
        """, Raspored.class)
                .setParameter("nastavnikId", nastavnikId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    public List<Rezervacija> getRezervacijeZaMjesec(int nastavnikId, int mjesec, int godina) {
        EntityManager em = JPAUtil.getEntityManager();
        YearMonth ym = YearMonth.of(godina, mjesec);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        return em.createQuery("""
            SELECT r FROM Rezervacija r
            WHERE r.nastavnik.id = :nastavnikId
            AND r.datum >= :start AND r.datum <= :end
            ORDER BY r.datum, r.vrijeme_pocetka
            """, Rezervacija.class)
                .setParameter("nastavnikId", nastavnikId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    public void obrisiSveRezervacijeZaNastavnika(Integer nastavnikId) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.createQuery("DELETE FROM Rezervacija r WHERE r.nastavnik.id = :nastavnikId")
                    .setParameter("nastavnikId", nastavnikId)
                    .executeUpdate();
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Greška prilikom brisanja rezervacija.");
        }
    }

}