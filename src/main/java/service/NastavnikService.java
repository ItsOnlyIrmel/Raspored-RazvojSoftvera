package service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Nastavnik;
import model.Rezervacija;
import model.Sala;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class NastavnikService {

    private final EntityManager em;
    private final Nastavnik nastavnik;

    public NastavnikService(EntityManager em, Nastavnik nastavnik) {
        this.em = em;
        this.nastavnik = nastavnik;
    }

    // Dodavanje rezervacije (sa konflikt provjerom)
    public boolean dodajRezervaciju(LocalDate datum, LocalTime pocetak, LocalTime kraj, String svrha, Sala sala) {
        // Provjera konflikta sa postojećim rezervacijama
        TypedQuery<Rezervacija> query = em.createQuery("""
                SELECT r FROM Rezervacija r
                WHERE r.datum = :datum
                AND r.sala = :sala
                AND r.vrijemePocetka < :kraj
                AND r.vrijemeKraja > :pocetak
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

    // Dohvati sve moje rezervacije
    public List<Rezervacija> getMojeRezervacije() {
        return em.createQuery("""
                SELECT r FROM Rezervacija r
                WHERE r.nastavnik = :nastavnik
                ORDER BY r.datum, r.vrijemePocetka
                """, Rezervacija.class)
                .setParameter("nastavnik", nastavnik)
                .getResultList();
    }

    // Brisanje rezervacije (samo ako je njegova)
    public boolean obrisiRezervaciju(Integer rezervacijaId) {
        Rezervacija r = em.find(Rezervacija.class, rezervacijaId);
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.getTransaction().begin();
            em.remove(r);
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    // Izmjena rezervacije (samo ako je njegova)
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

    // Sve sale (za biranje u GUI-ju)
    public List<Sala> getSveSale() {
        return em.createQuery("SELECT s FROM Sala s", Sala.class).getResultList();
    }
}
