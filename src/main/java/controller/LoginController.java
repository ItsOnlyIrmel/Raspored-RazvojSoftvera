package controller;

import dao.KorisnikDAO;
import model.*;
import service.NastavnikService;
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
        if ((username == null || username.isBlank()) && (password == null || password.isBlank())) {
            // Automatski login ukoliko se ne unesu podaci
            Student guestStudent = new Student();
            guestStudent.setUsername("guest");

            loginFrame.dispose();
            JFrame studentFrame = new JFrame("Student Panel");
            studentFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            studentFrame.setSize(1000, 800);
            studentFrame.setLocationRelativeTo(null);
            studentFrame.setContentPane(new StudentPanel(guestStudent));
            studentFrame.setVisible(true);
            return;
        }

        if (username == null || username.isBlank()) {
            JOptionPane.showMessageDialog(loginFrame, "Molimo unesite korisničko ime.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (password == null || password.isBlank()) {
            JOptionPane.showMessageDialog(loginFrame, "Molimo unesite lozinku.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Korisnik korisnik = KorisnikDAO.findByUsername(username);
        if (korisnik == null) {
            JOptionPane.showMessageDialog(loginFrame, "Nepostojeći korisnik.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Pretpostavimo da KorisnikDAO.login(username, password) vraća korisnika ako su podaci ispravni
        Korisnik loginKorisnik = KorisnikDAO.login(username, password);
        if (loginKorisnik == null) {
            JOptionPane.showMessageDialog(loginFrame, "Pogrešna šifra.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Ako je došlo do uspešnog logina:
        loginFrame.dispose();
        switch (loginKorisnik.getUloga()) {
            case "prodekan":
                JFrame prodekanFrame = new JFrame("Prodekan Panel");
                prodekanFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                prodekanFrame.setSize(1200, 900);
                prodekanFrame.setLocationRelativeTo(null);
                prodekanFrame.setContentPane(new ProdekanPanel((Prodekan) loginKorisnik));
                prodekanFrame.setVisible(true);
                break;
            case "nastavnik":
                EntityManager em = emf.createEntityManager();
                NastavnikService nastavnikService = new NastavnikService(em, (Nastavnik) loginKorisnik);
                JFrame nastavnikFrame = new JFrame("Panel nastavnika");
                nastavnikFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                nastavnikFrame.setSize(900, 700);
                nastavnikFrame.setLocationRelativeTo(null);
                nastavnikFrame.add(new NastavnikPanel((Nastavnik) loginKorisnik, nastavnikService));
                nastavnikFrame.setVisible(true);
                break;
            case "student":
                JFrame studentFrame = new JFrame("Student Panel");
                studentFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                studentFrame.setSize(1000, 800);
                studentFrame.setLocationRelativeTo(null);
                studentFrame.setContentPane(new StudentPanel((Student) loginKorisnik));
                studentFrame.setVisible(true);
                break;
        }
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
