package service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Nastavnik;
import model.Raspored;
import model.Rezervacija;
import model.Sala;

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

    public NastavnikService(EntityManager em, Nastavnik nastavnik) {
        this.em = em;
        this.nastavnik = nastavnik;
    }

    public boolean dodajRezervaciju(LocalDate datum, LocalTime pocetak, LocalTime kraj, String svrha, Sala sala) {
        TypedQuery<Rezervacija> query = em.createQuery("""
                SELECT r FROM Rezervacija r
                WHERE r.datum = :datum
                AND r.sala = :sala
                AND r.vrijeme_pocetka < :kraj
                AND r.vrijeme_kraja > :pocetak
                """, Rezervacija.class);
        query.setParameter("datum", datum);
        query.setParameter("sala", sala);
        query.setParameter("pocetak", pocetak);
        query.setParameter("kraj", kraj);

        if (!query.getResultList().isEmpty()) return false;

        Rezervacija r = new Rezervacija();
        r.setDatum(datum);
        r.setVrijemePocetka(pocetak);
        r.setVrijemeKraja(kraj);
        r.setSvrha(svrha);
        r.setSala(sala);
        r.setNastavnik(nastavnik);

        em.getTransaction().begin();
        em.persist(r);
        em.getTransaction().commit();
        return true;
    }




    public List<Raspored> getRasporedZaNastavnika(int nastavnikId) {
        List<Raspored> result = em.createNativeQuery(
                        "SELECT * FROM raspored WHERE nastavnik_id = ?", Raspored.class)
                .setParameter(1, nastavnikId)
                .getResultList();

        System.out.println("[DEBUG] Found " + result.size() + " raspored records for nastavnik ID: " + nastavnikId);
        return result;
    }

    public List<Rezervacija> getMojeRezervacije() {
        return em.createQuery("""
                SELECT r FROM Rezervacija r
                WHERE r.nastavnik = :nastavnik
                ORDER BY r.datum, r.vrijeme_pocetka
                """, Rezervacija.class)
                .setParameter("nastavnik", nastavnik)
                .getResultList();
    }


    public List<Rezervacija> getAllRezervacije() {
        return em.createQuery("""
                SELECT r FROM Rezervacija r
                """, Rezervacija.class)
                .getResultList();
    }

    public Rezervacija findRezervacijaById(Integer id) {
        return em.find(Rezervacija.class, id);
    }

    public List<Raspored> getMojRasporedZaPeriod(LocalDate start, LocalDate end) {
        List<String> dani = start.datesUntil(end.plusDays(1))
                .map(LocalDate::getDayOfWeek)
                .map(this::mapirajDan)  // this returns strings like "Ponedjeljak"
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
        YearMonth ym = YearMonth.of(godina, mjesec);
        return ym.atDay(1).datesUntil(ym.atEndOfMonth().plusDays(1))
                .map(LocalDate::getDayOfWeek)
                .map(this::mapirajDan)
                .collect(Collectors.toSet());
    }

    public List<Raspored> getRasporedZaMjesec(int nastavnikId, int mjesec, int godina) {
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
        YearMonth ym = YearMonth.of(godina, mjesec);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        return em.createQuery("""
            SELECT r FROM Rezervacija r
            WHERE r.nastavnik.id = :nastavnikId
            AND r.datum >= :start AND r.datum <= :end
            ORDER BY r.datum, r.vrijemePocetka
            """, Rezervacija.class)
                .setParameter("nastavnikId", nastavnikId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }


    private String mapirajDan(DayOfWeek dan) {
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
        Rezervacija r = em.find(Rezervacija.class, id);
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.refresh(r);
            em.getTransaction().begin();
            em.remove(r);
            em.getTransaction().commit();
            return true;
        }
        return false;
    }




    public boolean izmijeniRezervaciju(Integer id, LocalDate datum, LocalTime pocetak, LocalTime kraj, String svrha) {
        Rezervacija r = em.find(Rezervacija.class, id);
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.getTransaction().begin();
            r.setDatum(datum);
            r.setVrijemePocetka(pocetak);
            r.setVrijemeKraja(kraj);
            r.setSvrha(svrha);
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    public List<Sala> getSveSale() {
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }
}
