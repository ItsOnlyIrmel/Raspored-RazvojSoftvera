package TEST;

import dao.StudentDAO;
import jakarta.persistence.EntityManager;
import model.Student;
import util.JPAUtil;

public class TestStudentDAO {
    public static void main(String[] args) {
        EntityManager em = JPAUtil.getEntityManager();
        StudentDAO dao = new StudentDAO(em);

        try {
            em.getTransaction().begin();

            // TEST CREATE
            Student novi = new Student();
            novi.setUsername("student1");
            novi.setPassword("pass123");
            novi.setIndeks("novi indeks");

            dao.insert(novi);
            System.out.println("✔ Student dodat.");

            // TEST READ by ID
            Student pronadjen = dao.findById(novi.getID());
            if (pronadjen != null) {
                System.out.println("✔ Pronađen student: " + pronadjen.getUsername());
            }

            // TEST LOGIN (findByUsernameAndPassword)
            Student login = dao.findByUsernameAndPassword(novi.getUsername(), novi.getPassword());
            if (login != null) {
                System.out.println("✔ Login uspješan za: " + login.getUsername());
            }

            // TEST UPDATE
            dao.updateById(novi.getID(), "student_updated", "novaLozinka");
            Student azuriran = dao.findById(novi.getID());
            if (azuriran != null && azuriran.getUsername().equals("student_updated")) {
                System.out.println("✔ Ažuriran student.");
            }

            // TEST DELETE
            // dao.deleteById(novi.getID());
            // System.out.println("✔ Student obrisan.");

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
