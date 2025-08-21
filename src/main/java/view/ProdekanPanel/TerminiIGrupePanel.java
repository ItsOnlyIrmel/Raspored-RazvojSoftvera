package view.ProdekanPanel;

import controller.GrupaController;
import dto.GrupaDTO;
import mapper.GrupaMapper;
import model.*;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class TerminiIGrupePanel extends JPanel {
    private final ProdekanService service;
    private final GrupaController grupaController;
    private final JComboBox<Semestar> semestarComboBox = new JComboBox<>();
    private final JComboBox<TipGrupe> tipGrupeComboBox = new JComboBox<>(TipGrupe.values());
    private final JTextField oznakaGrupeField = new JTextField(10);
    private final JButton dodajGrupuBtn = new JButton("✅ Dodaj grupu");
    private final JButton obrisiGrupuBtn = new JButton("🗑 Obriši selektovanu grupu");

    private final DefaultListModel<Grupa> grupeModel = new DefaultListModel<>();
    private final JList<Grupa> grupeList = new JList<>(grupeModel);

    public TerminiIGrupePanel(GrupaController grupaController) {

        this.grupaController = grupaController;
        this.service = new ProdekanService();
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Gornji panel za unos
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "📚 Kreiranje grupa za predmete", TitledBorder.LEFT, TitledBorder.TOP));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Predmet
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Tip Grupe:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(tipGrupeComboBox, gbc);

        // Semestar
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Oznaka grupe:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(oznakaGrupeField, gbc);

        // Tip grupe
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Semestar:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(semestarComboBox, gbc);


        // Dugmad
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        dodajGrupuBtn.setPreferredSize(new Dimension(150, 30));
        obrisiGrupuBtn.setPreferredSize(new Dimension(180, 30));
        btnPanel.add(dodajGrupuBtn);
        btnPanel.add(obrisiGrupuBtn);
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Donji panel za prikaz grupa
        JPanel grupePanel = new JPanel(new BorderLayout());
        grupePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "📋 Postojeće grupe za izabrani predmet i semestar"));

        grupeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(grupeList);
        scrollPane.setPreferredSize(new Dimension(400, 180));
        grupePanel.add(scrollPane, BorderLayout.CENTER);

        add(grupePanel, BorderLayout.CENTER);

        ucitajSemestre();


        // Osvježavanje grupa kada se promijeni predmet ili semestar
        ucitajGrupe();
        semestarComboBox.addActionListener(e -> ucitajGrupe());

        // Dodaj grupu
        dodajGrupuBtn.addActionListener(e -> dodajGrupu());

        // Obriši grupu
        obrisiGrupuBtn.addActionListener(e -> obrisiGrupu());
    }


    private void ucitajSemestre() {
        semestarComboBox.removeAllItems();
        List<Semestar> semestri = grupaController.getSviSemestri();
        for (Semestar s : semestri) {
            semestarComboBox.addItem(s);
        }
    }


    private void ucitajGrupe() {
        grupeModel.clear();

        List<Grupa> grupe = grupaController.getSveGrupe();

        for (Grupa g : grupe) {
            grupeModel.addElement(g);
        }
    }

    private void dodajGrupu() {
        Semestar semestar = (Semestar) semestarComboBox.getSelectedItem();

        TipGrupe tip = (TipGrupe) tipGrupeComboBox.getSelectedItem();
        String oznaka = oznakaGrupeField.getText().trim();
        assert semestar != null;
        List<Grupa> testne = service.getGrupeZaOznakuITipISemestar(oznaka, tip, semestar.getId());

        if (tip == null || oznaka.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Popunite sva polja.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!testne.isEmpty()){
            JOptionPane.showMessageDialog(this, "Takva grupa vec postoji.", "Greska", JOptionPane.ERROR_MESSAGE);
            return;
        }
        GrupaDTO dto = new GrupaDTO();
        dto.setSemestar(semestar);
        dto.setTip(tip);
        dto.setOznaka(oznaka);

        try {
            grupaController.dodajGrupu(dto);
            JOptionPane.showMessageDialog(this, "Grupa uspješno dodana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            oznakaGrupeField.setText("");
            ucitajGrupe();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Greška prilikom dodavanja grupe: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void obrisiGrupu() {
        Grupa selektovana = grupeList.getSelectedValue();
        if (selektovana == null) {
            JOptionPane.showMessageDialog(this, "Odaberite grupu za brisanje.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int potvrda = JOptionPane.showConfirmDialog(this,
                "Da li ste sigurni da želite obrisati grupu: " + selektovana + "?",
                "Potvrda brisanja",
                JOptionPane.YES_NO_OPTION);
        GrupaDTO dto = GrupaMapper.toDTO(selektovana);
        if (potvrda == JOptionPane.YES_OPTION) {
            try {
                grupaController.obrisiGrupu(dto.getId());
                ucitajGrupe();
                JOptionPane.showMessageDialog(this, "Grupa obrisana.", "Informacija", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Brisanje nije moguće: " + ex.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        ucitajSemestre();
        ucitajGrupe(); // osvježi grupe za trenutno selektovane predmet i semestar
    }
    
}
