package service;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import java.io.FileOutputStream;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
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

        public List<Rezervacija> getMojeRezervacije() {
            return em.createQuery("""
                            SELECT r FROM Rezervacija r
                            WHERE r.nastavnik = :nastavnik
                            ORDER BY r.datum, r.vrijeme_pocetka
                            """, Rezervacija.class)
                    .setParameter("nastavnik", nastavnik)
                    .getResultList();
        }

        public List<Raspored> getMojRasporedZaPeriod(LocalDate start, LocalDate end) {
            List<String> dani = start.datesUntil(end.plusDays(1))
                    .map(LocalDate::getDayOfWeek)
                    .map(this::mapirajDan)
                    .distinct().toList();

            return em.createQuery("""
                            SELECT r FROM Raspored r
                            WHERE r.nastavnik = :nastavnik AND r.dan IN :dani
                            """, Raspored.class)
                    .setParameter("nastavnik", nastavnik)
                    .setParameter("dani", dani)
                    .getResultList();
        }

        public List<Raspored> getMojRasporedZaPeriodDetaljno(LocalDate start, LocalDate end) {
            List<String> dani = start.datesUntil(end.plusDays(1))
                    .map(LocalDate::getDayOfWeek)
                    .map(this::mapirajDan)
                    .distinct().toList();

            return em.createQuery("""
                            SELECT r FROM Raspored r
                            WHERE r.nastavnik = :nastavnik
                            AND r.dan IN :dani
                            """, Raspored.class)
                    .setParameter("nastavnik", nastavnik)
                    .setParameter("dani", dani)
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
