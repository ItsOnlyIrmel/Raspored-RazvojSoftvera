package view.ProdekanPanel;

import controller.GrupaController;
import dto.GrupaDTO;
import dto.UsmjerenjeDTO;
import model.*;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TerminiIGrupePanel extends JPanel {
    private final ProdekanPanel parentPanel;
    private final ProdekanService service;
    private final GrupaController grupaController;

    private JComboBox<Predmet> predmetFilterComboBox;
    private JComboBox<Semestar> semestarFilterComboBox;
    private JComboBox<Usmjerenje> usmjerenjeFilterComboBox;
    private JTable grupeTable;
    private DefaultTableModel grupeTableModel;

    public TerminiIGrupePanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.grupaController = parentPanel.getGrupaController();
        this.service = parentPanel.getService();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.add(createFilterPanel(), BorderLayout.NORTH);
        mainContentPanel.add(createTablePanel(), BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Nazad na Meni");
        backButton.addActionListener(e -> parentPanel.showPanel(new MainMenuPanel(parentPanel)));

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.add(backButton);
        add(buttonWrapper, BorderLayout.SOUTH);

        ucitajPredmete();
        ucitajFiltere();
        azurirajFilterPredmeta();
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(new TitledBorder("Odabir Konteksta"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        predmetFilterComboBox = new JComboBox<>();
        predmetFilterComboBox.setPreferredSize(new Dimension(300, 25));
        semestarFilterComboBox = new JComboBox<>();
        usmjerenjeFilterComboBox = new JComboBox<>();

        semestarFilterComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Svi Semestri --");
                }
                return this;
            }
        });

        usmjerenjeFilterComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Sva Usmjerenja --");
                }
                return this;
            }
        });

        predmetFilterComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Odaberi Predmet --");
                }
                return this;
            }
        });

        panel.setLayout(new GridBagLayout());
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panel.add(new JLabel("Semestar:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(semestarFilterComboBox, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        panel.add(new JLabel("Usmjerenje:"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        panel.add(usmjerenjeFilterComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panel.add(new JLabel("Predmet:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        panel.add(predmetFilterComboBox, gbc);

        semestarFilterComboBox.addActionListener(e -> azurirajFilterPredmeta());
        usmjerenjeFilterComboBox.addActionListener(e -> azurirajFilterPredmeta());
        predmetFilterComboBox.addActionListener(e -> refreshGrupeTable());

        return panel;
    }

    private void ucitajFiltere() {
        semestarFilterComboBox.removeAllItems();
        semestarFilterComboBox.addItem(null);
        service.getSviSemestri().stream()
                .sorted(Comparator.comparing(Semestar::getBroj))
                .forEach(semestarFilterComboBox::addItem);

        usmjerenjeFilterComboBox.removeAllItems();
        usmjerenjeFilterComboBox.addItem(null);
        service.getSvaUsmjerenja().forEach(usmjerenjeFilterComboBox::addItem);
    }

    private void azurirajFilterPredmeta() {
        Semestar semestar = (Semestar) semestarFilterComboBox.getSelectedItem();
        Usmjerenje usmjerenje = (Usmjerenje) usmjerenjeFilterComboBox.getSelectedItem();

        Integer semestarId = (semestar != null) ? semestar.getId() : null;
        Integer usmjerenjeId = (usmjerenje != null) ? usmjerenje.getId() : null;

        List<Predmet> filtriraniPredmeti = service.findPredmetiFilter(usmjerenjeId, semestarId);

        predmetFilterComboBox.removeAllItems();
        predmetFilterComboBox.addItem(null);
        filtriraniPredmeti.stream()
                .sorted(Comparator.comparing(Predmet::getNaziv))
                .forEach(predmetFilterComboBox::addItem);

        refreshGrupeTable();
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        grupeTableModel = new DefaultTableModel(
                new Object[]{"ID", "Oznaka", "Tip Grupe", "Nastavnik", "Broj Studenata"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        grupeTable = new JTable(grupeTableModel);

        grupeTable.setAutoCreateRowSorter(true);

        grupeTable.getColumnModel().getColumn(0).setMinWidth(0);
        grupeTable.getColumnModel().getColumn(0).setMaxWidth(0);
        grupeTable.getColumnModel().getColumn(0).setWidth(0);

        JButton dodajBtn = new JButton("➕ Dodaj Grupu");
        dodajBtn.addActionListener(e -> prikaziDialogZaGrupu(null));

        JButton izmijeniBtn = new JButton("✏️ Izmijeni Grupu");
        izmijeniBtn.addActionListener(e -> {
            int selectedRow = grupeTable.getSelectedRow();
            if (selectedRow != -1) {
                int modelRow = grupeTable.convertRowIndexToModel(selectedRow);
                Integer grupaId = (Integer) grupeTableModel.getValueAt(modelRow, 0);
                Grupa grupaZaIzmjenu = service.getPotpunaGrupaZaIzmjenu(grupaId);
                prikaziDialogZaGrupu(grupaZaIzmjenu);
            } else {
                JOptionPane.showMessageDialog(this, "Prvo odaberite grupu iz tabele.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton obrisiBtn = new JButton("🗑️ Obriši Grupu");
        obrisiBtn.addActionListener(e -> obrisiGrupu());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(dodajBtn);
        buttonPanel.add(izmijeniBtn);
        buttonPanel.add(obrisiBtn);

        panel.add(new JScrollPane(grupeTable), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }


    private void ucitajPredmete() {
        predmetFilterComboBox.removeAllItems();
        service.getAllPredmeti().stream()
                .sorted(Comparator.comparing(Predmet::getNaziv))
                .forEach(predmetFilterComboBox::addItem);

        refreshGrupeTable();
    }

    public void refreshGrupeTable() {
        Predmet odabraniPredmet = (Predmet) predmetFilterComboBox.getSelectedItem();
        grupeTableModel.setRowCount(0);
        if (odabraniPredmet == null) return;

        List<Grupa> filtriraneGrupe = service.getSveGrupe().stream()
                .filter(grupa -> odabraniPredmet.equals(grupa.getPredmet()))
                .collect(Collectors.toList());

        for (Grupa g : filtriraneGrupe) {
            grupeTableModel.addRow(new Object[]{
                    g.getId(),
                    g.getOznaka(),
                    g.getTip(),
                    g.getNastavnik(),
                    g.getBrojStudenata()
            });
        }
    }

    private void prikaziDialogZaGrupu(Grupa postojecaGrupa) {
        final Predmet predmetZaDialog;

        if (postojecaGrupa != null) {
            predmetZaDialog = postojecaGrupa.getPredmet();
        } else {
            Object selectedItem = predmetFilterComboBox.getSelectedItem();
            if (!(selectedItem instanceof Predmet)) {
                JOptionPane.showMessageDialog(this, "Da biste dodali novu grupu, morate odabrati konkretan predmet iz liste.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            predmetZaDialog = (Predmet) selectedItem;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;
        String title = (postojecaGrupa == null) ? "Dodaj Novu Grupu" : "Izmijeni Grupu";

        if (owner instanceof Frame) {
            dialog = new JDialog((Frame) owner, title, true);
        } else {
            dialog = new JDialog((Dialog) owner, title, true);
        }        dialog.setSize(400, 300);
        dialog.setLayout(new BorderLayout(10,10));

        JComboBox<Nastavnik> nastavnikBox = new JComboBox<>();
        List<Nastavnik> timNastavnika = new ArrayList<>(predmetZaDialog.getNastavnici());
        timNastavnika.sort(Comparator.comparing(Nastavnik::toString));
        timNastavnika.forEach(nastavnikBox::addItem);

        JComboBox<TipGrupe> tipBox = new JComboBox<>(TipGrupe.values());
        JTextField oznakaField = new JTextField();
        JSpinner studentSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 500, 1));

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        form.add(new JLabel("Nastavnik:"));
        form.add(nastavnikBox);
        form.add(new JLabel("Tip grupe:"));
        form.add(tipBox);
        form.add(new JLabel("Oznaka:"));
        form.add(oznakaField);
        form.add(new JLabel("Broj studenata:"));
        form.add(studentSpinner);

        if (postojecaGrupa != null) {
            nastavnikBox.setSelectedItem(postojecaGrupa.getNastavnik());
            tipBox.setSelectedItem(postojecaGrupa.getTip());
            oznakaField.setText(postojecaGrupa.getOznaka());
            studentSpinner.setValue(postojecaGrupa.getBrojStudenata());
        }

        JButton sacuvajBtn = new JButton("Sačuvaj");
        sacuvajBtn.addActionListener(e -> {
            try {
                GrupaDTO dto = new GrupaDTO();
                dto.setPredmet(predmetZaDialog);
                dto.setNastavnik((Nastavnik) nastavnikBox.getSelectedItem());
                dto.setTip((TipGrupe) tipBox.getSelectedItem());
                dto.setOznaka(oznakaField.getText().trim());
                dto.setBrojStudenata((Integer) studentSpinner.getValue());
                dto.setSemestar(predmetZaDialog.getSemestar());
                if (postojecaGrupa == null) {
                    grupaController.dodajGrupu(dto);
                    JOptionPane.showMessageDialog(dialog, "Grupa je uspješno dodana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    dto.setId(postojecaGrupa.getId());
                    grupaController.izmijeniGrupu(dto);
                    JOptionPane.showMessageDialog(dialog, "Grupa je uspješno izmijenjena.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                }
                refreshGrupeTable();
                parentPanel.osvjeziPrikazRasporeda();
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

    private void obrisiGrupu() {
        int selectedRow = grupeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite grupu iz tabele.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = grupeTable.convertRowIndexToModel(selectedRow);
        Integer grupaId = (Integer) grupeTableModel.getValueAt(modelRow, 0);
        String oznaka = (String) grupeTableModel.getValueAt(modelRow, 1);

        int potvrda = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati grupu '" + oznaka + "'?", "Potvrda", JOptionPane.YES_NO_OPTION);
        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                grupaController.obrisiGrupu(grupaId);
                refreshGrupeTable();
                parentPanel.osvjeziPrikazRasporeda();
                JOptionPane.showMessageDialog(this, "Grupa '" + oznaka + "' je uspješno obrisana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

}