package controller;

import dao.KorisnikDAO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import model.*;
import service.NastavnikService;
import view.NastavnikPanel;
import view.ProdekanPanel;
import view.StudentPanel;

import javax.swing.*;

public class LoginController {
    public static void login(String username, String password, JFrame frame) {
        Korisnik korisnik = KorisnikDAO.login(username, password);
        if (korisnik != null) {
            frame.dispose();
            switch (korisnik.getUloga()) {
                case "prodekan":
                    new ProdekanPanel((Prodekan) korisnik);
                    break;
                case "nastavnik":
                    // Create EntityManagerFactory and EntityManager (should ideally be reused or injected)
                    EntityManagerFactory emf = Persistence.createEntityManagerFactory("mojaPU");
                    EntityManager em = emf.createEntityManager();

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
                    new StudentPanel((Student) korisnik);
                    break;
            }
        } else {
            JOptionPane.showMessageDialog(frame, "Neispravni podaci!", "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }
}
