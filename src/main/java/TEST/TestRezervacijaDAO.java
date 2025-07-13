package TEST;

import dao.RezervacijaDAO;
import dao.NastavnikDAO;
import dao.SalaDAO;
import jakarta.persistence.EntityManager;
import model.Nastavnik;
import model.Rezervacija;
import model.Sala;
import util.JPAUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TestRezervacijaDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        RezervacijaDAO rezervacijaDAO = new RezervacijaDAO(em);
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);
        SalaDAO salaDAO = new SalaDAO(em);

        try {
            em.getTransaction().begin();

            // Pronađi postojećeg nastavnika i salu
            Nastavnik nastavnik = nastavnikDAO.findAll().stream().findFirst().orElse(null);
            Sala sala = salaDAO.findAll().stream().findFirst().orElse(null);

            if (nastavnik == null || sala == null) {
                System.out.println("❌ Nedostaje nastavnik ili sala u bazi.");
                return;
            }

            // TEST CREATE
            Rezervacija r = new Rezervacija();
            r.setDatum(LocalDate.now());
            r.setVrijemePocetka(LocalTime.of(10, 0));
            r.setVrijemeKraja(LocalTime.of(11, 0));
            r.setSvrha("Test predavanje");
            r.setNastavnik(nastavnik);
            r.setSala(sala);

            rezervacijaDAO.insert(r);
            System.out.println("✔ Rezervacija dodana.");

            // TEST READ
            Rezervacija ucitana = rezervacijaDAO.findById(r.getId());
            if (ucitana != null) {
                System.out.println("✔ Pronađena rezervacija: " + ucitana);
            }
            /*
            // TEST FIND BY NASTAVNIK
            List<Rezervacija> rezervacijeZaNastavnika = rezervacijaDAO.findByNastavnikId(nastavnik.getID());
            System.out.println("✔ Rezervacije za nastavnika: " + rezervacijeZaNastavnika.size());

            // TEST UPDATE
            rezervacijaDAO.updateById(r.getId(), "Izmijenjena svrha");
            Rezervacija azurirana = rezervacijaDAO.findById(r.getId());
            if (azurirana.getSvrha().equals("Izmijenjena svrha")) {
                System.out.println("✔ Ažurirana rezervacija.");
            }
            */
            // TEST DELETE
            //rezervacijaDAO.deleteById(r.getId());
            //System.out.println("✔ Rezervacija obrisana.");

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
