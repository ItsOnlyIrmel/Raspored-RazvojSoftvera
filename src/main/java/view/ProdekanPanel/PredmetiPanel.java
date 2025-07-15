package view.ProdekanPanel;

import controller.PredmetController;
import dto.PredmetDTO;
import dto.UsmjerenjeDTO;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PredmetiPanel extends JPanel {

    private final DefaultListModel<PredmetDTO> predmetiModel = new DefaultListModel<>();
    private final JList<PredmetDTO> predmetiList = new JList<>(predmetiModel);

    private final DefaultListModel<UsmjerenjeDTO> usmjerenjaModel = new DefaultListModel<>();
    private final Map<Integer, JCheckBox> usmjerenjaCheckboxes = new HashMap<>();
    private final JPanel usmjerenjaCheckboxPanel = new JPanel();

    private final JTextField nazivField = new JTextField(20);
    private final JComboBox<Integer> semestarComboBox = new JComboBox<>();
    private final JComboBox<UsmjerenjeDTO> usmjerenjeComboBox = new JComboBox<>();

    private final PredmetController predmetController;

    public PredmetiPanel(PredmetController controller) {
        this.predmetController = controller;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel glavniPanel = new JPanel(new BorderLayout(10, 10));
        JPanel lijeviPanel = kreirajLijeviPanel();
        JPanel desniPanel = kreirajDesniPanel();

        glavniPanel.add(lijeviPanel, BorderLayout.CENTER);
        glavniPanel.add(desniPanel, BorderLayout.EAST);

        add(glavniPanel, BorderLayout.CENTER);

        ucitajSvePredmete();
        ucitajSvaUsmjerenja();
    }

    private JPanel kreirajLijeviPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        predmetiList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        predmetiList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PredmetDTO p) {
                    List<UsmjerenjeDTO> usmjerenja = predmetController.getUsmjerenjaZaPredmet(p.getId());
                    String usmjerenjaStr = usmjerenja.isEmpty() ? "" :
                            " -> " + usmjerenja.stream().map(UsmjerenjeDTO::getNaziv).sorted().collect(Collectors.joining(", "));
                    setText(p.getNaziv() + " (Semestar: " + p.getSemestar() + ")" + usmjerenjaStr);
                }
                return c;
            }
        });

        JScrollPane predmetiScrollPane = new JScrollPane(predmetiList);
        predmetiScrollPane.setPreferredSize(new Dimension(300, 200));

        JButton obrisiPredmetBtn = new JButton("\uD83D\uDDD1\uFE0F Obriši predmet");
        obrisiPredmetBtn.addActionListener(e -> {
            PredmetDTO selected = predmetiList.getSelectedValue();
            if (selected != null && potvrda("Da li želite obrisati predmet: " + selected.getNaziv() + "?")) {
                predmetController.izbrisiPredmet(selected.getNaziv(), selected.getSemestar());
                ucitajSvePredmete();
                clearCheckboxes();
            }
        });

        JButton izmijeniPredmetBtn = new JButton("\u270F\uFE0F Izmijeni predmet");
        izmijeniPredmetBtn.addActionListener(e -> {
            PredmetDTO selected = predmetiList.getSelectedValue();
            if (selected == null) {
                poruka("Odaberite predmet koji želite izmijeniti.");
                return;
            }

            JTextField nazivPolje = new JTextField(selected.getNaziv());
            JComboBox<Integer> semestarBox = new JComboBox<>();
            for (int i = 1; i <= 10; i++) semestarBox.addItem(i);
            semestarBox.setSelectedItem(selected.getSemestar());

            JPanel popup = new JPanel(new GridLayout(0, 1));
            popup.add(new JLabel("Novi naziv:"));
            popup.add(nazivPolje);
            popup.add(new JLabel("Novi semestar:"));
            popup.add(semestarBox);

            int opcija = JOptionPane.showConfirmDialog(this, popup, "Izmijeni predmet", JOptionPane.OK_CANCEL_OPTION);
            if (opcija == JOptionPane.OK_OPTION) {
                String noviNaziv = nazivPolje.getText().trim();
                Integer noviSemestar = (Integer) semestarBox.getSelectedItem();

                if (noviNaziv.isEmpty()) {
                    poruka("Naziv ne može biti prazan.");
                    return;
                }

                predmetController.izmijeniPredmet(selected.getNaziv(), selected.getSemestar(), noviNaziv, noviSemestar);
                ucitajSvePredmete();
            }
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(obrisiPredmetBtn);
        btnPanel.add(izmijeniPredmetBtn);

        panel.add(predmetiScrollPane, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        predmetiList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateCheckboxesZaPredmet();
            }
        });

        return panel;
    }

    private JPanel kreirajDesniPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel unosPredmetaPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        unosPredmetaPanel.setBorder(BorderFactory.createTitledBorder("\u2795 Novi predmet"));

        unosPredmetaPanel.add(new JLabel("Naziv predmeta:"));
        unosPredmetaPanel.add(nazivField);

        unosPredmetaPanel.add(new JLabel("Semestar:"));
        for (int i = 1; i <= 10; i++) semestarComboBox.addItem(i);
        unosPredmetaPanel.add(semestarComboBox);

        unosPredmetaPanel.add(new JLabel("Primarno usmjerenje:"));
        unosPredmetaPanel.add(usmjerenjeComboBox);

        JButton dodajBtn = new JButton("\u2705 Dodaj predmet");
        dodajBtn.addActionListener(e -> {
            String naziv = nazivField.getText().trim();
            Integer semestar = (Integer) semestarComboBox.getSelectedItem();
            UsmjerenjeDTO usmjerenje = (UsmjerenjeDTO) usmjerenjeComboBox.getSelectedItem();

            if (naziv.isEmpty() || semestar == null || usmjerenje == null) {
                poruka("Popunite sva polja za unos predmeta.");
                return;
            }
            if (predmetPostoji(naziv, semestar)) {
                poruka("Predmet već postoji u datom semestru.");
                return;
            }

            predmetController.dodajPredmet(naziv, semestar, usmjerenje.getNaziv());
            ucitajSvePredmete();
            nazivField.setText("");
        });

        unosPredmetaPanel.add(new JLabel());
        unosPredmetaPanel.add(dodajBtn);

        usmjerenjaCheckboxPanel.setLayout(new BoxLayout(usmjerenjaCheckboxPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(usmjerenjaCheckboxPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("\u2714\uFE0F Poveži usmjerenja s predmetom"));
        scrollPane.setPreferredSize(new Dimension(250, 150));

        panel.add(unosPredmetaPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(scrollPane);

        return panel;
    }

    private void ucitajSvePredmete() {
        predmetiModel.clear();
        predmetController.getAllPredmeti().forEach(predmetiModel::addElement);
    }

    private void ucitajSvaUsmjerenja() {
        usmjerenjaCheckboxes.clear();
        usmjerenjeComboBox.removeAllItems();
        usmjerenjaCheckboxPanel.removeAll();

        for (UsmjerenjeDTO u : predmetController.getAllUsmjerenja()) {
            JCheckBox cb = new JCheckBox(u.getNaziv());
            cb.setName(String.valueOf(u.getId()));
            usmjerenjaCheckboxes.put(u.getId(), cb);
            usmjerenjeComboBox.addItem(u);

            cb.addActionListener(e -> {
                PredmetDTO selected = predmetiList.getSelectedValue();
                if (selected == null) {
                    poruka("Prvo odaberite predmet.");
                    cb.setSelected(false);
                    return;
                }
                if (cb.isSelected()) {
                    predmetController.poveziPredmetIUsmjerenje(selected.getId(), u.getId());
                } else {
                    predmetController.ukloniPovezanostPredmetUsmjerenje(selected.getId(), u.getId());
                }
                predmetiList.repaint();
            });

            usmjerenjaCheckboxPanel.add(cb);
        }
        usmjerenjaCheckboxPanel.revalidate();
        usmjerenjaCheckboxPanel.repaint();
    }

    private void updateCheckboxesZaPredmet() {
        clearCheckboxes();
        PredmetDTO p = predmetiList.getSelectedValue();
        if (p == null) return;

        Set<Integer> ids = predmetController.getUsmjerenjaZaPredmet(p.getId()).stream()
                .map(UsmjerenjeDTO::getId)
                .collect(Collectors.toSet());
        usmjerenjaCheckboxes.forEach((id, cb) -> cb.setSelected(ids.contains(id)));
    }

    private void clearCheckboxes() {
        usmjerenjaCheckboxes.values().forEach(cb -> cb.setSelected(false));
    }

    private boolean predmetPostoji(String naziv, int semestar) {
        return predmetController.getAllPredmeti().stream()
                .anyMatch(p -> p.getNaziv().equalsIgnoreCase(naziv) && p.getSemestar() == semestar);
    }

    private void poruka(String s) {
        JOptionPane.showMessageDialog(this, s);
    }

    private boolean potvrda(String tekst) {
        return JOptionPane.showConfirmDialog(this, tekst, "Potvrda", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void refresh() {
        ucitajSvePredmete();
        ucitajSvaUsmjerenja();
        clearCheckboxes();
    }
}
