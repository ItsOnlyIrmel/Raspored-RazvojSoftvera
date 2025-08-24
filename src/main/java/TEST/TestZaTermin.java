package TEST;

import jakarta.persistence.EntityManager;
import model.*;
import util.JPAUtil;

public class TestZaTermin {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            // 0. Očisti stare podatke (redoslijed je bitan zbog FK veza!)
            em.createQuery("DELETE FROM Raspored").executeUpdate();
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



            // 1. Kreiraj i dodaj nastavnike,prodekane i studente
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

            // 1. Kreiraj i dodaj prodekane
            Prodekan prodekan1 = new Prodekan();
            prodekan1.setUsername("adel");
            prodekan1.setPassword("12345");

            em.persist(prodekan1);
            System.out.println("✔ Prodekan Adel dodat u bazu.");

            Prodekan prodekan2 = new Prodekan();
            prodekan2.setUsername("bajro");
            prodekan2.setPassword("12345");

            em.persist(prodekan2);
            System.out.println("✔ Prodekan Bajro dodat u bazu.");

            Prodekan prodekan3 = new Prodekan();
            prodekan3.setUsername("cemal");
            prodekan3.setPassword("12345");
            em.persist(prodekan3);
            System.out.println("✔ Prodekan Cemal dodat u bazu.");

            //studenti
            // 2. Kreiraj i dodaj studente
            Student student1 = new Student();
            student1.setUsername("amir");
            student1.setPassword("12345");
            student1.setIndeks("2025/001");
            em.persist(student1);
            System.out.println("✔ Student Amir dodat u bazu.");

            Student student2 = new Student();
            student2.setUsername("sara");
            student2.setPassword("12345");
            student2.setIndeks("2025/002");
            em.persist(student2);
            System.out.println("✔ Student Sara dodat u bazu.");

            Student student3 = new Student();
            student3.setUsername("nina");
            student3.setPassword("12345");
            student3.setIndeks("2025/003");
            em.persist(student3);
            System.out.println("✔ Student Nina dodat u bazu.");



            // 2. Kreiraj i dodaj zgrade
            Zgrada zgrada = new Zgrada();
            zgrada.setNaziv("Elektrotehnicki fakultet");
            em.persist(zgrada);

            Zgrada zgrada1 = new Zgrada();
            zgrada1.setNaziv("Tehnoloski fakultet");
            em.persist(zgrada1);
            System.out.println("✔ Zgrada dodata u bazu.");

            // 3. Kreiraj i dodaj salu vezanu za zgradu
            Sala sala = new Sala();
            sala.setNaziv("Amfiteatar 1");
            sala.setZgrada(zgrada); // povezivanje sa zgradom
            em.persist(sala);

            Sala sala1 = new Sala();
            sala1.setNaziv("Amfiteatar 2");
            sala1.setZgrada(zgrada1); // povezivanje sa zgradom
            em.persist(sala1);
            System.out.println("✔ Sala dodata u bazu.");

            // 4. Kreiraj i dodaj semestre (1-4 godina, zimski i ljetni)
            int brojSemestra = 1;
            for (int godina = 1; godina <= 4; godina++) {
                // Zimski
                Semestar zimski = new Semestar();
                zimski.setBroj(brojSemestra++);
                zimski.setTip("Godina " + godina + " - Zimski");
                zimski.setAkademskaGodina(godina);
                em.persist(zimski);

                // Ljetni
                Semestar ljetni = new Semestar();
                ljetni.setBroj(brojSemestra++);
                ljetni.setTip("Godina " + godina + " - Ljetni");
                ljetni.setAkademskaGodina(godina);
                em.persist(ljetni);
            }
            System.out.println("✔ Svi semestri dodani u bazu.");

            // 5. Kreiraj i dodaj usmjerenje
            Usmjerenje usmjerenje = new Usmjerenje();
            usmjerenje.setNaziv("RI");
            em.persist(usmjerenje);

            Usmjerenje usmjerenje1 = new Usmjerenje();
            usmjerenje1.setNaziv("AR");
            em.persist(usmjerenje1);

            Usmjerenje usmjerenje2 = new Usmjerenje();
            usmjerenje2.setNaziv("TK.");
            em.persist(usmjerenje2);

            Usmjerenje usmjerenje3 = new Usmjerenje();
            usmjerenje3.setNaziv("EEMS");
            em.persist(usmjerenje3);

            Usmjerenje usmjerenje4 = new Usmjerenje();
            usmjerenje4.setNaziv("ESKE");
            em.persist(usmjerenje4);
            System.out.println("✔ Usmjerenje dodato u bazu.");

            // 6. Kreiraj predmet i poveži ga sa usmjerenjem
            Predmet predmet = new Predmet();
            predmet.setNaziv("Programiranje");
            predmet.setSemestar(2);
            predmet.getUsmjerenja().add(usmjerenje); // many-to-many veza
            em.persist(predmet);
            System.out.println("✔ Predmet dodat u bazu i povezan sa usmjerenjem.");

            // 7. Dodaj još jedan predmet na isto usmjerenje
            Predmet predmet2 = new Predmet();
            predmet2.setNaziv("Baze podataka");
            predmet2.setSemestar(4);
            predmet2.getUsmjerenja().add(usmjerenje);
            em.persist(predmet2);
            System.out.println("✔ Drugi predmet dodat i vezan za isto usmjerenje.");

            Predmet predmet3 = new Predmet();
            predmet3.setNaziv("Fizika");
            predmet3.setSemestar(4);
            predmet3.getUsmjerenja().add(usmjerenje3);
            em.persist(predmet3);

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
