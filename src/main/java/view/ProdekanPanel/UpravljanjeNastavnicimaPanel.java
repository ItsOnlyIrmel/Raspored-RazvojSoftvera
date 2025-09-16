package view.ProdekanPanel;

import controller.NastavnikController;
import dto.NastavnikDTO;
import model.Nastavnik;
import model.Usmjerenje;
import net.miginfocom.swing.MigLayout;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.Objects;

public class UpravljanjeNastavnicimaPanel extends JPanel {
    private final ProdekanService service;
    private final NastavnikController controller;
    private final ProdekanPanel parentPanel;

    private JTable nastavniciTable;
    private DefaultTableModel tableModel;
    private JComboBox<Usmjerenje> odsjekFilterBox;

    private static final Color POZADINA_BOJA = new Color(255, 255, 224);
    private static final Color ZUTA_BOJA = new Color(255, 223, 186);
    private static final Color TAMNO_ZUTA_BOJA = new Color(255, 165, 0);
    private static final Color BORDER_BOJA = new Color(220, 220, 220);
    private static final Color TAMNI_TEKST = new Color(102, 51, 0);

    public UpravljanjeNastavnicimaPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.controller = parentPanel.getNastavnikController();
        this.service = parentPanel.getService();

        setLayout(new BorderLayout(10, 10));
        setBackground(POZADINA_BOJA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.setOpaque(false);
        mainContentPanel.add(createFilterPanel(), BorderLayout.NORTH);
        mainContentPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainContentPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        add(mainContentPanel, BorderLayout.CENTER);

        ucitajUsmjerenjaUFilter();
        refreshTable();
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setOpaque(false);
        panel.add(new JLabel("<html><b><font color='#" + String.format("%06x", TAMNI_TEKST.getRGB() & 0xFFFFFF) + "'>Filtriraj po usmjerenju:</font></b></html>"));
        odsjekFilterBox = new JComboBox<>();
        odsjekFilterBox.setPreferredSize(new Dimension(250, 30));
        odsjekFilterBox.setBackground(ZUTA_BOJA);
        odsjekFilterBox.setForeground(TAMNI_TEKST);
        odsjekFilterBox.setFont(new Font("SansSerif", Font.BOLD, 14));

        odsjekFilterBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Sva Usmjerenja --");
                }
                return this;
            }
        });

        JButton prikaziSveBtn = new JButton("Prikaži Sve");
        postaviStilZaGumb(prikaziSveBtn);
        odsjekFilterBox.addActionListener(e -> refreshTable());
        prikaziSveBtn.addActionListener(e -> {
            odsjekFilterBox.setSelectedItem(null);
            refreshTable();
        });

        panel.add(odsjekFilterBox);
        panel.add(prikaziSveBtn);
        return panel;
    }

    private JScrollPane createTablePanel() {
        tableModel = new DefaultTableModel(new Object[]{"ID", "Ime", "Prezime", "Zvanje", "Odsjek", "Username"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        nastavniciTable = new JTable(tableModel);
        nastavniciTable.removeColumn(nastavniciTable.getColumnModel().getColumn(0));
        nastavniciTable.setRowSorter(new TableRowSorter<>(tableModel));

        postaviStilZaTabelu(nastavniciTable);
        JScrollPane scrollPane = new JScrollPane(nastavniciTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(TAMNO_ZUTA_BOJA, 2));

        return scrollPane;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        panel.setOpaque(false);
        JButton dodajBtn = new JButton("➕ Dodaj Nastavnika");
        JButton izmijeniBtn = new JButton("✏️ Izmijeni Nastavnika");
        JButton obrisiBtn = new JButton("🗑 Obriši Nastavnika");

        postaviStilZaGumb(dodajBtn);
        postaviStilZaGumb(izmijeniBtn);
        postaviStilZaGumb(obrisiBtn);

        dodajBtn.addActionListener(e -> prikaziDialogZaNastavnika(null));
        izmijeniBtn.addActionListener(e -> {
            int selectedRow = nastavniciTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = nastavniciTable.convertRowIndexToModel(selectedRow);
                Integer id = (Integer) tableModel.getValueAt(modelRow, 0);
                Nastavnik nastavnik = service.getNastavnikById(id);
                prikaziDialogZaNastavnika(nastavnik);
            } else {
                JOptionPane.showMessageDialog(this, "Molimo Vas, prvo odaberite nastavnika iz tabele.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        obrisiBtn.addActionListener(e -> {
            int selectedRow = nastavniciTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Molimo Vas, prvo odaberite nastavnika iz tabele.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int modelRow = nastavniciTable.convertRowIndexToModel(selectedRow);
            Integer nastavnikId = (Integer) tableModel.getValueAt(modelRow, 0);
            String imeIPrezime = tableModel.getValueAt(modelRow, 1) + " " + tableModel.getValueAt(modelRow, 2);

            int potvrda = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati nastavnika:\n" + imeIPrezime + "?", "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (potvrda == JOptionPane.YES_OPTION) {
                try {
                    service.obrisiNastavnika(nastavnikId);
                    refreshTable();
                } catch (RuntimeException ex) {
                    JOptionPane.showMessageDialog(this, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        panel.add(dodajBtn);
        panel.add(izmijeniBtn);
        panel.add(obrisiBtn);
        return panel;
    }

    private void prikaziDialogZaNastavnika(Nastavnik postojeciNastavnik) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), postojeciNastavnik == null ? "Dodaj Novog Nastavnika" : "Izmijeni Podatke", true);
        dialog.setSize(400, 350);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.getContentPane().setBackground(POZADINA_BOJA);

        JPanel form = new JPanel(new MigLayout("wrap 2, gapy 10", "[][grow,fill]"));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField imeField = new JTextField(postojeciNastavnik != null ? postojeciNastavnik.getIme() : "");
        JTextField prezimeField = new JTextField(postojeciNastavnik != null ? postojeciNastavnik.getPrezime() : "");
        JTextField zvanjeField = new JTextField(postojeciNastavnik != null ? postojeciNastavnik.getZvanje() : "");
        JComboBox<Usmjerenje> odsjekBox = new JComboBox<>();
        service.getSvaUsmjerenja().forEach(odsjekBox::addItem);
        JTextField usernameField = new JTextField(postojeciNastavnik != null ? postojeciNastavnik.getUsername() : "");

        if (postojeciNastavnik != null) {
            odsjekBox.setSelectedItem(service.getUsmjerenjeByNaziv(postojeciNastavnik.getOdsjek()));
        }

        form.add(new JLabel("Ime:")); form.add(imeField);
        form.add(new JLabel("Prezime:")); form.add(prezimeField);
        form.add(new JLabel("Zvanje:")); form.add(zvanjeField);
        form.add(new JLabel("Odsjek/Usmjerenje:")); form.add(odsjekBox);
        form.add(new JLabel("Korisničko ime:")); form.add(usernameField);

        form.add(new JLabel("Napomena: Polja Ime, Prezime, Zvanje i Korisničko ime su obavezna!"), "span 2");

        JButton sacuvajBtn = new JButton("Sačuvaj");
        postaviStilZaGumb(sacuvajBtn);
        sacuvajBtn.addActionListener(e -> {
            try {
                Usmjerenje odabranoUsmjerenje = (Usmjerenje) odsjekBox.getSelectedItem();
                if (odabranoUsmjerenje == null) {
                    JOptionPane.showMessageDialog(dialog, "Morate odabrati odsjek/usmjerenje.", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                NastavnikDTO dto = new NastavnikDTO();
                dto.setIme(imeField.getText().trim());
                dto.setPrezime(prezimeField.getText().trim());
                dto.setZvanje(zvanjeField.getText().trim());
                dto.setOdsjek(odabranoUsmjerenje.getNaziv());
                dto.setUsername(usernameField.getText().trim());

                if (dto.getIme().isEmpty() || dto.getPrezime().isEmpty() || dto.getZvanje().isEmpty() || dto.getUsername().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Sva polja su obavezna!", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (postojeciNastavnik == null) {
                    controller.dodajNastavnika(dto);
                    JOptionPane.showMessageDialog(
                            this,
                            "Nastavnik '" + dto.getIme() + " " + dto.getPrezime() + "' uspješno dodan.",
                            "Uspjeh",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    dto.setId(postojeciNastavnik.getId());
                    controller.azurirajNastavnika(dto);
                    JOptionPane.showMessageDialog(
                            this,
                            "Nastavnik uspješno izmijenjen.",
                            "Uspjeh",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }

                ucitajUsmjerenjaUFilter();
                refreshTable();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(sacuvajBtn, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void ucitajUsmjerenjaUFilter() {
        Object trenutnaSelekcija = odsjekFilterBox.getSelectedItem();
        odsjekFilterBox.removeAllItems();
        odsjekFilterBox.addItem(null);
        service.getSvaUsmjerenja().forEach(odsjekFilterBox::addItem);
        odsjekFilterBox.setSelectedItem(trenutnaSelekcija);
    }

    private void refreshTable() {
        Usmjerenje filterUsmjerenje = (Usmjerenje) odsjekFilterBox.getSelectedItem();
        tableModel.setRowCount(0);
        List<Nastavnik> nastavnici = service.getSviNastavnici();

        for (Nastavnik n : nastavnici) {
            if (filterUsmjerenje == null || Objects.equals(n.getOdsjek(), filterUsmjerenje.getNaziv())) {
                tableModel.addRow(new Object[]{n.getId(), n.getIme(), n.getPrezime(), n.getZvanje(), n.getOdsjek(), n.getUsername()});
            }
        }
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
        header.setBackground(TAMNO_ZUTA_BOJA);
        header.setForeground(Color.BLACK);
        header.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));

        table.setSelectionBackground(ZUTA_BOJA);
        table.setSelectionForeground(TAMNI_TEKST);
    }

    private void postaviStilZaGumb(JButton button) {
        button.setBackground(ZUTA_BOJA);
        button.setForeground(TAMNI_TEKST);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(TAMNO_ZUTA_BOJA, 1));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
    }
}