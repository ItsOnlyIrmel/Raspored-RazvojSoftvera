package TEST;

import dao.ZgradaDAO;
import jakarta.persistence.EntityManager;
import model.Zgrada;
import util.JPAUtil;

import java.util.List;

public class TestZgradaDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        ZgradaDAO dao = new ZgradaDAO(em);

        try {
            em.getTransaction().begin();

            // CREATE
            Zgrada zgrada = new Zgrada();
            zgrada.setNaziv("Test Zgrada 1");
            dao.insert(zgrada);
            System.out.println("✔ Zgrada dodata.");

            // READ by ID
            Zgrada pronadjena = dao.findById(zgrada.getId());
            if (pronadjena != null) {
                System.out.println("✔ Pronađena zgrada po ID: " + pronadjena.getNaziv());
            }

            // READ by naziv
            Zgrada poNazivu = dao.findByNaziv("Test Zgrada 1");
            if (poNazivu != null) {
                System.out.println("✔ Pronađena zgrada po nazivu: " + poNazivu.getNaziv());
            }

            // READ all
            List<Zgrada> sveZgrade = dao.findAll();
            System.out.println("✔ Sve zgrade:");
            for (Zgrada z : sveZgrade) {
                System.out.println("- " + z.getId() + ": " + z.getNaziv());
            }

            // UPDATE
            /*
            dao.updateById(zgrada.getId(), "Test Zgrada 1 - Ažurirano");
            System.out.println("✔ Zgrada ažurirana.");

            // DELETE
            dao.deleteById(zgrada.getId());
            System.out.println("✔ Zgrada obrisana.");
            */
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }


}
