package view.ProdekanPanel;

import controller.PredmetController;
import controller.SemestarController;
import controller.UsmjerenjeController;
import dto.PredmetDTO;
import dto.UsmjerenjeDTO;
import model.Semestar;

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
    private final JComboBox<Semestar> semestarComboBox = new JComboBox<>();
    private final JComboBox<UsmjerenjeDTO> usmjerenjeComboBox = new JComboBox<>();


    private JTextField nazivUsmjerenjaField;
    private JButton dodajUsmjerenjeBtn, urediUsmjerenjeBtn, obrisiUsmjerenjeBtn;
    private UsmjerenjeController usmjerenjeController = new UsmjerenjeController();
    private final PredmetController predmetController;
    private SemestarController semestarController = new SemestarController();
    private Runnable onUpdateSchedule;

    private Integer primarnoUsmjerenjeId = null;
    private final Map<Integer, Integer> predmetPrimarnoUsmjerenjeMap = new HashMap<>();
    public PredmetiPanel(PredmetController controller, Runnable onUpdateSchedule) {
        this.predmetController = controller;
        this.onUpdateSchedule = onUpdateSchedule;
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
        ucitajSveSemestre();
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
                            " -> " + usmjerenja.stream().map(UsmjerenjeDTO::getNaziv).collect(Collectors.joining(", "));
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
                try {
                    predmetController.izbrisiPredmet(selected.getNaziv(), selected.getSemestar());
                    ucitajSvePredmete();
                    clearCheckboxes();
                    JOptionPane.showMessageDialog(this, "Predmet uspješno obrisan.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Brisanje nije moguće", JOptionPane.ERROR_MESSAGE);
                }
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
            JComboBox<Semestar> semestarBox = new JComboBox<>();
            List<Semestar> sviSemestri = semestarController.getSviSemestri();
            for (Semestar s : sviSemestri) {
                semestarBox.addItem(s);
            }

            JPanel popup = new JPanel(new GridLayout(0, 1));
            popup.add(new JLabel("Novi naziv:"));
            popup.add(nazivPolje);
            popup.add(new JLabel("Novi semestar:"));
            popup.add(semestarBox);

            int opcija = JOptionPane.showConfirmDialog(this, popup, "Izmijeni predmet", JOptionPane.OK_CANCEL_OPTION);
            if (opcija == JOptionPane.OK_OPTION) {
                String noviNaziv = nazivPolje.getText().trim();
                Semestar noviSemestar = (Semestar) semestarBox.getSelectedItem();

                if (noviNaziv.isEmpty()) {
                    poruka("Naziv ne može biti prazan.");
                    return;
                }

                if (!noviNaziv.equalsIgnoreCase(selected.getNaziv())) {
                    if (predmetPostoji(noviNaziv)) {
                        poruka("Predmet s nazivom '" + noviNaziv + "' već postoji.");
                        return;
                    }
                }

                try {
                    predmetController.izmijeniPredmet(selected.getNaziv(), selected.getSemestar(), noviNaziv, noviSemestar);
                    ucitajSvePredmete();
                    if (onUpdateSchedule != null) {
                        onUpdateSchedule.run();
                    }
                } catch (Exception ex) {
                    poruka("Greška: " + ex.getMessage());
                }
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
        unosPredmetaPanel.add(semestarComboBox);

        unosPredmetaPanel.add(new JLabel("Primarno usmjerenje:"));
        unosPredmetaPanel.add(usmjerenjeComboBox);

        JButton dodajBtn = new JButton("\u2705 Dodaj predmet");
        dodajBtn.addActionListener(e -> {
            String naziv = nazivField.getText().trim();
            Semestar semestar = (Semestar)semestarComboBox.getSelectedItem();
            UsmjerenjeDTO usmjerenje = (UsmjerenjeDTO) usmjerenjeComboBox.getSelectedItem();

            if (naziv.isEmpty() || semestar == null || usmjerenje == null) {
                poruka("Popunite sva polja za unos predmeta.");
                return;
            }
            if (predmetPostoji(naziv)) {
                poruka("Predmet s tim nazivom već postoji.");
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


        JPanel upravljanjeUsmjerenjimaPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        upravljanjeUsmjerenjimaPanel.setBorder(BorderFactory.createTitledBorder("🎯 Upravljanje usmjerenjima"));

        nazivUsmjerenjaField = new JTextField();
        upravljanjeUsmjerenjimaPanel.add(new JLabel("Naziv usmjerenja:"));
        upravljanjeUsmjerenjimaPanel.add(nazivUsmjerenjaField);

        dodajUsmjerenjeBtn = new JButton("➕ Dodaj");
        urediUsmjerenjeBtn = new JButton("✏️ Izmijeni");
        obrisiUsmjerenjeBtn = new JButton("🗑️ Obriši");

        dodajUsmjerenjeBtn.addActionListener(e -> {
            String naziv = nazivUsmjerenjaField.getText().trim();
            if (naziv.isEmpty()) {
                poruka("Unesite naziv usmjerenja.");
                return;
            }

            if (postojiUsmjerenjeSaImenom(naziv)) {
                poruka("Usmjerenje sa tim nazivom već postoji.");
                return;
            }
            UsmjerenjeDTO dto = new UsmjerenjeDTO();
            dto.setNaziv(naziv);
            usmjerenjeController.dodaj(dto);
            nazivUsmjerenjaField.setText("");
            refresh();
        });

        urediUsmjerenjeBtn.addActionListener(e -> {
            String staroIme = nazivUsmjerenjaField.getText().trim();
            if (staroIme.isEmpty()) {
                poruka("Unesite naziv postojećeg usmjerenja koje želite izmijeniti.");
                return;
            }

            if (!postojiUsmjerenjeSaImenom(staroIme)) {
                poruka("Usmjerenje sa tim nazivom ne postoji.");
                return;
            }

            String novoIme = JOptionPane.showInputDialog(this, "Unesite novi naziv za usmjerenje:", staroIme);
            if (novoIme == null || novoIme.trim().isEmpty()) return;

            if (postojiUsmjerenjeSaImenom(novoIme.trim())) {
                poruka("Već postoji usmjerenje sa tim imenom.");
                return;
            }

            usmjerenjeController.izmijeni(staroIme, novoIme.trim());
            nazivUsmjerenjaField.setText("");
            refresh();
        });

        obrisiUsmjerenjeBtn.addActionListener(e -> {
            String naziv = nazivUsmjerenjaField.getText().trim();
            if (naziv.isEmpty()) {
                poruka("Unesite naziv usmjerenja koje želite obrisati.");
                return;
            }

            if (!postojiUsmjerenjeSaImenom(naziv)) {
                poruka("Usmjerenje sa tim nazivom ne postoji.");
                return;
            }

            if (!potvrda("Da li ste sigurni da želite obrisati usmjerenje '" + naziv + "'?")) return;
            try {
                 usmjerenjeController.obrisi(naziv);
                    nazivUsmjerenjaField.setText("");
                    refresh();
                    JOptionPane.showMessageDialog(this, "Usmjerenje uspješno obrisano.");
            }  catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Brisanje nije moguće", JOptionPane.ERROR_MESSAGE);
            }
        });

        upravljanjeUsmjerenjimaPanel.add(dodajUsmjerenjeBtn);
        upravljanjeUsmjerenjimaPanel.add(urediUsmjerenjeBtn);
        upravljanjeUsmjerenjimaPanel.add(obrisiUsmjerenjeBtn);


        panel.add(unosPredmetaPanel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(scrollPane);
        panel.add(Box.createVerticalStrut(10));
        panel.add(upravljanjeUsmjerenjimaPanel);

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

                Integer primarnoId = predmetPrimarnoUsmjerenjeMap.get(selected.getId());

                if (cb.isSelected()) {
                    predmetController.poveziPredmetIUsmjerenje(selected.getId(), u.getId());
                    if (primarnoId == null) {
                        predmetPrimarnoUsmjerenjeMap.put(selected.getId(), u.getId());
                    }
                } else {
                    if (primarnoId != null && primarnoId.equals(u.getId())) {
                        poruka("Ovo usmjerenje je primarno i ne može se ukloniti.");
                        cb.setSelected(true);
                        return;
                    }

                    predmetController.ukloniPovezanostPredmetUsmjerenje(selected.getId(), u.getId());
                }

                predmetiList.repaint();
            });
            usmjerenjaCheckboxPanel.add(cb);
        }
        usmjerenjaCheckboxPanel.revalidate();
        usmjerenjaCheckboxPanel.repaint();
    }

    private void ucitajSveSemestre() {
        semestarComboBox.removeAllItems();

        List<Semestar> sviSemestri = semestarController.getSviSemestri();

        sviSemestri.sort(Comparator.comparing(Semestar::getBroj));

        for (Semestar semestar : sviSemestri) {
            semestarComboBox.addItem(semestar);
        }
        semestarComboBox.revalidate();
        semestarComboBox.repaint();
    }

    private void updateCheckboxesZaPredmet() {
        clearCheckboxes();
        PredmetDTO p = predmetiList.getSelectedValue();
        if (p == null) return;

        List<UsmjerenjeDTO> usmjerenja = predmetController.getUsmjerenjaZaPredmet(p.getId());
        if (!usmjerenja.isEmpty()) {
            predmetPrimarnoUsmjerenjeMap.put(p.getId(), usmjerenja.get(0).getId());
        }

        Set<Integer> ids = usmjerenja.stream()
                .map(UsmjerenjeDTO::getId)
                .collect(Collectors.toSet());
        usmjerenjaCheckboxes.forEach((id, cb) -> cb.setSelected(ids.contains(id)));
    }



    private void clearCheckboxes() {
        usmjerenjaCheckboxes.values().forEach(cb -> cb.setSelected(false));
    }

    private boolean predmetPostoji(String naziv) {
        return predmetController.getAllPredmeti().stream()
                .anyMatch(p -> p.getNaziv().equalsIgnoreCase(naziv));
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
        ucitajSveSemestre();
        clearCheckboxes();
    }
    private boolean postojiUsmjerenjeSaImenom(String naziv) {
        return predmetController.getAllUsmjerenja()
                .stream()
                .anyMatch(u -> u.getNaziv().equalsIgnoreCase(naziv));
    }
}
