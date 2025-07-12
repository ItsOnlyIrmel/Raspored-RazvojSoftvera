package view.ProdekanPanel;

import model.*;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class TerminiIGrupePanel extends JPanel {
    private final ProdekanService service;

    private final JComboBox<Predmet> predmetComboBox = new JComboBox<>();
    private final JComboBox<Semestar> semestarComboBox = new JComboBox<>();
    private final JComboBox<TipGrupe> tipGrupeComboBox = new JComboBox<>(TipGrupe.values());
    private final JTextField oznakaGrupeField = new JTextField(10);
    private final JComboBox<Nastavnik> nastavnikComboBox = new JComboBox<>();
    private final JButton dodajGrupuBtn = new JButton("✅ Dodaj grupu");
    private final JButton obrisiGrupuBtn = new JButton("🗑 Obriši selektovanu grupu");

    private final DefaultListModel<Grupa> grupeModel = new DefaultListModel<>();
    private final JList<Grupa> grupeList = new JList<>(grupeModel);

    public TerminiIGrupePanel(ProdekanService service) {
        this.service = service;
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- Gornji panel za unos ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "📚 Kreiranje grupa za predmete", TitledBorder.LEFT, TitledBorder.TOP));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Predmet
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Predmet:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(predmetComboBox, gbc);

        // Semestar
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Semestar:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(semestarComboBox, gbc);

        // Tip grupe
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Tip grupe:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(tipGrupeComboBox, gbc);

        // Oznaka grupe
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Oznaka grupe:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(oznakaGrupeField, gbc);

        // Nastavnik
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Nastavnik za grupu:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(nastavnikComboBox, gbc);

        // Dugmad
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        dodajGrupuBtn.setPreferredSize(new Dimension(150, 30));
        obrisiGrupuBtn.setPreferredSize(new Dimension(180, 30));
        btnPanel.add(dodajGrupuBtn);
        btnPanel.add(obrisiGrupuBtn);
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // --- Donji panel za prikaz grupa ---
        JPanel grupePanel = new JPanel(new BorderLayout());
        grupePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "📋 Postojeće grupe za izabrani predmet i semestar"));

        grupeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(grupeList);
        scrollPane.setPreferredSize(new Dimension(400, 180));
        grupePanel.add(scrollPane, BorderLayout.CENTER);

        add(grupePanel, BorderLayout.CENTER);

        // --- Učitavanja podataka ---
        ucitajPredmete();
        ucitajSemestre();
        ucitajNastavnike();

        // Osvježavanje grupa kada se promijeni predmet ili semestar
        predmetComboBox.addActionListener(e -> ucitajGrupe());
        semestarComboBox.addActionListener(e -> ucitajGrupe());

        // Dodaj grupu
        dodajGrupuBtn.addActionListener(e -> dodajGrupu());

        // Obriši grupu
        obrisiGrupuBtn.addActionListener(e -> obrisiGrupu());
    }

    private void ucitajPredmete() {
        predmetComboBox.removeAllItems();
        List<Predmet> predmeti = service.getAllPredmeti();
        for (Predmet p : predmeti) {
            predmetComboBox.addItem(p);
        }
    }

    private void ucitajSemestre() {
        semestarComboBox.removeAllItems();
        List<Semestar> semestri = service.getAllSemestri();
        for (Semestar s : semestri) {
            semestarComboBox.addItem(s);
        }
    }

    private void ucitajNastavnike() {
        nastavnikComboBox.removeAllItems();
        List<Nastavnik> nastavnici = service.getAllNastavnici();
        for (Nastavnik n : nastavnici) {
            nastavnikComboBox.addItem(n);
        }
    }

    private void ucitajGrupe() {
        grupeModel.clear();
        Predmet predmet = (Predmet) predmetComboBox.getSelectedItem();
        Semestar semestar = (Semestar) semestarComboBox.getSelectedItem();
        if (predmet == null || semestar == null) return;

        List<Grupa> grupeZaPredmetISemestar = service.getGrupeZaPredmetISemestar(predmet.getId(), semestar.getId());

        for (Grupa g : grupeZaPredmetISemestar) {
            grupeModel.addElement(g);
        }
    }

    private void dodajGrupu() {
        Predmet predmet = (Predmet) predmetComboBox.getSelectedItem();
        Semestar semestar = (Semestar) semestarComboBox.getSelectedItem();
        TipGrupe tip = (TipGrupe) tipGrupeComboBox.getSelectedItem();
        String oznaka = oznakaGrupeField.getText().trim();
        Nastavnik nastavnik = (Nastavnik) nastavnikComboBox.getSelectedItem();

        if (predmet == null || semestar == null || tip == null || oznaka.isEmpty() || nastavnik == null) {
            JOptionPane.showMessageDialog(this, "Popunite sva polja.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            service.kreirajGrupu(oznaka, tip, predmet.getId(), semestar.getId(), nastavnik.getId());
            JOptionPane.showMessageDialog(this, "Grupa uspješno dodana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            oznakaGrupeField.setText("");
            ucitajGrupe();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Greška prilikom dodavanja grupe: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void obrisiGrupu() {
        Grupa selektovana = grupeList.getSelectedValue();
        if (selektovana == null) {
            JOptionPane.showMessageDialog(this, "Odaberite grupu za brisanje.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int potvrda = JOptionPane.showConfirmDialog(this,
                "Da li ste sigurni da želite obrisati grupu: " + selektovana + "?",
                "Potvrda brisanja",
                JOptionPane.YES_NO_OPTION);

        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                service.obrisiGrupu(selektovana.getId());
                JOptionPane.showMessageDialog(this, "Grupa obrisana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
                ucitajGrupe();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška prilikom brisanja grupe: " + ex.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        ucitajPredmete();
        ucitajSemestre();
        ucitajNastavnike();
        ucitajGrupe(); // osvježi grupe za trenutno selektovane predmet i semestar
    }
    
}
