package TEST;

import dao.ProdekanDAO;
import jakarta.persistence.EntityManager;
import model.Prodekan;
import util.JPAUtil;

public class TestProdekanDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        ProdekanDAO dao = new ProdekanDAO(em);

        try {
            em.getTransaction().begin();

            //CREATE
            Prodekan novi = new Prodekan();
            novi.setUsername("hazimm");
            novi.setPassword("1234");
            dao.insert(novi);
            System.out.println("✔ Prodekan dodat.");

            //READ by ID
            Prodekan pronadjen = dao.findById(novi.getID());
            if (pronadjen != null) {
                System.out.println("✔ Pronađen prodekan: " + pronadjen.getUsername());
            }

            //READ by username/password
            Prodekan login = dao.findByUsernameAndPassword("hazimm", "1234");
            if (login != null) {
                System.out.println("✔ Login uspješan za: " + login.getUsername());
            }

            //UPDATE
            dao.updateById(novi.getID(), "hazim_updated", "nova123");
            System.out.println("✔ Ažuriran prodekan.");

            //DELETE
            //dao.deleteById(novi.getID());
            //System.out.println("✔ Prodekan obrisan.");

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
