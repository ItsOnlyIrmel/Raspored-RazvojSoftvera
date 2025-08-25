package TEST;

import jakarta.persistence.EntityManager;
import model.*;
import util.JPAUtil;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TestZaTermin {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            em.createQuery("DELETE FROM Raspored").executeUpdate();
            em.createQuery("DELETE FROM Rezervacija").executeUpdate();
            em.createQuery("DELETE FROM Grupa").executeUpdate();
            em.createQuery("DELETE FROM Predmet").executeUpdate();
            em.createQuery("DELETE FROM Usmjerenje").executeUpdate();
            em.createQuery("DELETE FROM Semestar").executeUpdate();
            em.createQuery("DELETE FROM Sala").executeUpdate();
            em.createQuery("DELETE FROM Zgrada").executeUpdate();
            em.createQuery("DELETE FROM Nastavnik").executeUpdate();
            em.createQuery("DELETE FROM Prodekan").executeUpdate();
            em.createQuery("DELETE FROM Student").executeUpdate();
            em.createQuery("DELETE FROM Korisnik").executeUpdate();

            System.out.println("✔ Baza očišćena.");



            Nastavnik nastavnik1 = new Nastavnik();
            nastavnik1.setUsername("hasan");
            nastavnik1.setPassword("12345");
            nastavnik1.setZvanje("profesor");
            nastavnik1.setOdsjek("RI");
            em.persist(nastavnik1);
            System.out.println("✔ Nastavnik hasan dodat u bazu.");

            Nastavnik nastavnik2 = new Nastavnik();
            nastavnik2.setUsername("husejn");
            nastavnik2.setPassword("12345");
            nastavnik2.setZvanje("profesor");
            nastavnik2.setOdsjek("RI");
            em.persist(nastavnik2);
            System.out.println("✔ Nastavnik husejn dodat u bazu.");

            Nastavnik nastavnik3 = new Nastavnik();
            nastavnik3.setUsername("omer");
            nastavnik3.setPassword("12345");
            nastavnik3.setZvanje("profesor");
            nastavnik3.setOdsjek("RI");
            em.persist(nastavnik3);
            System.out.println("✔ Nastavnik omer dodat u bazu.");

            Prodekan prodekan1 = new Prodekan();
            prodekan1.setUsername("emirmeskovic");
            prodekan1.setPassword("12345");

            em.persist(prodekan1);
            System.out.println("✔ Prodekan Emir dodat u bazu.");

            Student student1 = new Student();
            student1.setUsername("amir");
            student1.setPassword("12345");
            student1.setIndeks("22111");
            em.persist(student1);
            System.out.println("✔ Student Amir dodat u bazu.");

            Student student2 = new Student();
            student2.setUsername("sara");
            student2.setPassword("12345");
            student2.setIndeks("22112");
            em.persist(student2);
            System.out.println("✔ Student Sara dodat u bazu.");

            Student student3 = new Student();
            student3.setUsername("nina");
            student3.setPassword("12345");
            student3.setIndeks("22113");
            em.persist(student3);
            System.out.println("✔ Student Nina dodat u bazu.");


            Zgrada zgrada = new Zgrada();
            zgrada.setNaziv("Elektrotehnicki fakultet");
            em.persist(zgrada);

            Zgrada zgrada1 = new Zgrada();
            zgrada1.setNaziv("Stelekt");
            em.persist(zgrada1);
            System.out.println("✔ Zgrada dodata u bazu.");


            Sala sala = new Sala();
            sala.setNaziv("A006");
            sala.setZgrada(zgrada);
            em.persist(sala);

            Sala sala1 = new Sala();
            sala1.setNaziv("Lab 2");
            sala1.setZgrada(zgrada1);
            em.persist(sala1);
            System.out.println("✔ Sala dodata u bazu.");

            int brojSemestra = 1;
            List<Semestar> semestri = new ArrayList<>();

            for (int godina = 1; godina <= 4; godina++) {
                Semestar zimski = new Semestar();
                zimski.setBroj(brojSemestra++);
                zimski.setTip(godina + " - Zimski");
                zimski.setAkademskaGodina(godina);
                em.persist(zimski);
                semestri.add(zimski);

                Semestar ljetni = new Semestar();
                ljetni.setBroj(brojSemestra++);
                ljetni.setTip(godina + " - Ljetni");
                ljetni.setAkademskaGodina(godina);
                em.persist(ljetni);
                semestri.add(ljetni);
            }
            System.out.println("✔ Svi semestri dodani u bazu.");

            Usmjerenje usmjerenje = new Usmjerenje();
            usmjerenje.setNaziv("RI");
            em.persist(usmjerenje);

            Usmjerenje usmjerenje1 = new Usmjerenje();
            usmjerenje1.setNaziv("AR");
            em.persist(usmjerenje1);

            Usmjerenje usmjerenje2 = new Usmjerenje();
            usmjerenje2.setNaziv("TK");
            em.persist(usmjerenje2);

            Usmjerenje usmjerenje3 = new Usmjerenje();
            usmjerenje3.setNaziv("EEMS");
            em.persist(usmjerenje3);

            Usmjerenje usmjerenje4 = new Usmjerenje();
            usmjerenje4.setNaziv("ESKE");
            em.persist(usmjerenje4);
            System.out.println("✔ Usmjerenje dodato u bazu.");

            Predmet predmet = new Predmet();
            predmet.setNaziv("Osnovi Programiranja");
            //predmet.setSemestar(2);
            predmet.getUsmjerenja().add(usmjerenje);
            em.persist(predmet);
            System.out.println("✔ Predmet dodat u bazu i povezan sa usmjerenjem.");

            Predmet predmet2 = new Predmet();
            predmet2.setNaziv("Baze podataka");
            //predmet2.setSemestar(4);
            predmet2.getUsmjerenja().add(usmjerenje);
            em.persist(predmet2);
            System.out.println("✔ Drugi predmet dodat i vezan za isto usmjerenje.");

            Predmet predmet3 = new Predmet();
            predmet3.setNaziv("Fizika");
            //predmet3.setSemestar(4);
            predmet3.getUsmjerenja().add(usmjerenje3);
            em.persist(predmet3);

            Grupa grupa1 = new Grupa();
            grupa1.setOznaka("1a");
            grupa1.setTip(TipGrupe.PREDAVANJA);
            grupa1.setSemestar(semestri.getFirst());
            em.persist(grupa1);
            System.out.println("✔ Prva grupa dodana");

            Grupa grupa2 = new Grupa();
            grupa2.setOznaka("2b");
            grupa2.setTip(TipGrupe.AUDITORNE);
            grupa2.setSemestar(semestri.get(3));
            em.persist(grupa2);
            System.out.println("✔ Druga grupa dodana");

            Grupa grupa3 = new Grupa();
            grupa3.setOznaka("3b");
            grupa3.setTip(TipGrupe.PREDAVANJA);
            grupa3.setSemestar(semestri.getFirst());
            em.persist(grupa3);
            System.out.println("✔ Treca grupa dodana");

            Grupa grupa4 = new Grupa();
            grupa4.setOznaka("3b");
            grupa4.setTip(TipGrupe.LABORATORIJSKE);
            grupa4.setSemestar(semestri.getFirst());
            em.persist(grupa4);
            System.out.println("✔ Cetvrta grupa dodana");

            Raspored raspored1 = new Raspored();
            raspored1.setPredmet(predmet);
            raspored1.setGrupa(grupa1);
            raspored1.setDan("PON");
            raspored1.setVrijemePocetka(LocalTime.parse("08:00"));
            raspored1.setVrijemeKraja(LocalTime.parse("11:00"));
            raspored1.setDatum(LocalDate.parse("2025-07-07"));
            raspored1.setTipCasa(TipGrupe.PREDAVANJA);
            raspored1.setNastavnik(nastavnik1);
            raspored1.setSala(sala);
            em.persist(raspored1);


            Raspored raspored2 = new Raspored();
            raspored2.setPredmet(predmet2);
            raspored2.setGrupa(grupa2);
            raspored2.setDan("UTO");
            raspored2.setVrijemePocetka(LocalTime.parse("08:00"));
            raspored2.setVrijemeKraja(LocalTime.parse("10:00"));
            raspored2.setDatum(LocalDate.parse("2025-07-08"));
            raspored2.setTipCasa(TipGrupe.AUDITORNE);
            raspored2.setNastavnik(nastavnik2);
            raspored2.setSala(sala);
            em.persist(raspored2);

            Raspored raspored3 = new Raspored();
            raspored3.setPredmet(predmet3);
            raspored3.setGrupa(grupa3);
            raspored3.setDan("CET");
            raspored3.setVrijemePocetka(LocalTime.parse("14:00"));
            raspored3.setVrijemeKraja(LocalTime.parse("17:00"));
            raspored3.setDatum(LocalDate.parse("2025-08-22"));
            raspored3.setTipCasa(TipGrupe.PREDAVANJA);
            raspored3.setNastavnik(nastavnik1);
            raspored3.setSala(sala);
            em.persist(raspored3);

            Raspored raspored4 = new Raspored();
            raspored4.setPredmet(predmet);
            raspored4.setGrupa(grupa4);
            raspored4.setDan("UTO");
            raspored4.setVrijemePocetka(LocalTime.parse("08:00"));
            raspored4.setVrijemeKraja(LocalTime.parse("10:00"));
            raspored4.setDatum(LocalDate.parse("2025-07-08"));
            raspored4.setTipCasa(TipGrupe.AUDITORNE);
            raspored4.setNastavnik(nastavnik3);
            raspored4.setSala(sala1);
            em.persist(raspored4);

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
