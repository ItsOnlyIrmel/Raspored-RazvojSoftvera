package view.ProdekanPanel;

import controller.GrupaController;
import dto.GrupaDTO;
import model.*;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class TerminiIGrupePanel extends JPanel {
    private final ProdekanService service;
    private final GrupaController grupaController;

    private final JComboBox<Predmet> predmetComboBox = new JComboBox<>();
    private final JComboBox<Nastavnik> nastavnikComboBox = new JComboBox<>();
    private final JTextField semestarField = new JTextField(10); // Polje za prikaz semestra
    private final JComboBox<TipGrupe> tipGrupeComboBox = new JComboBox<>(TipGrupe.values());
    private final JTextField oznakaGrupeField = new JTextField(10);
    private final JButton dodajGrupuBtn = new JButton("✅ Dodaj grupu");
    private final JButton obrisiGrupuBtn = new JButton("🗑 Obriši selektovanu grupu");

    private final DefaultListModel<Grupa> grupeModel = new DefaultListModel<>();
    private final JList<Grupa> grupeList = new JList<>(grupeModel);

    public TerminiIGrupePanel(GrupaController grupaController) {

        this.grupaController = grupaController;
        this.service = new ProdekanService();
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "📚 Kreiranje grupa za predmete", TitledBorder.LEFT, TitledBorder.TOP));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Predmet
        gbc.gridx = 0; gbc.gridy = 0; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Predmet:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(predmetComboBox, gbc);

        //Semestar
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Semestar:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        semestarField.setEditable(false); // Korisnik ne može mijenjati ovo polje
        semestarField.setFont(getFont().deriveFont(Font.ITALIC));
        formPanel.add(semestarField, gbc);

        //Nastavnik
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Nastavnik/Saradnik:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(nastavnikComboBox, gbc);

        //Tip Grupe
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Tip Grupe:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(tipGrupeComboBox, gbc);

        //Oznaka grupe
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Oznaka grupe (npr. P1, V1):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(oznakaGrupeField, gbc);

        //Dugmad
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.CENTER; gbc.weightx = 0;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.add(dodajGrupuBtn);
        btnPanel.add(obrisiGrupuBtn);
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        JPanel grupePanel = new JPanel(new BorderLayout());
        grupePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "📋 Postojeće grupe za izabrani predmet"));
        grupeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(grupeList);
        grupePanel.add(scrollPane, BorderLayout.CENTER);

        add(grupePanel, BorderLayout.CENTER);

        ucitajInicijalnePodatke();

        predmetComboBox.addActionListener(e -> {
            azurirajPrikazSemestra();
            ucitajGrupeZaPredmet();
        });

        ucitajGrupe();
        dodajGrupuBtn.addActionListener(e -> dodajGrupu());
        obrisiGrupuBtn.addActionListener(e -> obrisiGrupu());
    }

    private void ucitajInicijalnePodatke() {
        predmetComboBox.removeAllItems();
        List<Predmet> predmeti = service.getAllPredmeti();
        for (Predmet p : predmeti) {
            predmetComboBox.addItem(p);
        }

        nastavnikComboBox.removeAllItems();
        List<Nastavnik> nastavnici = service.getSviNastavnici();
        for (Nastavnik n : nastavnici) {
            nastavnikComboBox.addItem(n);
        }

        azurirajPrikazSemestra();
        ucitajGrupeZaPredmet();
        ucitajGrupe();
    }

    private void azurirajPrikazSemestra() {
        Predmet odabraniPredmet = (Predmet) predmetComboBox.getSelectedItem();
        if (odabraniPredmet != null && odabraniPredmet.getSemestar() != null) {
            semestarField.setText(odabraniPredmet.getSemestar().toString());
        } else {
            semestarField.setText("Nije odabran predmet");
        }
    }

    private void ucitajGrupeZaPredmet() {
        grupeModel.clear();
        Predmet odabraniPredmet = (Predmet) predmetComboBox.getSelectedItem();

        if (odabraniPredmet == null) {
            return;
        }

        List<Grupa> sveGrupe = grupaController.getSveGrupe();
        List<Grupa> filtriraneGrupe = sveGrupe.stream()
                .filter(grupa -> odabraniPredmet.equals(grupa.getPredmet()))
                .collect(Collectors.toList());

        for (Grupa g : filtriraneGrupe) {
            grupeModel.addElement(g);
        }
    }

    private void ucitajGrupe() {
        grupeModel.clear();

        List<Grupa> grupe = grupaController.getSveGrupe();

        for (Grupa g : grupe) {
            grupeModel.addElement(g);
        }
    }

    private void dodajGrupu() {
        Predmet predmet = (Predmet) predmetComboBox.getSelectedItem();
        Nastavnik nastavnik = (Nastavnik) nastavnikComboBox.getSelectedItem();
        TipGrupe tip = (TipGrupe) tipGrupeComboBox.getSelectedItem();
        String oznaka = oznakaGrupeField.getText().trim();

        if (predmet == null || nastavnik == null || tip == null || oznaka.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sva polja su obavezna.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Grupa> postojeceGrupe = service.getSveGrupe().stream()
                .filter(g -> g.getPredmet().equals(predmet) && g.getOznaka().equalsIgnoreCase(oznaka) && g.getTip().equals(tip))
                .collect(Collectors.toList());

        if (!postojeceGrupe.isEmpty()){
            JOptionPane.showMessageDialog(this, "Grupa sa oznakom '" + oznaka + "' već postoji za ovaj predmet.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        GrupaDTO dto = new GrupaDTO();
        dto.setPredmet(predmet);
        dto.setNastavnik(nastavnik);
        dto.setSemestar(predmet.getSemestar());
        dto.setTip(tip);
        dto.setOznaka(oznaka);

        try {
            grupaController.dodajGrupu(dto);
            JOptionPane.showMessageDialog(this, "Grupa uspješno dodana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            oznakaGrupeField.setText("");
            ucitajGrupeZaPredmet();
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
                "Da li ste sigurni da želite obrisati grupu?",
                "Potvrda brisanja",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                grupaController.obrisiGrupu(selektovana.getId());
                ucitajGrupeZaPredmet();
                ucitajGrupe();
                JOptionPane.showMessageDialog(this, "Grupa obrisana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Brisanje nije moguće: " + ex.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        ucitajInicijalnePodatke();
    }

}