package view.ProdekanPanel;

import model.Predmet;
import model.Usmjerenje;
import service.ProdekanService;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PredmetiPanel extends JPanel {

    private final DefaultListModel<Predmet> predmetiModel = new DefaultListModel<>();
    private final JList<Predmet> predmetiList = new JList<>(predmetiModel);

    private final DefaultListModel<Usmjerenje> usmjerenjaModel = new DefaultListModel<>();
    private final Map<Integer, JCheckBox> usmjerenjaCheckboxes = new HashMap<>();
    private final JPanel usmjerenjaCheckboxPanel = new JPanel();

    private final JTextField nazivField = new JTextField(20);
    private final JComboBox<Integer> semestarComboBox = new JComboBox<>();
    private final JComboBox<Usmjerenje> usmjerenjeComboBox = new JComboBox<>();

    private final ProdekanService service;

    public PredmetiPanel(ProdekanService service) {
        this.service = service;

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
                if (value instanceof Predmet p) {
                    List<Usmjerenje> usmjerenja = service.getUsmjerenjaZaPredmet(p.getId());
                    String usmjerenjaStr = "";
                    if (!usmjerenja.isEmpty()) {
                        usmjerenjaStr = " -> " + usmjerenja.stream()
                                .map(Usmjerenje::getNaziv)
                                .sorted()
                                .collect(Collectors.joining(", "));
                    }
                    setText(p.getNaziv() + " (Semestar: " + p.getSemestar() + ")" + usmjerenjaStr);
                }
                return c;
            }
        });

        JScrollPane predmetiScrollPane = new JScrollPane(predmetiList);
        predmetiScrollPane.setPreferredSize(new Dimension(300, 200));

        JButton obrisiPredmetBtn = new JButton("🗑️ Obriši predmet");
        obrisiPredmetBtn.addActionListener(e -> {
            Predmet selected = predmetiList.getSelectedValue();
            if (selected != null && potvrda("Da li želite obrisati predmet: " + selected.getNaziv() + "?")) {
                service.izbrisiPredmet(selected.getNaziv(), selected.getSemestar());
                ucitajSvePredmete();
                clearCheckboxes();
            }
        });

        JButton izmijeniPredmetBtn = new JButton("✏️ Izmijeni predmet");
        izmijeniPredmetBtn.addActionListener(e -> {
            Predmet selected = predmetiList.getSelectedValue();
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

                service.izmijeniPredmet(selected.getNaziv(), selected.getSemestar(), noviNaziv, noviSemestar);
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
        unosPredmetaPanel.setBorder(BorderFactory.createTitledBorder("➕ Novi predmet"));

        unosPredmetaPanel.add(new JLabel("Naziv predmeta:"));
        unosPredmetaPanel.add(nazivField);

        unosPredmetaPanel.add(new JLabel("Semestar:"));
        for (int i = 1; i <= 10; i++) semestarComboBox.addItem(i);
        unosPredmetaPanel.add(semestarComboBox);

        unosPredmetaPanel.add(new JLabel("Primarno usmjerenje:"));
        unosPredmetaPanel.add(usmjerenjeComboBox);

        JButton dodajBtn = new JButton("✅ Dodaj predmet");
        dodajBtn.addActionListener(e -> {
            String naziv = nazivField.getText().trim();
            Integer semestar = (Integer) semestarComboBox.getSelectedItem();
            Usmjerenje usmjerenje = (Usmjerenje) usmjerenjeComboBox.getSelectedItem();

            if (naziv.isEmpty() || semestar == null || usmjerenje == null) {
                poruka("Popunite sva polja za unos predmeta.");
                return;
            }
            if (predmetPostoji(naziv, semestar)) {
                poruka("Predmet već postoji u datom semestru.");
                return;
            }

            service.dodajPredmet(naziv, semestar, usmjerenje.getNaziv());
            ucitajSvePredmete();
            nazivField.setText("");
        });

        unosPredmetaPanel.add(new JLabel());
        unosPredmetaPanel.add(dodajBtn);

        usmjerenjaCheckboxPanel.setLayout(new BoxLayout(usmjerenjaCheckboxPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(usmjerenjaCheckboxPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("✔️ Poveži usmjerenja s predmetom"));
        scrollPane.setPreferredSize(new Dimension(250, 150));

        JButton dodajUsmjerenjeBtn = new JButton("➕ Dodaj usmjerenje");
        dodajUsmjerenjeBtn.addActionListener(e -> {
            String naziv = JOptionPane.showInputDialog(this, "Unesite naziv usmjerenja:");
            if (naziv != null && !naziv.trim().isEmpty() && !usmjerenjePostoji(naziv)) {
                service.dodajUsmjerenje(naziv.trim());
                ucitajSvaUsmjerenja();
            } else {
                poruka("Usmjerenje već postoji ili nije validno.");
            }
        });

        JButton obrisiUsmjerenjeBtn = new JButton("🗑️ Obriši označeno usmjerenje");
        obrisiUsmjerenjeBtn.addActionListener(e -> {
            usmjerenjaCheckboxes.forEach((id, cb) -> {
                if (cb.isSelected()) {
                    Usmjerenje u = service.getAllUsmjerenja().stream().filter(x -> x.getId() == id).findFirst().orElse(null);
                    if (u != null && potvrda("Obrisati usmjerenje: " + u.getNaziv() + "?")) {
                        service.izbrisiUsmjerenje(u.getNaziv());
                        ucitajSvaUsmjerenja();
                        clearCheckboxes();
                    }
                }
            });
        });

        panel.add(unosPredmetaPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(10));
        panel.add(dodajUsmjerenjeBtn);
        panel.add(obrisiUsmjerenjeBtn);

        JButton izmijeniUsmjerenjeBtn = new JButton("✏️ Izmijeni usmjerenje");
        izmijeniUsmjerenjeBtn.addActionListener(e -> {
            List<Usmjerenje> selektovana = service.getAllUsmjerenja().stream()
                    .filter(u -> {
                        JCheckBox cb = usmjerenjaCheckboxes.get(u.getId());
                        return cb != null && cb.isSelected();
                    })
                    .toList();

            if (selektovana.size() != 1) {
                poruka("Odaberite tačno jedno usmjerenje za izmjenu.");
                return;
            }

            Usmjerenje odabrano = selektovana.get(0);
            String noviNaziv = JOptionPane.showInputDialog(this, "Unesite novi naziv za usmjerenje:", odabrano.getNaziv());
            if (noviNaziv != null && !noviNaziv.trim().isEmpty()) {
                service.izmijeniUsmjerenje(odabrano.getNaziv(), noviNaziv.trim());
                ucitajSvaUsmjerenja();
                clearCheckboxes();
            }
        });
        panel.add(izmijeniUsmjerenjeBtn);

        return panel;
    }

    private void ucitajSvePredmete() {
        predmetiModel.clear();
        service.getAllPredmeti().forEach(predmetiModel::addElement);
    }

    private void ucitajSvaUsmjerenja() {
        usmjerenjaCheckboxes.clear();
        usmjerenjeComboBox.removeAllItems();
        usmjerenjaCheckboxPanel.removeAll();

        for (Usmjerenje u : service.getAllUsmjerenja()) {
            JCheckBox cb = new JCheckBox(u.getNaziv());
            cb.setName(String.valueOf(u.getId()));
            usmjerenjaCheckboxes.put(u.getId(), cb);
            usmjerenjeComboBox.addItem(u);

            cb.addActionListener(e -> {
                Predmet selected = predmetiList.getSelectedValue();
                if (selected == null) {
                    poruka("Prvo odaberite predmet.");
                    cb.setSelected(false);
                    return;
                }
                if (cb.isSelected()) {
                    service.poveziPredmetIUsmjerenje(selected.getId(), u.getId());
                } else {
                    service.ukloniPovezanostPredmetUsmjerenje(selected.getId(), u.getId());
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
        Predmet p = predmetiList.getSelectedValue();
        if (p == null) return;

        Set<Integer> ids = new HashSet<>();
        for (Usmjerenje u : service.getUsmjerenjaZaPredmet(p.getId())) {
            ids.add(u.getId());
        }
        usmjerenjaCheckboxes.forEach((id, cb) -> cb.setSelected(ids.contains(id)));
    }

    private void clearCheckboxes() {
        usmjerenjaCheckboxes.values().forEach(cb -> cb.setSelected(false));
    }

    private boolean predmetPostoji(String naziv, int semestar) {
        return service.getAllPredmeti().stream()
                .anyMatch(p -> p.getNaziv().equalsIgnoreCase(naziv) && p.getSemestar() == semestar);
    }

    private boolean usmjerenjePostoji(String naziv) {
        return service.getAllUsmjerenja().stream()
                .anyMatch(u -> u.getNaziv().equalsIgnoreCase(naziv));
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

