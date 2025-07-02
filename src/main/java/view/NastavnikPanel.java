package view;

import model.Nastavnik;
import javax.swing.*;
import java.awt.*;

public class NastavnikPanel extends JFrame {
    private Nastavnik nastavnik;

    public NastavnikPanel(Nastavnik nastavnik) {
        this.nastavnik = nastavnik;
        setTitle("Nastavnik - Interaktivni raspored");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JLabel welcomeLabel = new JLabel("Dobrodošli, nastavnik " + nastavnik.getUsername(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        add(welcomeLabel);

        setVisible(true);
    }
}
