package TEST;

import dao.ProdekanDAO;
import jakarta.persistence.EntityManager;
import model.Prodekan;
import util.JPAUtil;
import util.PasswordUtil; // OBAVEZNO dodajte import za PasswordUtil

public class TestProdekanDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        ProdekanDAO dao = new ProdekanDAO(em);

        try {
            em.getTransaction().begin();

            Prodekan novi = new Prodekan();
            novi.setUsername("hazimm");

            String lozinkaZaCuvanje = "1234";
            novi.setPassword(PasswordUtil.hashPassword(lozinkaZaCuvanje));

            dao.insert(novi);
            System.out.println("✔ Prodekan 'hazimm' dodat sa hesiranom lozinkom.");

            Prodekan pronadjen = dao.findById(novi.getID());
            if (pronadjen != null) {
                System.out.println("✔ Pronađen prodekan: " + pronadjen.getUsername());
            }

            System.out.println("\n--- Testiranje Logina ---");
            Prodekan korisnikZaLogin = dao.findByUsername("hazimm");
            if (korisnikZaLogin != null) {
                if (PasswordUtil.checkPassword("1234", korisnikZaLogin.getPassword())) {
                    System.out.println("✔ Login uspješan za: " + korisnikZaLogin.getUsername());
                } else {
                    System.out.println("❌ Login neuspješan: Pogrešna lozinka.");
                }
            } else {
                System.out.println("❌ Login neuspješan: Korisnik nije pronađen.");
            }

            System.out.println("\n--- Testiranje Ažuriranja ---");
            Prodekan zaUpdate = dao.findById(novi.getID());
            if (zaUpdate != null) {
                zaUpdate.setUsername("hazim.novi");
                String novaLozinka = "nova123";
                zaUpdate.setPassword(PasswordUtil.hashPassword(novaLozinka));
                System.out.println("✔ Ažuriran prodekan na username 'hazim.novi'.");
            }

            //dao.deleteById(novi.getID());
            //System.out.println("✔ Prodekan obrisan.");

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            JPAUtil.close();
        }
    }
}