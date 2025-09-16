package view.ProdekanPanel;

import controller.GrupaController;
import dto.GrupaDTO;
import dto.UsmjerenjeDTO;
import model.*;
import service.ProdekanService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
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

    private static final Color POZADINA_BOJA = new Color(255, 240, 245); // Nježna roza
    private static final Color CRVENA_BOJA = new Color(255, 105, 97); // Crvena
    private static final Color BORDO_BOJA = new Color(139, 0, 0); // Bordo
    private static final Color BORDER_BOJA = new Color(220, 220, 220);
    private static final Color SVJETLI_TEKST = Color.WHITE;
    private static final Color TAMNI_TEKST = new Color(64, 0, 0);

    public TerminiIGrupePanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.grupaController = parentPanel.getGrupaController();
        this.service = parentPanel.getService();

        setLayout(new BorderLayout(10, 10));
        setBackground(POZADINA_BOJA);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.setOpaque(false);
        mainContentPanel.add(createFilterPanel(), BorderLayout.NORTH);
        mainContentPanel.add(createTablePanel(), BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);

        ucitajPredmete();
        ucitajFiltere();
        azurirajFilterPredmeta();
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap 4, insets 15", "[100,right][grow, fill][100,right][grow, fill]"));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDO_BOJA),
                "Odabir Konteksta",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), BORDO_BOJA
        ));

        predmetFilterComboBox = new JComboBox<>();
        semestarFilterComboBox = new JComboBox<>();
        usmjerenjeFilterComboBox = new JComboBox<>();

        postaviStilZaComboBox(predmetFilterComboBox);
        postaviStilZaComboBox(semestarFilterComboBox);
        postaviStilZaComboBox(usmjerenjeFilterComboBox);

        semestarFilterComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value == null) {
                    setText("-- Svi Semestri --");
                    setFont(new Font("SansSerif", Font.ITALIC, 14));
                } else {
                    setFont(new Font("SansSerif", Font.PLAIN, 14));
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
                    setFont(new Font("SansSerif", Font.ITALIC, 14));
                } else {
                    setFont(new Font("SansSerif", Font.PLAIN, 14));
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
                    setFont(new Font("SansSerif", Font.ITALIC, 14));
                } else {
                    setFont(new Font("SansSerif", Font.PLAIN, 14));
                }
                return this;
            }
        });

        JLabel semestarLabel = new JLabel("Semestar:");
        semestarLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        semestarLabel.setForeground(TAMNI_TEKST);
        JLabel usmjerenjeLabel = new JLabel("Usmjerenje:");
        usmjerenjeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        usmjerenjeLabel.setForeground(TAMNI_TEKST);
        JLabel predmetLabel = new JLabel("Predmet:");
        predmetLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        predmetLabel.setForeground(TAMNI_TEKST);

        panel.add(semestarLabel, "growx");
        panel.add(semestarFilterComboBox, "growx");
        panel.add(usmjerenjeLabel, "growx");
        panel.add(usmjerenjeFilterComboBox, "growx, wrap");
        panel.add(predmetLabel, "growx");
        panel.add(predmetFilterComboBox, "growx, span 3");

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
        panel.setOpaque(false);

        grupeTableModel = new DefaultTableModel(
                new Object[]{"ID", "Oznaka", "Tip Grupe", "Nastavnik", "Broj Studenata"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        grupeTable = new JTable(grupeTableModel);
        postaviStilZaTabelu(grupeTable);

        grupeTable.setAutoCreateRowSorter(true);

        grupeTable.getColumnModel().getColumn(0).setMinWidth(0);
        grupeTable.getColumnModel().getColumn(0).setMaxWidth(0);
        grupeTable.getColumnModel().getColumn(0).setWidth(0);

        JButton dodajBtn = new JButton("➕ Dodaj Grupu");
        JButton izmijeniBtn = new JButton("✏️ Izmijeni Grupu");
        JButton obrisiBtn = new JButton("🗑️ Obriši Grupu");

        postaviStilZaGumb(dodajBtn);
        postaviStilZaGumb(izmijeniBtn);
        postaviStilZaGumb(obrisiBtn);

        dodajBtn.addActionListener(e -> prikaziDialogZaGrupu(null));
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

        obrisiBtn.addActionListener(e -> obrisiGrupu());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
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
        }
        dialog.setSize(400, 350);
        dialog.setLayout(new BorderLayout(10,10));
        dialog.getContentPane().setBackground(POZADINA_BOJA);

        JComboBox<Nastavnik> nastavnikBox = new JComboBox<>();
        List<Nastavnik> timNastavnika = new ArrayList<>(predmetZaDialog.getNastavnici());
        timNastavnika.sort(Comparator.comparing(Nastavnik::toString));
        timNastavnika.forEach(nastavnikBox::addItem);
        postaviStilZaComboBox(nastavnikBox);

        JComboBox<TipGrupe> tipBox = new JComboBox<>(TipGrupe.values());
        postaviStilZaComboBox(tipBox);
        JTextField oznakaField = new JTextField();
        postaviStilZaTekstualnoPolje(oznakaField);
        JSpinner studentSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 500, 1));

        JPanel form = new JPanel(new MigLayout("wrap 2, gapy 10", "[][grow, fill]"));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDO_BOJA),
                title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), BORDO_BOJA
        ));

        JLabel nastavnikLabel = new JLabel("Nastavnik:");
        nastavnikLabel.setForeground(TAMNI_TEKST);
        nastavnikLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel tipLabel = new JLabel("Tip grupe:");
        tipLabel.setForeground(TAMNI_TEKST);
        tipLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel oznakaLabel = new JLabel("Oznaka:");
        oznakaLabel.setForeground(TAMNI_TEKST);
        oznakaLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel studentiLabel = new JLabel("Broj studenata:");
        studentiLabel.setForeground(TAMNI_TEKST);
        studentiLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        form.add(nastavnikLabel); form.add(nastavnikBox);
        form.add(tipLabel); form.add(tipBox);
        form.add(oznakaLabel); form.add(oznakaField);
        form.add(studentiLabel); form.add(studentSpinner);

        if (postojecaGrupa != null) {
            nastavnikBox.setSelectedItem(postojecaGrupa.getNastavnik());
            tipBox.setSelectedItem(postojecaGrupa.getTip());
            oznakaField.setText(postojecaGrupa.getOznaka());
            studentSpinner.setValue(postojecaGrupa.getBrojStudenata());
        }

        JButton sacuvajBtn = new JButton("Sačuvaj");
        postaviStilZaGumb(sacuvajBtn);
        sacuvajBtn.addActionListener(e -> {
            try {
                GrupaDTO dto = new GrupaDTO();
                dto.setPredmet(predmetZaDialog);
                dto.setNastavnik((Nastavnik) nastavnikBox.getSelectedItem());
                dto.setTip((TipGrupe) tipBox.getSelectedItem());
                dto.setOznaka(oznakaField.getText().trim());
                dto.setBrojStudenata((Integer) studentSpinner.getValue());
                dto.setSemestar(predmetZaDialog.getSemestar());

                if (dto.getNastavnik() == null || dto.getTip() == null || dto.getOznaka().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Sva polja su obavezna.", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }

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

    private void postaviStilZaTabelu(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setGridColor(BORDER_BOJA);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setBackground(CRVENA_BOJA);
        header.setForeground(SVJETLI_TEKST);
        header.setBorder(BorderFactory.createLineBorder(BORDO_BOJA));

        table.setSelectionBackground(new Color(255, 179, 179)); // Nježna roza za odabir
        table.setSelectionForeground(TAMNI_TEKST);
    }

    private void postaviStilZaGumb(JButton button) {
        button.setBackground(CRVENA_BOJA);
        button.setForeground(SVJETLI_TEKST);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(BORDO_BOJA, 1));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
    }

    private void postaviStilZaComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        comboBox.setBorder(BorderFactory.createLineBorder(BORDO_BOJA));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TAMNI_TEKST);
    }

    private void postaviStilZaTekstualnoPolje(JTextField textField) {
        textField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createLineBorder(BORDO_BOJA));
        textField.setBackground(Color.WHITE);
        textField.setForeground(TAMNI_TEKST);
    }
}