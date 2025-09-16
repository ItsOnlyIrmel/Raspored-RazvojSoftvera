package view.ProdekanPanel;

import controller.SalaController;
import controller.ZgradaController;
import dto.SalaDTO;
import dto.ZgradaDTO;
import model.Zgrada;
import model.Sala;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import javax.swing.SpinnerNumberModel;


public class ZgradeISalePanel extends JPanel {

    private final ProdekanPanel parentPanel;
    private final ProdekanService service;
    private final ZgradaController zgradaController;
    private final SalaController salaController;
    private final Runnable onUpdateSchedule;

    private DefaultTableModel zgradeTableModel;
    private JTable zgradeTable;
    private JTextField zgradaSearchField;

    private DefaultTableModel saleTableModel;
    private JTable saleTable;
    private JTextField salaSearchField;


    private static final Color POZADINA_BOJA = new Color(245, 245, 245);
    private static final Color ZELENA_POZADINA = new Color(173, 223, 173);
    private static final Color TAMNOZELENA_BOJA = new Color(34, 139, 34);
    private static final Color BORDER_BOJA = new Color(200, 200, 200);

    public ZgradeISalePanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.service = parentPanel.getService();
        this.zgradaController = parentPanel.getZgradaController();
        this.salaController = parentPanel.getSalaController();
        this.onUpdateSchedule = parentPanel::osvjeziPrikazRasporeda;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(POZADINA_BOJA);


        JPanel mainContentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        mainContentPanel.setOpaque(false);
        mainContentPanel.add(createZgradePanel());
        mainContentPanel.add(createSalePanel());

