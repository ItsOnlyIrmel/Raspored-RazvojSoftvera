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
import java.awt.*;
import java.util.List;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.TableRowSorter;


public class ZgradeISalePanel extends JPanel {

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

    public ZgradeISalePanel(ZgradaController zgradaController, SalaController salaController, Runnable onUpdateSchedule) {
        this.service = new ProdekanService();
        this.zgradaController = zgradaController;
        this.salaController = salaController;
        this.onUpdateSchedule = onUpdateSchedule;
        setLayout(new GridLayout(1, 2, 20, 0));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createZgradePanel());
        add(createSalePanel());

        refreshZgrade();
    }

    private JPanel createZgradePanel() {
        // --- Tabela umjesto JList ---
        zgradeTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv zgrade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        zgradeTable = new JTable(zgradeTableModel);
        hideIdColumn(zgradeTable);
        TableRowSorter<DefaultTableModel> zgradeSorter = new TableRowSorter<>(zgradeTableModel);
        zgradeTable.setRowSorter(zgradeSorter);

        // --- Polje za pretragu ---
        zgradaSearchField = new JTextField();
        zgradaSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { refreshZgrade(); }
            public void removeUpdate(DocumentEvent e) { refreshZgrade(); }
            public void insertUpdate(DocumentEvent e) { refreshZgrade(); }
        });

        // --- Listener za selekciju reda u tabeli ---
        zgradeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && zgradeTable.getSelectedRow() != -1) {
                refreshSale();
            }
        });

        // --- Dugmad ---
        JButton dodajBtn = new JButton("➕");
        dodajBtn.setToolTipText("Dodaj novu zgradu");
        dodajBtn.addActionListener(e -> dodajZgradu());

        JButton izmijeniBtn = new JButton("✏️");
        izmijeniBtn.setToolTipText("Izmijeni odabranu zgradu");
        izmijeniBtn.addActionListener(e -> izmijeniZgradu());

        JButton obrisiBtn = new JButton("🗑️");
        obrisiBtn.setToolTipText("Obriši odabranu zgradu");
        obrisiBtn.addActionListener(e -> obrisiZgradu());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(dodajBtn);
        buttonPanel.add(izmijeniBtn);
        buttonPanel.add(obrisiBtn);

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Pretraga:"), BorderLayout.WEST);
        searchPanel.add(zgradaSearchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        JPanel finalPanel = new JPanel(new BorderLayout(5, 5));
        finalPanel.setBorder(new TitledBorder("Zgrade"));
        finalPanel.add(topContainer, BorderLayout.NORTH);
        finalPanel.add(new JScrollPane(zgradeTable), BorderLayout.CENTER);
        return finalPanel;
    }
    private JPanel createSalePanel() {
        // --- Tabela za sale sa kapacitetom ---
        saleTableModel = new DefaultTableModel(new Object[]{"ID", "Naziv sale", "Kapacitet"}, 0){
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        saleTable = new JTable(saleTableModel);
        hideIdColumn(saleTable);
        TableRowSorter<DefaultTableModel> saleSorter = new TableRowSorter<>(saleTableModel);
        saleTable.setRowSorter(saleSorter);
        saleSorter.setComparator(2, (Integer o1, Integer o2) -> o1.compareTo(o2));


        // --- Polje za pretragu ---
        salaSearchField = new JTextField();
        salaSearchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { refreshSale(); }
            public void removeUpdate(DocumentEvent e) { refreshSale(); }
            public void insertUpdate(DocumentEvent e) { refreshSale(); }
        });

        // --- Dugmad ---
        JButton dodajBtn = new JButton("➕");
        dodajBtn.setToolTipText("Dodaj novu salu u odabranu zgradu");
        dodajBtn.addActionListener(e -> dodajSalu());

        JButton izmijeniBtn = new JButton("✏️");
        izmijeniBtn.setToolTipText("Izmijeni odabranu salu");
        izmijeniBtn.addActionListener(e -> izmijeniSalu());

        JButton obrisiBtn = new JButton("🗑️");
        obrisiBtn.setToolTipText("Obriši odabranu salu");
        obrisiBtn.addActionListener(e -> obrisiSalu());
        // ... (kreiranje dugmadi izmijeniBtn, obrisiBtn na isti način)

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(dodajBtn);
        buttonPanel.add(izmijeniBtn);
        buttonPanel.add(obrisiBtn);
        // ...

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Pretraga:"), BorderLayout.WEST);
        searchPanel.add(salaSearchField, BorderLayout.CENTER);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(searchPanel, BorderLayout.NORTH);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        JPanel finalPanel = new JPanel(new BorderLayout(5, 5));
        finalPanel.setBorder(new TitledBorder("Sale u odabranoj zgradi"));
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

        // --- Custom dijalog za unos sale ---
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
                // Kreiranje DTO-a i poziv kontrolera
                SalaDTO dto = new SalaDTO();
                dto.setNaziv(nazivSale);
                dto.setKapacitet(kapacitet);
                dto.setZgradaId(zgradaId);

                salaController.dodajZgraduISalu(dto);

                JOptionPane.showMessageDialog(this, "Sala '" + nazivSale + "' je uspješno dodana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                refreshSale();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri dodavanju sale: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    public void refreshZgrade() {
        String searchTerm = zgradaSearchField.getText();
        List<Zgrada> zgrade = service.findZgrade(searchTerm); // Poziv nove metode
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
            List<Sala> sale = service.findSale(zgradaId, searchTerm); // Poziv nove metode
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
                this, // parentComponent
                "Unesite naziv nove zgrade:", // message
                "Dodavanje Nove Zgrade", // title
                JOptionPane.PLAIN_MESSAGE // messageType
        );

        // Provjera da li je korisnik kliknuo "Cancel" ili unio prazan string
        if (naziv == null || naziv.trim().isBlank()) {
            return; // Prekini akciju ako nema unosa ili je korisnik odustao
        }

        String finalNaziv = naziv.trim();

        try {
            // Kreiranje DTO objekta koji se šalje u niže slojeve aplikacije
            ZgradaDTO dto = new ZgradaDTO();
            dto.setNaziv(finalNaziv);

            // Poziv kontrolera da doda zgradu.
            // Pretpostavka je da će kontroler/servis baciti izuzetak ako zgrada već postoji.
            zgradaController.dodajZgradu(dto);

            // Ako je sve prošlo bez greške, prikaži poruku o uspjehu i osvježi tabelu
            JOptionPane.showMessageDialog(
                    this,
                    "Zgrada '" + finalNaziv + "' je uspješno dodana.",
                    "Uspjeh",
                    JOptionPane.INFORMATION_MESSAGE
            );

            refreshZgrade(); // Osvježava prikaz u tabeli sa zgradama

        } catch (RuntimeException ex) {
            // Uhvati grešku iz kontrolera/servisa (npr. ako zgrada već postoji) i prikaži je korisniku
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
                zgradaController.izmijeniZgradu(zgradaId, noviNaziv); // Kontroler prima DTO
                JOptionPane.showMessageDialog(
                        this,
                        "Zgrada je uspješno izmijenjena.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshZgrade();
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
                saleTableModel.setRowCount(0); // Očisti prikaz sala
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

// -- Metode za SALE --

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

        // Custom dijalog za izmjenu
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
                // ZgradaId se ne mijenja, ali ga kontroler može zahtijevati
                salaController.izmijeniSalu(salaId, noviNaziv, noviKapacitet); // Kontroler prima DTO
                JOptionPane.showMessageDialog(
                        this,
                        "Sala je uspješno izmijenjena.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );

                refreshSale();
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

        int potvrda = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati salu '" + naziv + "'?", "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                SalaDTO dto = new SalaDTO();
                dto.setId(salaId);
                dto.setNaziv(naziv);
                salaController.izbrisiSalu(dto); // Kontroler prima ID
                JOptionPane.showMessageDialog(
                        this,
                        "Sala '" + naziv + "' je uspješno obrisana.",
                        "Uspjeh",
                        JOptionPane.INFORMATION_MESSAGE
                );
                refreshSale();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}