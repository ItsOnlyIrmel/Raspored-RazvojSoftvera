package view.ProdekanPanel;

import controller.NastavnikController;
import dto.NastavnikDTO;
import model.Nastavnik;
import model.Usmjerenje;
import net.miginfocom.swing.MigLayout;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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

    public UpravljanjeNastavnicimaPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.controller = parentPanel.getNastavnikController();
        this.service = parentPanel.getService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new HeaderPanel(parentPanel), BorderLayout.NORTH);

        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.add(createFilterPanel(), BorderLayout.NORTH);
        mainContentPanel.add(createTablePanel(), BorderLayout.CENTER);
        mainContentPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        add(mainContentPanel, BorderLayout.CENTER);

        ucitajUsmjerenjaUFilter();
        refreshTable();
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Filtriraj po usmjerenju:"));
        odsjekFilterBox = new JComboBox<>();
        odsjekFilterBox.setPreferredSize(new Dimension(250, 25));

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
            public boolean isCellEditable(int row, int column) { return false; }
        };
        nastavniciTable = new JTable(tableModel);
        nastavniciTable.removeColumn(nastavniciTable.getColumnModel().getColumn(0));
        nastavniciTable.setRowSorter(new TableRowSorter<>(tableModel));
        return new JScrollPane(nastavniciTable);
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton dodajBtn = new JButton("➕ Dodaj Nastavnika");
        JButton izmijeniBtn = new JButton("✏️ Izmijeni Nastavnika");
        JButton obrisiBtn = new JButton("🗑 Obriši Nastavnika");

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
        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        JTextField imeField = new JTextField();
        JTextField prezimeField = new JTextField();
        JTextField zvanjeField = new JTextField();
        JComboBox<Usmjerenje> odsjekBox = new JComboBox<>();
        service.getSvaUsmjerenja().forEach(odsjekBox::addItem);
        JTextField usernameField = new JTextField();

        form.add(new JLabel("Ime:")); form.add(imeField);
        form.add(new JLabel("Prezime:")); form.add(prezimeField);
        form.add(new JLabel("Zvanje:")); form.add(zvanjeField);
        form.add(new JLabel("Odsjek/Usmjerenje:")); form.add(odsjekBox);
        form.add(new JLabel("Korisničko ime:")); form.add(usernameField);

        if (postojeciNastavnik != null) {
            imeField.setText(postojeciNastavnik.getIme());
            prezimeField.setText(postojeciNastavnik.getPrezime());
            zvanjeField.setText(postojeciNastavnik.getZvanje());
            odsjekBox.setSelectedItem(service.getUsmjerenjeByNaziv(postojeciNastavnik.getOdsjek()));
            usernameField.setText(postojeciNastavnik.getUsername());
        }

        JButton sacuvajBtn = new JButton("Sačuvaj");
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

                if (postojeciNastavnik == null) {
                    controller.dodajNastavnika(dto);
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
}