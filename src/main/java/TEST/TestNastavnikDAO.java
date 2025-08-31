package TEST;

import dao.NastavnikDAO;
import jakarta.persistence.EntityManager;
import model.Nastavnik;
import util.JPAUtil;

public class TestNastavnikDAO {
    public static void main(String[] args) {
        EntityManager em=JPAUtil.getEntityManager();
        NastavnikDAO dao=new NastavnikDAO(em);
        try {

            em.getTransaction().begin();
            //TEST CREATE
            Nastavnik novi=new Nastavnik();
            novi.setUsername("emirmeskovic");
            novi.setPassword("123");
            novi.setZvanje("doktor");
            novi.setOdsjek("RI");
            novi.setIme("Emir");
            novi.setPrezime("Meskovic");
            dao.insert(novi);
            System.out.println("✔ Nastavnik dodat.");
            //TEST READ
            Nastavnik pronadjen=dao.findById(novi.getId());
            if(pronadjen!=null){
                System.out.println("✔ Pronađen nastavnik: " + pronadjen.getUsername());
            }
            //LOGIN
            Nastavnik login=dao.findByUsernameAndPassword(novi.getUsername(), novi.getPassword());
                if(login!=null){
                    System.out.println("✔ Login uspješan za: " + login.getUsername());
                }


            //TEST UPDATE

//            dao.updateById(novi.getID(), "huso_updated2", "nova123");
//            if(novi.getUsername().equals("huso_updated")) {
//                System.out.println("azuriran");
//            }


            //TEST DELETE
            //dao.deleteById(novi.getID());
            //System.out.println("✔ Nastavnik obrisan.");

            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        }finally {
            em.close();
        }
    }
}
