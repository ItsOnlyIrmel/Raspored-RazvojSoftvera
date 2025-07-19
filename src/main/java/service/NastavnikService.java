package service;

import dao.NastavnikDAO;
import dao.RezervacijaDAO;
import dao.SalaDAO;
import dto.RezervacijaDTO;
import dao.KorisnikDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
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
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class NastavnikService {
    private final EntityManager em;
    private final Nastavnik nastavnik;
    private final RezervacijaDAO rezervacijaDAO;
    private final SalaDAO salaDAO;
    private final NastavnikDAO nastavnikDAO;


    public NastavnikService(EntityManager em, Nastavnik nastavnik) {
        this.em = em;
        this.nastavnik = nastavnik;
        this.rezervacijaDAO = new RezervacijaDAO(em);
        this.salaDAO = new SalaDAO(em);
        this.nastavnikDAO=new NastavnikDAO(em);
    }

    public boolean dodajRezervaciju(RezervacijaDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        RezervacijaDAO rezervacijaDAO = new RezervacijaDAO(em);
        SalaDAO salaDAO = new SalaDAO(em);
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);

        Sala sala = salaDAO.findById(dto.getSalaId());
        if (sala == null) return false;

        Nastavnik nastavnik = nastavnikDAO.findById(dto.getNastavnikId());
        if (nastavnik == null) return false;

        if (rezervacijaDAO.postojiKonflikt(dto.getDatum(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), sala)) {
            return false; // termin zauzet
        }

        Rezervacija rezervacija = RezervacijaMapper.fromDTO(dto, nastavnik, sala);

        try {
            em.getTransaction().begin();
            rezervacijaDAO.insert(rezervacija);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            return false;
        } finally {
            em.close();
        }
    }






    public List<Raspored> getRasporedZaNastavnika(int nastavnikId) {
        EntityManager em = JPAUtil.getEntityManager();
        List<Raspored> result = em.createNativeQuery(
                        "SELECT * FROM raspored WHERE nastavnik_id = ?", Raspored.class)
                .setParameter(1, nastavnikId)
                .getResultList();

        System.out.println("[DEBUG] Found " + result.size() + " raspored records for nastavnik ID: " + nastavnikId);
        return result;
    }

    public List<Rezervacija> getMojeRezervacije() {
        EntityManager em = JPAUtil.getEntityManager();
        return em.createQuery("""
                SELECT r FROM Rezervacija r
                WHERE r.nastavnik = :nastavnik
                ORDER BY r.datum, r.vrijeme_pocetka
                """, Rezervacija.class)
                .setParameter("nastavnik", nastavnik)
                .getResultList();
    }


    public List<Rezervacija> getSveRezervacije() {
        EntityManager em = JPAUtil.getEntityManager();
        return em.createQuery("""
                SELECT r FROM Rezervacija r
                """, Rezervacija.class)
                .getResultList();
    }

    public Rezervacija findRezervacijaById(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        return em.find(Rezervacija.class, id);
    }

    public List<Raspored> getMojRasporedZaPeriod(LocalDate start, LocalDate end) {
        EntityManager em = JPAUtil.getEntityManager();
        List<String> dani = start.datesUntil(end.plusDays(1))
                .map(LocalDate::getDayOfWeek)
                .map(this::mapirajDan)
                .distinct()
                .toList();

        return em.createQuery("""
            SELECT r FROM Raspored r
            WHERE r.nastavnik = :nastavnik AND r.dan IN :dani
            """, Raspored.class)
                .setParameter("nastavnik", nastavnik)
                .setParameter("dani", dani)
                .getResultList();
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
        Set<String> daniUMjesecu = getDayNamesForMonth(mjesec, godina);

        return em.createQuery("""
            SELECT r FROM Raspored r
            WHERE r.nastavnik.id = :nastavnikId
            AND r.dan IN :dani
            """, Raspored.class)
                .setParameter("nastavnikId", nastavnikId)
                .setParameter("dani", daniUMjesecu)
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


    private String mapirajDan(DayOfWeek dan) {
        EntityManager em = JPAUtil.getEntityManager();
        return switch (dan) {
            case MONDAY -> "Ponedjeljak";
            case TUESDAY -> "Utorak";
            case WEDNESDAY -> "Srijeda";
            case THURSDAY -> "Četvrtak";
            case FRIDAY -> "Petak";
            case SATURDAY -> "Subota";
            case SUNDAY -> "Nedjelja";
        };
    }


    public boolean obrisiRezervaciju(Integer id) {
        EntityManager em = JPAUtil.getEntityManager();
        Rezervacija r = rezervacijaDAO.findById(id);
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.getTransaction().begin();
            rezervacijaDAO.delete(r);
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    public boolean izmijeniRezervaciju(RezervacijaDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        Rezervacija r = rezervacijaDAO.findById(dto.getId());
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.getTransaction().begin();
            r.setDatum(dto.getDatum());
            r.setVrijemePocetka(dto.getVrijemePocetka());
            r.setVrijemeKraja(dto.getVrijemeKraja());
            r.setSvrha(dto.getSvrha());
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    public List<Sala> getSveSale() {
        EntityManager em = JPAUtil.getEntityManager();
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }
}