        add(mainContentPanel, BorderLayout.CENTER);
        refreshZgrade();
    }

    private JPanel createZgradePanel() {
        zgradeTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv zgrade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        zgradeTable = new JTable(zgradeTableModel);

        zgradeTable.setFillsViewportHeight(true);
        zgradeTable.setRowHeight(30);
        zgradeTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        zgradeTable.setGridColor(BORDER_BOJA);
        zgradeTable.setShowHorizontalLines(true); // Dodane vodoravne linije
        zgradeTable.setShowVerticalLines(false);

        JTableHeader zgradaHeader = zgradeTable.getTableHeader();
        zgradaHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        zgradaHeader.setBackground(TAMNOZELENA_BOJA);
        zgradaHeader.setForeground(Color.WHITE);
        zgradaHeader.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));
        zgradeTable.setSelectionBackground(ZELENA_POZADINA);
        zgradeTable.setSelectionForeground(Color.BLACK);

        hideIdColumn(zgradeTable);
        TableRowSorter<DefaultTableModel> zgradeSorter = new TableRowSorter<>(zgradeTableModel);
        zgradeTable.setRowSorter(zgradeSorter);

        zgradaSearchField = new JTextField();
        zgradaSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { refreshZgrade(); }
            public void removeUpdate(DocumentEvent e) { refreshZgrade(); }
            public void insertUpdate(DocumentEvent e) { refreshZgrade(); }
        });

        zgradeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && zgradeTable.getSelectedRow() != -1) {
                refreshSale();
            }
        });

        JButton dodajBtn = new JButton("➕");
        JButton izmijeniBtn = new JButton("✏️");
        JButton obrisiBtn = new JButton("🗑️");
        postaviStilZaGumb(dodajBtn, ZELENA_POZADINA, TAMNOZELENA_BOJA);
        postaviStilZaGumb(izmijeniBtn, ZELENA_POZADINA, TAMNOZELENA_BOJA);
        postaviStilZaGumb(obrisiBtn, ZELENA_POZADINA, TAMNOZELENA_BOJA);

        dodajBtn.setToolTipText("Dodaj novu zgradu");
        dodajBtn.addActionListener(e -> dodajZgradu());

        izmijeniBtn.setToolTipText("Izmijeni odabranu zgradu");
        izmijeniBtn.addActionListener(e -> izmijeniZgradu());

        obrisiBtn.setToolTipText("Obriši odabranu zgradu");
        obrisiBtn.addActionListener(e -> obrisiZgradu());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(dodajBtn);
        buttonPanel.add(izmijeniBtn);
        buttonPanel.add(obrisiBtn);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Pretraga:"), BorderLayout.WEST);
        searchPanel.add(zgradaSearchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setOpaque(false);
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        JPanel finalPanel = new JPanel(new BorderLayout(5, 5));
        finalPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOZELENA_BOJA),
                "Zgrade",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16),
                TAMNOZELENA_BOJA
        ));
        finalPanel.setOpaque(false);
        finalPanel.add(topContainer, BorderLayout.NORTH);
        finalPanel.add(new JScrollPane(zgradeTable), BorderLayout.CENTER);
        return finalPanel;
    }

    private void postaviStilZaGumb(JButton button, Color background, Color foreground) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(foreground, 1));
        button.setPreferredSize(new Dimension(35, 30));
    }

    private JPanel createSalePanel() {
        saleTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv sale", "Kapacitet"}, 0){
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        saleTable = new JTable(saleTableModel);

        saleTable.setFillsViewportHeight(true);
        saleTable.setRowHeight(30);
        saleTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        saleTable.setGridColor(BORDER_BOJA);
        saleTable.setShowHorizontalLines(true); // Dodane vodoravne linije
        saleTable.setShowVerticalLines(false);

        JTableHeader salaHeader = saleTable.getTableHeader();
        salaHeader.setFont(new Font("SansSerif", Font.BOLD, 14));
        salaHeader.setBackground(TAMNOZELENA_BOJA);
        salaHeader.setForeground(Color.WHITE);
        salaHeader.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));
        saleTable.setSelectionBackground(ZELENA_POZADINA);
        saleTable.setSelectionForeground(Color.BLACK);

        hideIdColumn(saleTable);
        TableRowSorter<DefaultTableModel> saleSorter = new TableRowSorter<>(saleTableModel);
        saleTable.setRowSorter(saleSorter);
        saleSorter.setComparator(2, (Integer o1, Integer o2) -> o1.compareTo(o2));

        salaSearchField = new JTextField();
        salaSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { refreshSale(); }
            public void removeUpdate(DocumentEvent e) { refreshSale(); }
            public void insertUpdate(DocumentEvent e) { refreshSale(); }
        });


        JButton dodajBtn = new JButton("➕");
        JButton izmijeniBtn = new JButton("✏️");
        JButton obrisiBtn = new JButton("🗑️");
        postaviStilZaGumb(dodajBtn, ZELENA_POZADINA, TAMNOZELENA_BOJA);
        postaviStilZaGumb(izmijeniBtn, ZELENA_POZADINA, TAMNOZELENA_BOJA);
        postaviStilZaGumb(obrisiBtn, ZELENA_POZADINA, TAMNOZELENA_BOJA);

        dodajBtn.setToolTipText("Dodaj novu salu u odabranu zgradu");
        dodajBtn.addActionListener(e -> dodajSalu());

        izmijeniBtn.setToolTipText("Izmijeni odabranu salu");
        izmijeniBtn.addActionListener(e -> izmijeniSalu());

        obrisiBtn.setToolTipText("Obriši odabranu salu");
        obrisiBtn.addActionListener(e -> obrisiSalu());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(dodajBtn);
        buttonPanel.add(izmijeniBtn);
        buttonPanel.add(obrisiBtn);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Pretraga:"), BorderLayout.WEST);
        searchPanel.add(salaSearchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setOpaque(false);
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        JPanel finalPanel = new JPanel(new BorderLayout(5, 5));
        finalPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNOZELENA_BOJA),
                "Sale u odabranoj zgradi",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16),
                TAMNOZELENA_BOJA
        ));
        finalPanel.setOpaque(false);
        finalPanel.add(topContainer, BorderLayout.NORTH);
        finalPanel.add(new JScrollPane(saleTable), BorderLayout.CENTER);
        return finalPanel;
    }

    private void dodajSalu() {
        int selectedRow = zgradeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo morate odabrati zgradu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Integer zgradaId = (Integer) zgradeTable.getValueAt(selectedRow, 0);
        String nazivZgrade = (String) zgradeTable.getValueAt(selectedRow, 1);

        JTextField nazivField = new JTextField();
        JSpinner kapacitetSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 500, 1));

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Naziv sale:"));
        panel.add(nazivField);
        panel.add(new JLabel("Kapacitet:"));
        panel.add(kapacitetSpinner);

        int result = JOptionPane.showConfirmDialog(this, panel, "Dodaj novu salu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String nazivSale = nazivField.getText().trim();
            int kapacitet = (Integer) kapacitetSpinner.getValue();

            if (nazivSale.isBlank()) {
                JOptionPane.showMessageDialog(this, "Naziv sale ne može biti prazan.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                SalaDTO dto = new SalaDTO();
                dto.setNaziv(nazivSale);
                dto.setKapacitet(kapacitet);
                dto.setZgradaId(zgradaId);

                salaController.dodajZgraduISalu(dto);

                JOptionPane.showMessageDialog(this, "Sala '" + nazivSale + "' je uspješno dodana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                refreshSale();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri dodavanju sale: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshZgrade() {
        String searchTerm = zgradaSearchField.getText();
        List<Zgrada> zgrade = service.findZgrade(searchTerm);
        zgradeTableModel.setRowCount(0);
        for (Zgrada z : zgrade) {
            zgradeTableModel.addRow(new Object[]{z.getId(), z.getNaziv()});
        }
    }

    private void refreshSale() {
        int selectedRow = zgradeTable.getSelectedRow();
        saleTableModel.setRowCount(0);
        if (selectedRow != -1) {
            Integer zgradaId = (Integer) zgradeTable.getValueAt(selectedRow, 0);
            String searchTerm = salaSearchField.getText();
            List<Sala> sale = service.findSale(zgradaId, searchTerm);
            for (Sala s : sale) {
                saleTableModel.addRow(new Object[]{s.getId(), s.getNaziv(), s.getKapacitet()});
            }
        }
    }

    private void hideIdColumn(JTable table) {
        TableColumnModel tcm = table.getColumnModel();
        tcm.getColumn(0).setMaxWidth(0);
        tcm.getColumn(0).setMinWidth(0);
        tcm.getColumn(0).setPreferredWidth(0);
    }

    private void dodajZgradu() {
        String naziv = JOptionPane.showInputDialog(
                this,
                "Unesite naziv nove zgrade:",
                "Dodavanje Nove Zgrade",
                JOptionPane.PLAIN_MESSAGE
        );

        if (naziv == null || naziv.trim().isBlank()) {
            return;
        }

        String finalNaziv = naziv.trim();

        try {
            ZgradaDTO dto = new ZgradaDTO();
            dto.setNaziv(finalNaziv);

            zgradaController.dodajZgradu(dto);

            JOptionPane.showMessageDialog(
                    this,
                    "Zgrada '" + finalNaziv + "' je uspješno dodana.",
                    "Uspjeh",
                    JOptionPane.INFORMATION_MESSAGE
            );

            refreshZgrade();
            onUpdateSchedule.run();

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Greška pri dodavanju zgrade: " + ex.getMessage(),
                    "Greška",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void izmijeniZgradu() {
        int selectedRow = zgradeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite zgradu koju želite izmijeniti.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Integer zgradaId = (Integer) zgradeTable.getValueAt(selectedRow, 0);
        String trenutniNaziv = (String) zgradeTable.getValueAt(selectedRow, 1);

        String noviNaziv = JOptionPane.showInputDialog(this, "Unesite novi naziv za zgradu:", trenutniNaziv);

        if (noviNaziv != null && !noviNaziv.trim().isBlank() && !noviNaziv.trim().equals(trenutniNaziv)) {
            try {
                ZgradaDTO dto = new ZgradaDTO();
                dto.setId(zgradaId);
                dto.setNaziv(noviNaziv.trim());
                zgradaController.izmijeniZgradu(zgradaId, noviNaziv);
                JOptionPane.showMessageDialog(
                        this,
                        "Zgrada je uspješno izmijenjena.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshZgrade();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri izmjeni zgrade: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void obrisiZgradu() {
        int selectedRow = zgradeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite zgradu koju želite obrisati.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Integer zgradaId = (Integer) zgradeTable.getValueAt(selectedRow, 0);
        String naziv = (String) zgradeTable.getValueAt(selectedRow, 1);

        int potvrda = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati zgradu '" + naziv + "'?\nSve sale unutar nje će takođe biti obrisane.", "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                ZgradaDTO dto = new ZgradaDTO();
                dto.setId(zgradaId);
                zgradaController.izbrisiZgradu(dto);
                JOptionPane.showMessageDialog(
                        this,
                        "Zgrada '" + naziv + "' je uspješno obrisana.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshZgrade();
                saleTableModel.setRowCount(0);
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void izmijeniSalu() {
        int selectedZgradaRow = zgradeTable.getSelectedRow();
        if (selectedZgradaRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite zgradu.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int selectedRow = saleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite salu koju želite izmijeniti.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Integer zgradaId = (Integer) zgradeTable.getValueAt(selectedZgradaRow, 0);

        Integer salaId = (Integer) saleTable.getValueAt(selectedRow, 0);
        String trenutniNaziv = (String) saleTable.getValueAt(selectedRow, 1);
        int trenutniKapacitet = (int) saleTable.getValueAt(selectedRow, 2);

        JTextField nazivField = new JTextField(trenutniNaziv, 10);
        JSpinner kapacitetSpinner = new JSpinner(new SpinnerNumberModel(trenutniKapacitet, 1, 1000, 5));
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 5));
        panel.add(new JLabel("Novi naziv sale:"));
        panel.add(nazivField);
        panel.add(new JLabel("Novi kapacitet:"));
        panel.add(kapacitetSpinner);

        int result = JOptionPane.showConfirmDialog(this, panel, "Izmijeni salu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String noviNaziv = nazivField.getText().trim();
            int noviKapacitet = (Integer) kapacitetSpinner.getValue();

            try {
                SalaDTO dto = new SalaDTO();
                dto.setId(salaId);
                dto.setNaziv(noviNaziv);
                dto.setKapacitet(noviKapacitet);
                dto.setZgradaId(zgradaId);
                salaController.izmijeniSalu(salaId, noviNaziv, noviKapacitet);
                JOptionPane.showMessageDialog(
                        this,
                        "Sala je uspješno izmijenjena.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );

                refreshSale();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri izmjeni sale: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void obrisiSalu() {
        int selectedRow = saleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite salu koju želite obrisati.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Integer salaId = (Integer) saleTable.getValueAt(selectedRow, 0);
        String naziv = (String) saleTable.getValueAt(selectedRow, 1);
        int potvrda = JOptionPane.showConfirmDialog(this,
                "Da li ste sigurni da želite obrisati salu '" + naziv + "'?",
                "Potvrda brisanja",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                salaController.izbrisiSalu(salaId);

                JOptionPane.showMessageDialog(this,
                        "Sala '" + naziv + "' je uspješno obrisana.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE);

                refreshSale();
                onUpdateSchedule.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Greška pri brisanju: " + ex.getMessage(),
                        "Greška",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}