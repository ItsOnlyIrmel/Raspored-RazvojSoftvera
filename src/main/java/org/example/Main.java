package org.example;
import dao.PredmetDAO;
import jakarta.persistence.EntityManager;
import model.Predmet;
import util.JPAUtil;
import view.LoginFrame;

public class    Main {
    public static void main(String[] args) {

        //new LoginFrame();
        // 1. Dobijamo EntityManager iz JPAUtil
        EntityManager em = JPAUtil.getEntityManager();

        // 2. Kreiramo DAO
        PredmetDAO predmetDAO = new PredmetDAO(em);

        // 3. Početak transakcije
        em.getTransaction().begin();

        // 4. Pravljenje novog predmeta
        Predmet p = new Predmet();
        p.setNaziv("Baze podataka");
        p.setSemestar(4);

        // 5. Unos u bazu
        predmetDAO.insert(p);

        // 6. Commit transakcije
        em.getTransaction().commit();

        // 7. Zatvaranje EntityManagera
        em.close();

        System.out.println("Predmet uspješno unesen.");
    }
}

