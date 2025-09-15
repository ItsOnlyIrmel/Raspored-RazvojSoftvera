package view;

import javax.swing.*;
import java.awt.*;

public class NastavnikMainMenuPanel extends JPanel {

    public NastavnikMainMenuPanel(Runnable showScheduleAction,
                                  Runnable openReservationDialogAction,
                                  Runnable openReportDialogAction,
                                  Runnable showStudentPanelAction)  {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));

        // === HEADER PANEL SA ODJAVOM ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(60, 63, 65)); // tamna traka
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel titleLabel = new JLabel("Dobrodošli, Nastavniče", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Odjavi se");
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();
                SwingUtilities.invokeLater(LoginFrame::new);
            }
        });

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logoutPanel.setBackground(new Color(60, 63, 65));
        logoutPanel.add(logoutBtn);
        headerPanel.add(logoutPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // === CENTRALNI PANEL SA GLAVNIM OPCIJAMA ===
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        Dimension buttonSize = new Dimension(300, 80);

        JButton rasporedBtn = createStyledButton("Prikaži raspored", new Color(110, 190, 250), buttonSize);
        JButton rezervacijaBtn = createStyledButton("Kreiraj rezervaciju", new Color(144, 238, 144), buttonSize);
        JButton izvjestajBtn = createStyledButton("Generiši izvještaj", new Color(255, 182, 193), buttonSize);
        JButton studentPanelBtn = createStyledButton("Prikaži panel studenta", new Color(70, 130, 180), buttonSize);

        rasporedBtn.addActionListener(e -> showScheduleAction.run());
        rezervacijaBtn.addActionListener(e -> openReservationDialogAction.run());
        izvjestajBtn.addActionListener(e -> openReportDialogAction.run());
        studentPanelBtn.addActionListener(e -> showStudentPanelAction.run());

        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonPanel.add(rasporedBtn, gbc);
        gbc.gridy = 1;
        buttonPanel.add(rezervacijaBtn, gbc);
        gbc.gridy = 2;
        buttonPanel.add(izvjestajBtn, gbc);
        gbc.gridy = 3;
        buttonPanel.add(studentPanelBtn, gbc);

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
    public void postaviBojeZaTemu(boolean isDark) {
        Color fg = isDark ? Color.WHITE : Color.BLACK;
        setForeground(fg);
        setBackground(isDark ? Color.decode("#2b2b2b") : Color.WHITE);

        for (Component c : getComponents()) {
            if (c instanceof JButton btn) {
                btn.setForeground(fg); // prisilno postavi tekst na bijelo/crno
            }
        }
        repaint();
        revalidate();
    }


    private void promijeniBojuDugmadi(Container container, Color textColor) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton btn) {
                btn.setForeground(textColor);
            } else if (c instanceof Container innerContainer) {
                promijeniBojuDugmadi(innerContainer, textColor);
            }
        }
    }




}
