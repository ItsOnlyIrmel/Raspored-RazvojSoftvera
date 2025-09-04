package controller;

import dao.KorisnikDAO;
import model.*;
import service.NastavnikService;
import util.JPAUtil;
import util.PasswordUtil;
import view.NastavnikPanel;
import view.ProdekanPanel.ProdekanPanel;
import view.StudentPanel;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;

import javax.swing.*;
import java.awt.*;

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

        if (!PasswordUtil.checkPassword(password, korisnik.getPassword())) {
            JOptionPane.showMessageDialog(loginFrame, "Pogrešna šifra.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginFrame.dispose();
        if (korisnik.isPotrebnaPromjenaLozinke()) {
            prikaziProzorZaPromjenuLozinke(korisnik);
        } else {
            otvoriGlavniProzor(korisnik);
        }
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
    private static void otvoriGlavniProzor(Korisnik korisnik) {
        switch (korisnik.getUloga()) {
            case "prodekan":
                JFrame prodekanFrame = new JFrame("Prodekan Panel");
                prodekanFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                prodekanFrame.setSize(1200, 900);
                prodekanFrame.setLocationRelativeTo(null);
                prodekanFrame.setContentPane(new ProdekanPanel((Prodekan) korisnik));
                prodekanFrame.setVisible(true);
                break;
            case "nastavnik":
                EntityManager em = emf.createEntityManager();
                NastavnikService nastavnikService = new NastavnikService((Nastavnik) korisnik);
                JFrame nastavnikFrame = new JFrame("Panel nastavnika");
                nastavnikFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                nastavnikFrame.setSize(900, 700);
                nastavnikFrame.setLocationRelativeTo(null);
                nastavnikFrame.add(new NastavnikPanel((Nastavnik) korisnik, nastavnikService));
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
    }
    private static void prikaziProzorZaPromjenuLozinke(Korisnik korisnik) {
        JDialog dialog = new JDialog((Frame) null, "Promjena Inicijalne Lozinke", true);
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(null);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel infoLabel = new JLabel("<html><center>Dobrodošli! Pošto se prijavljujete prvi put,<br>morate postaviti novu lozinku.</center></html>", SwingConstants.CENTER);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(infoLabel, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        JPasswordField novaLozinkaField = new JPasswordField();
        JPasswordField potvrdiLozinkuField = new JPasswordField();
        form.add(new JLabel("Nova lozinka:"));
        form.add(novaLozinkaField);
        form.add(new JLabel("Potvrdi lozinku:"));
        form.add(potvrdiLozinkuField);
        dialog.add(form, BorderLayout.CENTER);

        JButton sacuvajBtn = new JButton("Sačuvaj Novu Lozinku");
        sacuvajBtn.addActionListener(e -> {
            String novaLozinka = new String(novaLozinkaField.getPassword());
            String potvrdaLozinke = new String(potvrdiLozinkuField.getPassword());

            if (novaLozinka.length() < 6) {
                JOptionPane.showMessageDialog(dialog, "Lozinka mora imati najmanje 6 karaktera.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!novaLozinka.equals(potvrdaLozinke)) {
                JOptionPane.showMessageDialog(dialog, "Lozinke se ne poklapaju.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                promijeniLozinku(korisnik.getID(), novaLozinka);
                JOptionPane.showMessageDialog(dialog, "Lozinka uspješno promijenjena. Sada ćete biti preusmjereni.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                otvoriGlavniProzor(korisnik);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(sacuvajBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
    public static void promijeniLozinku(Integer korisnikId, String novaLozinka) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Korisnik korisnik = em.find(Korisnik.class, korisnikId);
            if (korisnik != null) {
                korisnik.setPassword(PasswordUtil.hashPassword(novaLozinka));
                korisnik.setPotrebnaPromjenaLozinke(false);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw new RuntimeException("Došlo je do greške pri promjeni lozinke.", e);
        } finally {
            if (em.isOpen()) em.close();
        }
    }
}
