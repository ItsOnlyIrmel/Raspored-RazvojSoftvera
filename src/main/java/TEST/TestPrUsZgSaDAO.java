package TEST;

import dao.*;
import jakarta.persistence.EntityManager;
import model.*;
import util.JPAUtil;

import java.util.List;

public class TestPrUsZgSaDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO zgradaDAO = new ZgradaDAO(em);
        SalaDAO salaDAO = new SalaDAO(em);
        UsmjerenjeDAO usmjerenjeDAO = new UsmjerenjeDAO(em);
        PredmetDAO predmetDAO = new PredmetDAO(em);

        try {
            em.getTransaction().begin();

            System.out.println("\n--- TEST ZGRADA ---");
            Zgrada z = new Zgrada();
            z.setNaziv("Zgrada A");
            zgradaDAO.insert(z);
            System.out.println("✔ Zgrada dodana.");

            Zgrada zNadjen = zgradaDAO.findByNaziv("Zgrada A");
            System.out.println("✔ Nadjena zgrada: " + zNadjen.getNaziv());

            zNadjen.setNaziv("Zgrada B");
            em.merge(zNadjen);
            System.out.println("✔ Zgrada ažurirana.");

            // em.remove(zNadjen);
            // System.out.println("✔ Zgrada obrisana.");

            System.out.println("\n--- TEST SALA ---");
            Sala s = new Sala();
            s.setNaziv("Sala 101");
            s.setZgrada(zNadjen);
            salaDAO.insert(s);
            System.out.println("✔ Sala dodana.");

            Sala sNadjena = salaDAO.findByNaziv("Sala 101");
            System.out.println("✔ Nadjena sala: " + sNadjena.getNaziv());

            sNadjena.setNaziv("Sala 102");
            em.merge(sNadjena);
            System.out.println("✔ Sala ažurirana.");

            // em.remove(sNadjena);
            // System.out.println("✔ Sala obrisana.");

            System.out.println("\n--- TEST USMJERENJE ---");
            Usmjerenje u = new Usmjerenje();
            u.setNaziv("Računarstvo");
            usmjerenjeDAO.insert(u);
            System.out.println("✔ Usmjerenje dodano.");

            Usmjerenje uNadjeno = usmjerenjeDAO.findByNaziv("Računarstvo");
            System.out.println("✔ Nadjeno usmjerenje: " + uNadjeno.getNaziv());

            uNadjeno.setNaziv("Softversko inž.");
            em.merge(uNadjeno);
            System.out.println("✔ Usmjerenje ažurirano.");

            // em.remove(uNadjeno);
            // System.out.println("✔ Usmjerenje obrisano.");

            System.out.println("\n--- TEST PREDMET ---");
            Predmet p = new Predmet();
            p.setNaziv("Programiranje");
            //p.setSemestar();
            p.getUsmjerenja().add(uNadjeno);
            predmetDAO.insert(p);
            System.out.println("✔ Predmet dodat.");

            Predmet pNadjen = predmetDAO.findByNazivISemestar("Programiranje", 2);
            if (pNadjen != null) {
                System.out.println("✔ Nadjen predmet: " + pNadjen.getNaziv());
            }

            //predmetDAO.updateById(pNadjen.getId(), "Programiranje II", 3);

            // Test duplikata:
            Predmet duplikat = predmetDAO.findByNazivISemestar("Programiranje II", 3);
            if (duplikat != null) {
                System.out.println("✔ Provjera duplikata prošla (predmet postoji).");
            }

            // predmetDAO.deleteById(pNadjen.getId());
            // System.out.println("✔ Predmet obrisan.");

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
