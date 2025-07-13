package controller;

import dao.KorisnikDAO;
import model.*;
import service.NastavnikService;
import service.ProdekanService;
import view.NastavnikPanel;
import view.ProdekanPanel.ProdekanPanel;
import view.StudentPanel;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class LoginController {
    private static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("mojaPU");

    public static void login(String username, String password, JFrame loginFrame) {
        Korisnik korisnik = KorisnikDAO.login(username, password);
        EntityManager em = emf.createEntityManager();
        if (korisnik != null) {
            loginFrame.dispose(); // Zatvori login prozor
            switch (korisnik.getUloga()) {

                case "prodekan":
                    //EntityManager em = emf.createEntityManager();
                    ProdekanService service = new ProdekanService();
                    JFrame prodekanFrame = new JFrame("Prodekan Panel");
                    prodekanFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    prodekanFrame.setSize(1200, 900);
                    prodekanFrame.setLocationRelativeTo(null);
                    prodekanFrame.setContentPane(new ProdekanPanel((Prodekan) korisnik));
                    prodekanFrame.setVisible(true);
                    break;

                case "nastavnik":
                    //EntityManagerFactory emf = Persistence.createEntityManagerFactory("mojaPU");
                    //EntityManager em = emf.createEntityManager();

                    Nastavnik nastavnikUser = (Nastavnik) korisnik;
                    NastavnikService nastavnikService = new NastavnikService(em, nastavnikUser);

                    JFrame nastavnikFrame = new JFrame("Panel nastavnika");
                    nastavnikFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    nastavnikFrame.setSize(900, 700);
                    nastavnikFrame.setLocationRelativeTo(null);
                    nastavnikFrame.add(new NastavnikPanel(nastavnikUser, nastavnikService));
                    nastavnikFrame.setVisible(true);
                    break;
                case "student":
                    JFrame studentFrame = new JFrame("Student Panel");
                    studentFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    studentFrame.setSize(1000, 800);
                    studentFrame.setLocationRelativeTo(null);
                    studentFrame.setContentPane(new StudentPanel((Student) korisnik));
                    studentFrame.setVisible(true);
                    break;
            }
        } else {
            JOptionPane.showMessageDialog(loginFrame, "Neispravni podaci!", "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
