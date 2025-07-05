package TEST;

import dao.SalaDAO;
import jakarta.persistence.EntityManager;
import model.Sala;
import model.Zgrada;
import util.JPAUtil;

public class TestSalaDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        SalaDAO dao = new SalaDAO(em);

        try {
            em.getTransaction().begin();

            // 1. Prvo kreiraj zgradu
            Zgrada zgrada = new Zgrada();
            zgrada.setNaziv("Glavna zgrada");
            em.persist(zgrada); // obavezno persistiraj zgradu

            // 2. Kreiraj novu salu i poveži sa zgradom
            Sala novaSala = new Sala();
            novaSala.setNaziv("A101");
            novaSala.setZgrada(zgrada); // ✅ ispravno!
            dao.insert(novaSala);
            System.out.println("✔ Sala dodata.");

            // READ by ID
            Sala pronadjenaSala = dao.findById(novaSala.getId());
            if (pronadjenaSala != null) {
                System.out.println("✔ Pronađena sala: " + pronadjenaSala.getNaziv() + ", " + pronadjenaSala.getZgrada().getNaziv());
            }

            // UPDATE — napravi novu zgradu za ažuriranje
            /*
            zgrada.setNaziv("Novi objekat");
            //em.persist(zgrada);
            dao.updateById(novaSala.getId(), "A102", zgrada.getNaziv()); // ➕ moraš prilagoditi DAO metodu

            // Potvrdi update čitanjem ponovo
            Sala azuriranaSala = dao.findById(novaSala.getId());
            if (azuriranaSala != null) {
                System.out.println("✔ Nova sala: " + azuriranaSala.getNaziv() + ", " + azuriranaSala.getZgrada().getNaziv());
            }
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
