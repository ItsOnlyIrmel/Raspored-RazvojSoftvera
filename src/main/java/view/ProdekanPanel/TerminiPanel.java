package view.ProdekanPanel;

import model.*;
import service.ProdekanService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;

public class TerminiPanel extends JPanel {
    private final ProdekanService service;
    private final Runnable onTerminAdded;

    private JComboBox<Predmet> predmetBox;
    private JComboBox<Sala> salaBox;
    private JComboBox<Grupa> grupaBox;
    private JComboBox<Nastavnik> nastavnikBox;

    public TerminiPanel(ProdekanService service, Runnable onTerminAdded) {
        this.service = service;
        this.onTerminAdded = onTerminAdded;

        setLayout(new GridLayout(10, 2, 5, 5));

        // Inicijalizacija ComboBoxova
        predmetBox = new JComboBox<>();
        salaBox = new JComboBox<>();
        grupaBox = new JComboBox<>();
        nastavnikBox = new JComboBox<>();

        JComboBox<String> danBox = new JComboBox<>(new String[]{"PON", "UTO", "SRI", "CET", "PET", "SUB"});
        JTextField pocetakField = new JTextField("08:00");
        JTextField krajField = new JTextField("09:30");
        JComboBox<TipGrupe> tipBox = new JComboBox<>(TipGrupe.values());

        // UI elementi
        add(new JLabel("Predmet:"));
        add(predmetBox);
        add(new JLabel("Sala:"));
        add(salaBox);
        add(new JLabel("Grupa:"));
        add(grupaBox);
        add(new JLabel("Nastavnik:"));
        add(nastavnikBox);
        add(new JLabel("Dan:"));
        add(danBox);
        add(new JLabel("Vrijeme početka (hh:mm):"));
        add(pocetakField);
        add(new JLabel("Vrijeme kraja (hh:mm):"));
        add(krajField);
        add(new JLabel("Tip časa:"));
        add(tipBox);

        JButton dodajBtn = new JButton("➕ Dodaj termin");
        dodajBtn.addActionListener(e -> {
            try {
                Predmet predmet = (Predmet) predmetBox.getSelectedItem();
                Sala sala = (Sala) salaBox.getSelectedItem();
                Grupa grupa = (Grupa) grupaBox.getSelectedItem();
                Nastavnik nastavnik = (Nastavnik) nastavnikBox.getSelectedItem();
                String dan = (String) danBox.getSelectedItem();
                LocalTime pocetak = LocalTime.parse(pocetakField.getText());
                LocalTime kraj = LocalTime.parse(krajField.getText());
                TipGrupe tip = (TipGrupe) tipBox.getSelectedItem();

                if (predmet == null || sala == null || grupa == null || nastavnik == null || tip == null) {
                    JOptionPane.showMessageDialog(this, "⚠ Popunite sva polja.");
                    return;
                }

                // Poziv metode u servisu koja radi i provjeru konflikata i ubacivanje
                try {
                    service.dodajTerminURaspored(
                        predmet.getId(),
                        sala.getId(),
                        grupa.getId(),
                        nastavnik.getId(),
                        dan,
                        pocetak,
                        kraj,
                        tip
                    );
                    JOptionPane.showMessageDialog(this, "✔ Termin uspješno dodan.");
                    onTerminAdded.run(); // osvježi raspored
                } catch (RuntimeException konfliktEx) {
                    // Ovdje je uhvaćena greška konflikta iz servisa
                    JOptionPane.showMessageDialog(this,
                        "⚠ " + konfliktEx.getMessage(),
                        "Konflikt", JOptionPane.WARNING_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "⚠ Greška pri unosu termina: " + ex.getMessage());
            }
        });

        add(new JLabel());
        add(dodajBtn);

        refreshComboBoxes();
    }

    public void refreshComboBoxes() {
        predmetBox.removeAllItems();
        for (Predmet p : service.getAllPredmeti()) {
            predmetBox.addItem(p);
        }

        salaBox.removeAllItems();
        for (Sala s : service.getAllSale()) {
            salaBox.addItem(s);
        }

        grupaBox.removeAllItems();
        for (Grupa g : service.getAllGrupe()) {
            grupaBox.addItem(g);
        }

        nastavnikBox.removeAllItems();
        for (Nastavnik n : service.getAllNastavnici()) {
            nastavnikBox.addItem(n);
        }
    }
}




