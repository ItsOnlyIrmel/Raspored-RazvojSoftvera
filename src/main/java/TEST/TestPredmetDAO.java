package TEST;

import dao.PredmetDAO;
import jakarta.persistence.EntityManager;
import model.Predmet;
import util.JPAUtil;

import java.util.List;

public class TestPredmetDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        PredmetDAO dao = new PredmetDAO(em);

        try {
            em.getTransaction().begin();

            // CREATE - dodaj novi predmet
            Predmet novi = new Predmet();
            novi.setNaziv("Matematika");
            novi.setSemestar(1);
            dao.insert(novi);
            System.out.println("✔ Predmet dodat.");

            // READ by ID
            Predmet pronadjen = dao.findId(novi.getId());
            if (pronadjen != null) {
                System.out.println("✔ Pronađen predmet: " + pronadjen.getNaziv() + ", semestar: " + pronadjen.getSemestar());
            }

            // READ by naziv i semestar
            Predmet pronadjen2 = dao.findByNazivISemestar("Matematika", 1);
            if (pronadjen2 != null) {
                System.out.println("✔ Pronađen predmet po nazivu i semestru: " + pronadjen2.getNaziv());
            }

            // READ all
            List<Predmet> sviPredmeti = dao.findAll();
            System.out.println("✔ Ukupno predmeta u bazi: " + sviPredmeti.size());

            // UPDATE
            dao.updateById(novi.getId(), "Matematika 2", 2);
            Predmet azuriran = dao.findId(novi.getId());
            System.out.println("✔ Ažuriran predmet: " + azuriran.getNaziv() + ", semestar: " + azuriran.getSemestar());

            // DELETE
            // dao.deleteById(novi.getId());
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
