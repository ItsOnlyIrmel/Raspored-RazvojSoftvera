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
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class PredmetiPanel extends JPanel {
    private boolean isInitializing = false;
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


    private static final Color POZADINA_BOJA = new Color(255, 240, 245);
    private static final Color ROZA_POZADINA = new Color(255, 182, 193);
    private static final Color TAMNOMAGENTA_BOJA = new Color(139, 0, 139);
    private static final Color BORDER_BOJA = new Color(220, 220, 220);

    public PredmetiPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.predmetController = parentPanel.getPredmetController();
        this.usmjerenjeController = parentPanel.getUsmjerenjeController();
        this.semestarController = parentPanel.getSemestarController();
        this.onUpdateSchedule = parentPanel::osvjeziPrikazRasporeda;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(POZADINA_BOJA);

        JPanel mainContentPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        mainContentPanel.setOpaque(false);
        mainContentPanel.add(createUsmjerenjaPanel());
        mainContentPanel.add(createPredmetiPanel());
        mainContentPanel.add(createDesniPanelSaTabovima());

        add(mainContentPanel, BorderLayout.CENTER);

        refreshSve();
        desniTabbedPane.setEnabledAt(0, false);
        desniTabbedPane.setEnabledAt(1, false);
    }

    private JPanel createUsmjerenjaPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOMAGENTA_BOJA),
                "Usmjerenja",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), TAMNOMAGENTA_BOJA
        ));

        usmjerenjaTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv usmjerenja"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        usmjerenjaTable = new JTable(usmjerenjaTableModel);
        postaviStilZaTabelu(usmjerenjaTable);

        hideIdColumn(usmjerenjaTable);

        JButton dodajBtn = new JButton("Dodaj");
        JButton izmijeniBtn = new JButton("Izmijeni");
        JButton obrisiBtn = new JButton("Obriši");
        postaviStilZaGumb(dodajBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 14);
        postaviStilZaGumb(izmijeniBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 14);
        postaviStilZaGumb(obrisiBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 14);

        dodajBtn.addActionListener(e -> dodajUsmjerenje());
        izmijeniBtn.addActionListener(e -> izmijeniUsmjerenje());
        obrisiBtn.addActionListener(e -> obrisiUsmjerenje());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        btnPanel.add(dodajBtn);
        btnPanel.add(izmijeniBtn);
        btnPanel.add(obrisiBtn);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setOpaque(false);
        contentPanel.add(new JScrollPane(usmjerenjaTable), BorderLayout.CENTER);
        contentPanel.add(btnPanel, BorderLayout.SOUTH);

        panel.add(contentPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createPredmetiPanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOMAGENTA_BOJA),
                "Predmeti",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), TAMNOMAGENTA_BOJA
        ));

        filterUsmjerenjeBox = new JComboBox<>();
        filterSemestarBox = new JComboBox<>();
        filterUsmjerenjeBox.addActionListener(e -> {
            if (!isInitializing) {
                refreshPredmeti();
            }
        });
        filterSemestarBox.addActionListener(e -> {
            if (!isInitializing) {
                refreshPredmeti();
            }
        });

        JPanel filterPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Filtriraj po usmjerenju:"));
        filterPanel.add(filterUsmjerenjeBox);
        filterPanel.add(new JLabel("Filtriraj po semestru:"));
        filterPanel.add(filterSemestarBox);

        predmetiTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv predmeta", "Semestar"}, 0){
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        predmetiTable = new JTable(predmetiTableModel);
        postaviStilZaTabelu(predmetiTable);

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
        JButton izmijeniBtn = new JButton("Izmijeni");
        JButton obrisiBtn = new JButton("Obriši");
        postaviStilZaGumb(dodajBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 14);
        postaviStilZaGumb(izmijeniBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 14);
        postaviStilZaGumb(obrisiBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 14);

        dodajBtn.addActionListener(e -> dodajPredmet());
        izmijeniBtn.addActionListener(e -> izmijeniPredmet());
        obrisiBtn.addActionListener(e -> obrisiPredmet());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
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
        desniTabbedPane.setBackground(POZADINA_BOJA);
        desniTabbedPane.setForeground(TAMNOMAGENTA_BOJA);
        desniTabbedPane.setFont(new Font("SansSerif", Font.BOLD, 12));
        desniTabbedPane.addTab("Povezana Usmjerenja", createPovezivanjeUsmjerenjaPanel());
        desniTabbedPane.addTab("Tim Nastavnika", createTimNastavnikaPanel());
        return desniTabbedPane;
    }

    private JPanel createPovezivanjeUsmjerenjaPanel() {
        usmjerenjaCheckboxPanel.setLayout(new BoxLayout(usmjerenjaCheckboxPanel, BoxLayout.Y_AXIS));
        usmjerenjaCheckboxPanel.setOpaque(false);
        JScrollPane scrollPane = new JScrollPane(usmjerenjaCheckboxPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOMAGENTA_BOJA),
                "Povezanost sa usmjerenjima",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14), TAMNOMAGENTA_BOJA
        ));

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTimNastavnikaPanel() {
        JPanel panel = new JPanel(new BorderLayout(5,5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(5,5,5,5));

        dostupniNastavniciModel = new DefaultListModel<>();
        dostupniNastavniciList = new JList<>(dostupniNastavniciModel);
        postaviStilZaListu(dostupniNastavniciList);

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
        lijeviPanel.setOpaque(false);
        lijeviPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOMAGENTA_BOJA),
                "Dostupni nastavnici",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14), TAMNOMAGENTA_BOJA
        ));
        lijeviPanel.add(nastavnikSearchField, BorderLayout.NORTH);
        lijeviPanel.add(new JScrollPane(dostupniNastavniciList), BorderLayout.CENTER);

        JButton dodajNastavnikaBtn = new JButton("▼");
        JButton ukloniNastavnikaBtn = new JButton("▲");
        postaviStilZaGumb(dodajNastavnikaBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 18);
        postaviStilZaGumb(ukloniNastavnikaBtn, ROZA_POZADINA, TAMNOMAGENTA_BOJA, 18);

        dodajNastavnikaBtn.setToolTipText("Dodaj odabranog nastavnika u tim");
        dodajNastavnikaBtn.addActionListener(e -> dodajNastavnikaUTim());

        ukloniNastavnikaBtn.setToolTipText("Ukloni odabranog nastavnika iz tima");
        ukloniNastavnikaBtn.addActionListener(e -> ukloniNastavnikaIzTima());

        JPanel srednjiPanel = new JPanel();
        srednjiPanel.setOpaque(false);
        srednjiPanel.setLayout(new BoxLayout(srednjiPanel, BoxLayout.Y_AXIS));
        srednjiPanel.add(Box.createVerticalGlue());
        srednjiPanel.add(dodajNastavnikaBtn);
        srednjiPanel.add(Box.createVerticalStrut(10));
        srednjiPanel.add(ukloniNastavnikaBtn);
        srednjiPanel.add(Box.createVerticalGlue());

        timPredmetaModel = new DefaultListModel<>();
        timPredmetaList = new JList<>(timPredmetaModel);
        postaviStilZaListu(timPredmetaList);

        JPanel desniPanel = new JPanel(new BorderLayout());
        desniPanel.setOpaque(false);
        desniPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOMAGENTA_BOJA),
                "Tim za predmet",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 14), TAMNOMAGENTA_BOJA
        ));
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

    private void postaviStilZaTabelu(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setGridColor(BORDER_BOJA);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBackground(TAMNOMAGENTA_BOJA);
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));

        table.setSelectionBackground(ROZA_POZADINA);
        table.setSelectionForeground(Color.BLACK);
    }

    private void postaviStilZaGumb(JButton button, Color background, Color foreground, int fontSize) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(foreground, 1));
        button.setFont(new Font("SansSerif", Font.BOLD, fontSize));
    }

    private void postaviStilZaListu(JList<?> list) {
        list.setFont(new Font("SansSerif", Font.PLAIN, 14));
        list.setSelectionBackground(ROZA_POZADINA);
        list.setSelectionForeground(Color.BLACK);
        list.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));
    }

    public void refreshSve() {
        isInitializing = true;
        try {
            refreshUsmjerenja();
            refreshSemestriFilter();
        } finally {
            isInitializing = false;
        }
        refreshPredmeti();

        refreshUsmjerenjaCheckboxList();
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
        TableColumnModel tcm = table.getColumnModel();
        tcm.getColumn(0).setMaxWidth(0);
        tcm.getColumn(0).setMinWidth(0);
        tcm.getColumn(0).setPreferredWidth(0);
    }

    private void refreshUsmjerenja() {
        List<UsmjerenjeDTO> usmjerenja = usmjerenjeController.getAll();
        usmjerenjaTableModel.setRowCount(0);
        usmjerenja.forEach(u -> usmjerenjaTableModel.addRow(new Object[]{u.getId(), u.getNaziv()}));

        ((DefaultComboBoxModel<UsmjerenjeDTO>) filterUsmjerenjeBox.getModel()).removeAllElements();
        filterUsmjerenjeBox.addItem(null);
        usmjerenja.forEach(filterUsmjerenjeBox::addItem);
    }

    private void refreshSemestriFilter() {
        ((DefaultComboBoxModel<Semestar>) filterSemestarBox.getModel()).removeAllElements();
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
            cb.setOpaque(false);
            cb.setForeground(TAMNOMAGENTA_BOJA);
            cb.setFont(new Font("SansSerif", Font.PLAIN, 14));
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