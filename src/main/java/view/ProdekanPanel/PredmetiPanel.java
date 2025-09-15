package view.ProdekanPanel;

import controller.PredmetController;
import controller.SemestarController;
import controller.UsmjerenjeController;
import dto.PredmetDTO;
import dto.UsmjerenjeDTO;
import model.Nastavnik;
import model.Predmet;
import model.Semestar;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PredmetiPanel extends JPanel {

    private final ProdekanPanel parentPanel;
    private final PredmetController predmetController;
    private final UsmjerenjeController usmjerenjeController;
    private final SemestarController semestarController;
    private final Runnable onUpdateSchedule;

    private JTable usmjerenjaTable;
    private DefaultTableModel usmjerenjaTableModel;
    private JTable predmetiTable;
    private DefaultTableModel predmetiTableModel;

    private JComboBox<UsmjerenjeDTO> filterUsmjerenjeBox;
    private JComboBox<Semestar> filterSemestarBox;

    private final Map<Integer, JCheckBox> usmjerenjaCheckboxes = new HashMap<>();
    private final JPanel usmjerenjaCheckboxPanel = new JPanel();

    private JTabbedPane desniTabbedPane;
    private DefaultListModel<Nastavnik> dostupniNastavniciModel;
    private JList<Nastavnik> dostupniNastavniciList;
    private DefaultListModel<Nastavnik> timPredmetaModel;
    private JList<Nastavnik> timPredmetaList;
    private JTextField nastavnikSearchField;

    private Integer primarnoUsmjerenjeId = null;
    private final Map<Integer, Integer> predmetPrimarnoUsmjerenjeMap = new HashMap<>();

    public PredmetiPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.predmetController = parentPanel.getPredmetController();
        this.usmjerenjeController = parentPanel.getUsmjerenjeController();
        this.semestarController = parentPanel.getSemestarController();
        this.onUpdateSchedule = parentPanel::osvjeziPrikazRasporeda;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new HeaderPanel(parentPanel), BorderLayout.NORTH);

        JPanel mainContentPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        mainContentPanel.add(createUsmjerenjaPanel());
        mainContentPanel.add(createPredmetiPanel());
        mainContentPanel.add(createDesniPanelSaTabovima());

        add(mainContentPanel, BorderLayout.CENTER);

        refreshSve();
        desniTabbedPane.setEnabledAt(0, false);
        desniTabbedPane.setEnabledAt(1, false);
    }

    public void refreshSve() {
        refreshUsmjerenja();
        refreshSemestriFilter();
        refreshPredmeti();
        refreshUsmjerenjaCheckboxList();
    }

    private JPanel createUsmjerenjaPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Usmjerenja"));

        usmjerenjaTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv usmjerenja"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        usmjerenjaTable = new JTable(usmjerenjaTableModel);
        hideIdColumn(usmjerenjaTable);

        JButton dodajBtn = new JButton("Dodaj");
        dodajBtn.addActionListener(e -> dodajUsmjerenje());
        JButton izmijeniBtn = new JButton("Izmijeni");
        izmijeniBtn.addActionListener(e -> izmijeniUsmjerenje());
        JButton obrisiBtn = new JButton("Obriši");
        obrisiBtn.addActionListener(e -> obrisiUsmjerenje());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(dodajBtn);
        btnPanel.add(izmijeniBtn);
        btnPanel.add(obrisiBtn);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.add(new JScrollPane(usmjerenjaTable), BorderLayout.CENTER);
        contentPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPredmetiPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new TitledBorder("Predmeti"));

        filterUsmjerenjeBox = new JComboBox<>();
        filterSemestarBox = new JComboBox<>();
        filterUsmjerenjeBox.addActionListener(e -> refreshPredmeti());
        filterSemestarBox.addActionListener(e -> refreshPredmeti());

        JPanel filterPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        filterPanel.add(new JLabel("Filtriraj po usmjerenju:"));
        filterPanel.add(filterUsmjerenjeBox);
        filterPanel.add(new JLabel("Filtriraj po semestru:"));
        filterPanel.add(filterSemestarBox);

        predmetiTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv predmeta", "Semestar"}, 0){
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        predmetiTable = new JTable(predmetiTableModel);
        hideIdColumn(predmetiTable);
        predmetiTable.getSelectionModel().addListSelectionListener(e -> {
            boolean isSelected = predmetiTable.getSelectedRow() != -1;
            if (!e.getValueIsAdjusting() && isSelected) {
                updateDesniPanel();
            }
            desniTabbedPane.setEnabledAt(0, isSelected);
            desniTabbedPane.setEnabledAt(1, isSelected);
        });


        JButton dodajBtn = new JButton("Dodaj");
        dodajBtn.addActionListener(e -> dodajPredmet());
        JButton izmijeniBtn = new JButton("Izmijeni");
        izmijeniBtn.addActionListener(e -> izmijeniPredmet());
        JButton obrisiBtn = new JButton("Obriši");
        obrisiBtn.addActionListener(e -> obrisiPredmet());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(dodajBtn);
        btnPanel.add(izmijeniBtn);
        btnPanel.add(obrisiBtn);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(predmetiTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JTabbedPane createDesniPanelSaTabovima() {
        desniTabbedPane = new JTabbedPane();
        desniTabbedPane.addTab("Povezana Usmjerenja", createPovezivanjeUsmjerenjaPanel());
        desniTabbedPane.addTab("Tim Nastavnika", createTimNastavnikaPanel());
        return desniTabbedPane;
    }

    private JPanel createPovezivanjeUsmjerenjaPanel() {
        usmjerenjaCheckboxPanel.setLayout(new BoxLayout(usmjerenjaCheckboxPanel, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(usmjerenjaCheckboxPanel);
        scrollPane.setBorder(new TitledBorder("Povezanost sa usmjerenjima"));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTimNastavnikaPanel() {
        JPanel panel = new JPanel(new BorderLayout(5,5));
        panel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        dostupniNastavniciModel = new DefaultListModel<>();
        dostupniNastavniciList = new JList<>(dostupniNastavniciModel);

        nastavnikSearchField = new JTextField();
        nastavnikSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                refreshDostupniNastavnici();
            }
            public void removeUpdate(DocumentEvent e) {
                refreshDostupniNastavnici();
            }
            public void changedUpdate(DocumentEvent e) {
                refreshDostupniNastavnici();
            }
        });

        JPanel lijeviPanel = new JPanel(new BorderLayout(5,5));
        lijeviPanel.setBorder(new TitledBorder("Dostupni nastavnici"));
        lijeviPanel.add(nastavnikSearchField, BorderLayout.NORTH);
        lijeviPanel.add(new JScrollPane(dostupniNastavniciList), BorderLayout.CENTER);

        JButton dodajNastavnikaBtn = new JButton("▼");
        dodajNastavnikaBtn.setToolTipText("Dodaj odabranog nastavnika u tim");
        dodajNastavnikaBtn.addActionListener(e -> dodajNastavnikaUTim());

        JButton ukloniNastavnikaBtn = new JButton("▲");
        ukloniNastavnikaBtn.setToolTipText("Ukloni odabranog nastavnika iz tima");
        ukloniNastavnikaBtn.addActionListener(e -> ukloniNastavnikaIzTima());

        JPanel srednjiPanel = new JPanel();
        srednjiPanel.setLayout(new BoxLayout(srednjiPanel, BoxLayout.Y_AXIS));
        srednjiPanel.add(Box.createVerticalGlue());
        srednjiPanel.add(dodajNastavnikaBtn);
        srednjiPanel.add(Box.createVerticalStrut(10));
        srednjiPanel.add(ukloniNastavnikaBtn);
        srednjiPanel.add(Box.createVerticalGlue());

        timPredmetaModel = new DefaultListModel<>();
        timPredmetaList = new JList<>(timPredmetaModel);
        JPanel desniPanel = new JPanel(new BorderLayout());
        desniPanel.setBorder(new TitledBorder("Tim za predmet"));
        desniPanel.add(new JScrollPane(timPredmetaList), BorderLayout.CENTER);

        TransferHandler nastavnikHandler = new NastavnikTransferHandler();

        dostupniNastavniciList.setDragEnabled(true);
        dostupniNastavniciList.setDropMode(DropMode.INSERT);
        dostupniNastavniciList.setTransferHandler(nastavnikHandler);

        timPredmetaList.setDragEnabled(true);
        timPredmetaList.setDropMode(DropMode.INSERT);
        timPredmetaList.setTransferHandler(nastavnikHandler);
        panel.add(lijeviPanel, BorderLayout.CENTER);
        panel.add(srednjiPanel, BorderLayout.EAST);
        panel.add(desniPanel, BorderLayout.AFTER_LAST_LINE);
        refreshDostupniNastavnici();
        return panel;
    }

    private void updateTimNastavnikaPanel() {
        int selectedRow = predmetiTable.getSelectedRow();
        if (selectedRow == -1) {
            timPredmetaModel.clear();
            return;
        }
        Integer predmetId = (Integer) predmetiTableModel.getValueAt(selectedRow, 0);

        timPredmetaModel.clear();
        List<Nastavnik> tim = predmetController.getNastavniciZaPredmet(predmetId);
        tim.forEach(timPredmetaModel::addElement);

        refreshDostupniNastavnici();
    }

    private void updateDesniPanel() {
        updateCheckboxesZaPredmet();
        updateTimNastavnikaPanel();
    }

    private void refreshDostupniNastavnici() {
        Integer predmetId = null;
        int selectedRow = predmetiTable.getSelectedRow();
        if (selectedRow != -1) {
            predmetId = (Integer) predmetiTableModel.getValueAt(selectedRow, 0);
        }
        String searchTerm = nastavnikSearchField.getText();
        List<Nastavnik> dostupni = predmetController.findNastavnici(predmetId, searchTerm);
        for (int i = 0; i < dostupni.size(); ++i){System.out.println(dostupni.get(i));}
        Set<Integer> idsUTimu = Collections.list(timPredmetaModel.elements()).stream()
                .map(Nastavnik::getId).collect(Collectors.toSet());
        dostupni.removeIf(n -> idsUTimu.contains(n.getId()));

        dostupniNastavniciModel.clear();
        dostupni.forEach(dostupniNastavniciModel::addElement);
    }

    private void dodajNastavnikaUTim() {
        int predmetRow = predmetiTable.getSelectedRow();
        Nastavnik nastavnik = dostupniNastavniciList.getSelectedValue();
        if (nastavnik == null) {
            JOptionPane.showMessageDialog(this, "Odaberite nastavnika kojeg želite dodati u tim.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (predmetRow == -1) return;

        Integer predmetId = (Integer) predmetiTableModel.getValueAt(predmetRow, 0);
        predmetController.dodajNastavnikaNaPredmet(predmetId, nastavnik.getId());
        updateTimNastavnikaPanel();
        onUpdateSchedule.run();
    }

    private void ukloniNastavnikaIzTima() {
        int predmetRow = predmetiTable.getSelectedRow();
        if (predmetRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo morate odabrati predmet.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Nastavnik nastavnik = timPredmetaList.getSelectedValue();
        if (nastavnik == null) {
            JOptionPane.showMessageDialog(this, "Odaberite nastavnika iz tima (donja lista) kojeg želite ukloniti.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Integer predmetId = (Integer) predmetiTableModel.getValueAt(predmetRow, 0);
        String predmetNaziv = (String) predmetiTableModel.getValueAt(predmetRow, 1);

        int potvrda = JOptionPane.showConfirmDialog(
                this,
                "Da li ste sigurni da želite ukloniti nastavnika " + nastavnik.toString() + " iz tima za predmet '" + predmetNaziv + "'?",
                "Potvrda uklanjanja",
                JOptionPane.YES_NO_OPTION);

        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                predmetController.ukloniNastavnikaSaPredmeta(predmetId, nastavnik.getId());
                updateTimNastavnikaPanel();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void dodajUsmjerenje() {
        String naziv = JOptionPane.showInputDialog(this, "Unesite naziv novog usmjerenja:", "Dodaj Usmjerenje", JOptionPane.PLAIN_MESSAGE);
        if (naziv == null || naziv.trim().isEmpty()) return;

        try {
            UsmjerenjeDTO dto = new UsmjerenjeDTO();
            dto.setNaziv(naziv.trim());
            usmjerenjeController.dodaj(dto);
            JOptionPane.showMessageDialog(
                    this,
                    "Usmjerenje '" + dto.getNaziv() + "' uspješno dodano.",
                    "Uspjeh",
                    JOptionPane.INFORMATION_MESSAGE
            );
            refreshSve();
            onUpdateSchedule.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void izmijeniUsmjerenje() {
        int selectedRow = usmjerenjaTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite usmjerenje.");
            return;
        }
        Integer usmjerenjeId = (Integer) usmjerenjaTableModel.getValueAt(selectedRow, 0);
        String stariNaziv = (String) usmjerenjaTableModel.getValueAt(selectedRow, 1);

        String noviNaziv = JOptionPane.showInputDialog(this, "Unesite novi naziv za usmjerenje:", stariNaziv);
        if (noviNaziv == null || noviNaziv.trim().isEmpty() || noviNaziv.trim().equals(stariNaziv)) return;

        try {
            usmjerenjeController.izmijeni(usmjerenjeId, noviNaziv.trim());            JOptionPane.showMessageDialog(
                    this,
                    "Usmjerenje uspješno izmijenjeno.",
                    "Uspjeh",
                    JOptionPane.INFORMATION_MESSAGE
            );
            refreshSve();
            onUpdateSchedule.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void obrisiUsmjerenje() {
        int selectedRow = usmjerenjaTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite usmjerenje.");
            return;
        }
        Integer usmjerenjeId = (Integer) usmjerenjaTableModel.getValueAt(selectedRow, 0);
        String naziv = (String) usmjerenjaTableModel.getValueAt(selectedRow, 1);

        int potvrda = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati usmjerenje '" + naziv + "'?", "Potvrda", JOptionPane.YES_NO_OPTION);
        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                usmjerenjeController.obrisi(naziv);            JOptionPane.showMessageDialog(
                        this,
                        "Usmjerenje uspješno obrisano.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshSve();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Brisanje nije moguće", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void dodajPredmet() {
        JTextField nazivField = new JTextField();
        JComboBox<Semestar> semestarBox = new JComboBox<>();
        JComboBox<UsmjerenjeDTO> usmjerenjeBox = new JComboBox<>();

        semestarController.getSviSemestri().forEach(semestarBox::addItem);
        usmjerenjeController.getAll().forEach(usmjerenjeBox::addItem);

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Naziv predmeta:"));
        panel.add(nazivField);
        panel.add(new JLabel("Semestar:"));
        panel.add(semestarBox);
        panel.add(new JLabel("Primarno usmjerenje:"));
        panel.add(usmjerenjeBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Dodaj Novi Predmet", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String naziv = nazivField.getText().trim();
            Semestar semestar = (Semestar) semestarBox.getSelectedItem();
            UsmjerenjeDTO usmjerenje = (UsmjerenjeDTO) usmjerenjeBox.getSelectedItem();

            try {
                predmetController.dodajPredmet(naziv, semestar, usmjerenje.getNaziv());
                refreshPredmeti();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void izmijeniPredmet() {
        int selectedRow = predmetiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite predmet.");
            return;
        }
        PredmetDTO selektovani = predmetController.findPredmetById((Integer)predmetiTableModel.getValueAt(selectedRow, 0));

        JTextField nazivPolje = new JTextField(selektovani.getNaziv());
        JComboBox<Semestar> semestarBox = new JComboBox<>();
        semestarController.getSviSemestri().forEach(semestarBox::addItem);
        semestarBox.setSelectedItem(selektovani.getSemestar()); // Postavi trenutni

        JPanel popup = new JPanel(new GridLayout(0, 2, 5, 5));
        popup.add(new JLabel("Novi naziv:"));
        popup.add(nazivPolje);
        popup.add(new JLabel("Novi semestar:"));
        popup.add(semestarBox);

        int opcija = JOptionPane.showConfirmDialog(this, popup, "Izmijeni predmet", JOptionPane.OK_CANCEL_OPTION);
        if (opcija == JOptionPane.OK_OPTION) {
            try {
                predmetController.izmijeniPredmet(selektovani.getNaziv(), selektovani.getSemestar(), nazivPolje.getText().trim(), (Semestar) semestarBox.getSelectedItem());
                refreshPredmeti();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void obrisiPredmet() {
        int selectedRow = predmetiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite predmet.");
            return;
        }
        String naziv = (String) predmetiTableModel.getValueAt(selectedRow, 1);
        Semestar semestar = (Semestar) predmetiTableModel.getValueAt(selectedRow, 2);

        int potvrda = JOptionPane.showConfirmDialog(this, "Da li želite obrisati predmet: " + naziv + "?", "Potvrda", JOptionPane.YES_NO_OPTION);
        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                predmetController.izbrisiPredmet(naziv, semestar);
                refreshPredmeti();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Brisanje nije moguće", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void hideIdColumn(JTable table) {
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setMinWidth(0);
    }

    private void refreshUsmjerenja() {
        List<UsmjerenjeDTO> usmjerenja = usmjerenjeController.getAll();
        usmjerenjaTableModel.setRowCount(0);
        usmjerenja.forEach(u -> usmjerenjaTableModel.addRow(new Object[]{u.getId(), u.getNaziv()}));

        filterUsmjerenjeBox.removeAllItems();
        filterUsmjerenjeBox.addItem(null);
        usmjerenja.forEach(filterUsmjerenjeBox::addItem);
    }

    private void refreshSemestriFilter() {
        filterSemestarBox.removeAllItems();
        filterSemestarBox.addItem(null);
        semestarController.getSviSemestri().stream()
                .sorted(Comparator.comparing(Semestar::getBroj))
                .forEach(filterSemestarBox::addItem);
    }

    private void refreshPredmeti() {
        UsmjerenjeDTO odabranoUsmjerenje = (UsmjerenjeDTO) filterUsmjerenjeBox.getSelectedItem();
        Semestar odabraniSemestar = (Semestar) filterSemestarBox.getSelectedItem();

        Integer usmjerenjeId = (odabranoUsmjerenje != null) ? odabranoUsmjerenje.getId() : null;
        Integer semestarId = (odabraniSemestar != null) ? odabraniSemestar.getId() : null;

        List<Predmet> predmeti = predmetController.findPredmeti(usmjerenjeId, semestarId);
        predmetiTableModel.setRowCount(0);
        predmeti.forEach(p -> predmetiTableModel.addRow(new Object[]{p.getId(), p.getNaziv(), p.getSemestar()}));
    }

    private void refreshUsmjerenjaCheckboxList() {
        usmjerenjaCheckboxes.clear();
        usmjerenjaCheckboxPanel.removeAll();
        for (UsmjerenjeDTO u : usmjerenjeController.getAll()) {
            JCheckBox cb = new JCheckBox(u.getNaziv());
            usmjerenjaCheckboxes.put(u.getId(), cb);
            cb.addActionListener(e -> poveziUsmjerenje(u.getId(), cb.isSelected()));
            usmjerenjaCheckboxPanel.add(cb);
        }
        usmjerenjaCheckboxPanel.revalidate();
        usmjerenjaCheckboxPanel.repaint();
    }

    private void updateCheckboxesZaPredmet() {
        usmjerenjaCheckboxes.values().forEach(cb -> cb.setSelected(false));
        int selectedRow = predmetiTable.getSelectedRow();
        if (selectedRow == -1) return;

        Integer predmetId = (Integer) predmetiTable.getValueAt(selectedRow, 0);
        List<UsmjerenjeDTO> povezanaUsmjerenja = predmetController.getUsmjerenjaZaPredmet(predmetId);

        for(UsmjerenjeDTO u : povezanaUsmjerenja) {
            if(usmjerenjaCheckboxes.containsKey(u.getId())) {
                usmjerenjaCheckboxes.get(u.getId()).setSelected(true);
            }
        }
    }

    private void poveziUsmjerenje(int usmjerenjeId, boolean isSelected) {
        int selectedRow = predmetiTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite predmet.");
            usmjerenjaCheckboxes.get(usmjerenjeId).setSelected(!isSelected);
            return;
        }
        Integer predmetId = (Integer) predmetiTable.getValueAt(selectedRow, 0);

        if (isSelected) {
            predmetController.poveziPredmetIUsmjerenje(predmetId, usmjerenjeId);
        } else {
            Integer primarnoUsmjerenjeId = predmetController.getPrimarnoUsmjerenjeId(predmetId);

            if (primarnoUsmjerenjeId != null && primarnoUsmjerenjeId.equals(usmjerenjeId)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Nije moguće ukloniti primarno usmjerenje sa predmeta!",
                        "Greška",
                        JOptionPane.ERROR_MESSAGE
                );
                usmjerenjaCheckboxes.get(usmjerenjeId).setSelected(true);
                return;
            }
            predmetController.ukloniPovezanostPredmetUsmjerenje(predmetId, usmjerenjeId);
        }
        onUpdateSchedule.run();
    }

    private class NastavnikTransferHandler extends TransferHandler {

        private final DataFlavor nastavnikFlavor = new DataFlavor(Nastavnik.class, "Nastavnik");

        @Override
        public int getSourceActions(JComponent c) {
            return MOVE;
        }

        @Override
        protected Transferable createTransferable(JComponent c) {
            JList<?> sourceList = (JList<?>) c;
            Nastavnik nastavnik = (Nastavnik) sourceList.getSelectedValue();
            if (nastavnik == null) {
                return null;
            }
            return new NastavnikTransferable(nastavnik);
        }

        @Override
        public boolean canImport(TransferSupport support) {
            // Dozvoljen drop samo ako su podaci tipa Nastavnik
            return support.isDataFlavorSupported(nastavnikFlavor);
        }

        @Override
        public boolean importData(TransferSupport support) {
            if (!canImport(support)) {
                return false;
            }

            try {
                Nastavnik nastavnik = (Nastavnik) support.getTransferable().getTransferData(nastavnikFlavor);
                JList.DropLocation dl = (JList.DropLocation) support.getDropLocation();
                JList<?> targetList = (JList<?>) support.getComponent();

                int predmetRow = predmetiTable.getSelectedRow();
                if (predmetRow == -1) return false;
                Integer predmetId = (Integer) predmetiTableModel.getValueAt(predmetRow, 0);

                if (targetList == timPredmetaList) {
                    predmetController.dodajNastavnikaNaPredmet(predmetId, nastavnik.getId());
                } else if (targetList == dostupniNastavniciList) {
                    predmetController.ukloniNastavnikaSaPredmeta(predmetId, nastavnik.getId());
                }

                updateTimNastavnikaPanel();
                onUpdateSchedule.run();
                return true;

            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        private class NastavnikTransferable implements Transferable {
            private final Nastavnik nastavnik;

            public NastavnikTransferable(Nastavnik nastavnik) {
                this.nastavnik = nastavnik;
            }

            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[]{nastavnikFlavor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor flavor) {
                return flavor.equals(nastavnikFlavor);
            }

            @Override
            public Object getTransferData(DataFlavor flavor) {
                return nastavnik;
            }
        }
    }
}