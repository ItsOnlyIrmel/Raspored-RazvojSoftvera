package controller;

import dao.KorisnikDAO;
import model.*;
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
                    new NastavnikPanel((Nastavnik) korisnik);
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
