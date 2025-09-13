package view;

import javax.swing.*;
import java.awt.*;

/**
 * Glavni meni za nastavnika sa 3 glavne akcije.
 * Kao i Header, ovaj panel prima akcije (Runnable) koje treba izvršiti.
 */
public class NastavnikMainMenuPanel extends JPanel {

    public NastavnikMainMenuPanel(Runnable showScheduleAction, Runnable openReservationDialogAction, Runnable openReportDialogAction) {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));

        // Naslov
        JLabel titleLabel = new JLabel("Glavni Meni", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Panel sa dugmadima
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false); // Prozirna pozadina
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        Dimension buttonSize = new Dimension(300, 80);

        JButton rasporedBtn = createStyledButton("Prikaži Raspored", new Color(110, 190, 250), buttonSize);
        JButton rezervacijaBtn = createStyledButton("Kreiraj Rezervaciju", new Color(144, 238, 144), buttonSize);
        JButton izvjestajBtn = createStyledButton("Generiši Izvještaj", new Color(255, 182, 193), buttonSize);

        // Povezivanje dugmadi sa proslijeđenim akcijama
        rasporedBtn.addActionListener(e -> showScheduleAction.run());
        rezervacijaBtn.addActionListener(e -> openReservationDialogAction.run());
        izvjestajBtn.addActionListener(e -> openReportDialogAction.run());

        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonPanel.add(rasporedBtn, gbc);
        gbc.gridy = 1;
        buttonPanel.add(rezervacijaBtn, gbc);
        gbc.gridy = 2;
        buttonPanel.add(izvjestajBtn, gbc);

        // Dodajemo panel sa dugmadima u centar glavnog panela
        add(buttonPanel, BorderLayout.CENTER);
    }

    private JButton createStyledButton(String text, Color color, Dimension size) {
        JButton button = new JButton(text);
        button.setPreferredSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(color.darker()));
        return button;
    }
}