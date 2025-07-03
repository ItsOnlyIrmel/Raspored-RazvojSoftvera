package org.example;
import dao.NastavnikDAO;
import dao.PredmetDAO;
import dao.ProdekanDAO;
import jakarta.persistence.EntityManager;
import model.Nastavnik;
import model.Predmet;
import model.Prodekan;
import util.JPAUtil;
import view.LoginFrame;

public class    Main {
    public static void main(String[] args) {

        //new LoginFrame();
        // 1. Dobijamo EntityManager iz JPAUtil
        EntityManager em = JPAUtil.getEntityManager();

        // 2. Kreiramo DAO
        NastavnikDAO nastavnikDAO = new NastavnikDAO(em);
        new LoginFrame();
        // 3. Početak transakcije
        em.getTransaction().begin();

        // 4. Pravljenje novog predmeta
  //      Nastavnik p = new Nastavnik("user", "12314");

        // 5. Unos u bazu
   //    nastavnikDAO.insert(p);
//       Prodekan p = prodekanDAO.findByUsernameAndPassword("Mesak", "123142");
//       Integer ajdi = p.getID();
//       prodekanDAO.deleteById(ajdi);
//        // 6. Commit transakcije
//        em.getTransaction().commit();

        // 7. Zatvaranje EntityManagera
//        em.close();

    }
}

