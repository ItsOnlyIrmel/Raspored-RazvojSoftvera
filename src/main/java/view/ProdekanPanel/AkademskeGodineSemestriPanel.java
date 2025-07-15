package view.ProdekanPanel;

import controller.SemestarController;
import dto.SemestarDTO;
import jakarta.persistence.EntityManager;
import mapper.SemestarMapper;
import service.ProdekanService;
import model.Semestar;
import util.JPAUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AkademskeGodineSemestriPanel extends JPanel {
    private ProdekanService service;

    private DefaultListModel<Semestar> listaModel;
    private JList<Semestar> listaSemestara;

    private JTextField akademskaGodinaField;
    private JComboBox<String> semestarComboBox;
    private JButton dodajButton;
    private JButton obrisiButton;
    private SemestarController semestarController;
    public AkademskeGodineSemestriPanel(SemestarController semestarController) {
        this.service = new ProdekanService();
        this.semestarController = semestarController;

        setLayout(new BorderLayout(10, 10));

        // Lijevi dio - lista semestara
        listaModel = new DefaultListModel<>();
        listaSemestara = new JList<>(listaModel);
        listaSemestara.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listaScroll = new JScrollPane(listaSemestara);
        listaScroll.setPreferredSize(new Dimension(250, 400));
        add(listaScroll, BorderLayout.WEST);

        // Desni dio - forma za unos
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Akademska godina labela i polje
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Akademska godina:"), gbc);

        akademskaGodinaField = new JTextField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(akademskaGodinaField, gbc);

        // Semestar labela i combo box
        gbc.weightx = 0;
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Semestar:"), gbc);

        semestarComboBox = new JComboBox<>(new String[]{"Zimski", "Ljetni"});
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(semestarComboBox, gbc);

        // Dugme za dodavanje
        dodajButton = new JButton("Dodaj semestar");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(dodajButton, gbc);

        // Dugme za brisanje selektovanog
        obrisiButton = new JButton("Obriši selektovani semestar");
        gbc.gridy = 3;
        formPanel.add(obrisiButton, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Učitaj postojeće semestri u listu
        refreshSemestriLista();

        // Akcija za dodavanje
        dodajButton.addActionListener(e -> {
            String godina = akademskaGodinaField.getText().trim();
            String tip = (String) semestarComboBox.getSelectedItem();

            if (godina.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Unesite akademsku godinu.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Semestar noviSemestar = new Semestar();
            noviSemestar.setNaziv(tip);
            noviSemestar.setAkademskaGodina(godina);
            int broj = tip.equals("Zimski") ? 1 : 2;
            noviSemestar.setBroj(broj);

            // 🆕 Postavi broj semestra na osnovu tipa
            if ("Zimski".equalsIgnoreCase(tip)) {
                noviSemestar.setBroj(1);
            } else if ("Ljetni".equalsIgnoreCase(tip)) {
                noviSemestar.setBroj(2);
            }

            SemestarDTO dto = SemestarMapper.toDTO(noviSemestar);
            try {
                semestarController.dodajSemestar(dto);
                akademskaGodinaField.setText("");
                semestarComboBox.setSelectedIndex(0);
                refreshSemestriLista();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška prilikom dodavanja: " + ex.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });


        // Akcija za brisanje
        obrisiButton.addActionListener(e -> {
            Semestar selektovani = listaSemestara.getSelectedValue();
            if (selektovani == null) {
                JOptionPane.showMessageDialog(this, "Odaberite semestar za brisanje.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int potvrda = JOptionPane.showConfirmDialog(this,
                    "Da li ste sigurni da želite obrisati selektovani semestar?\n" + selektovani,
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION);

            if (potvrda == JOptionPane.YES_OPTION) {
                try {
                    SemestarDTO dto = SemestarMapper.toDTO(selektovani);
                    semestarController.obrisiSemestar(dto.getId());
                    refreshSemestriLista();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Greška prilikom brisanja: " + ex.getMessage(),
                            "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void refreshSemestriLista() {
        listaModel.clear();
        List<Semestar> semestri = service.getSviSemestri();
        for (Semestar s : semestri) {
            listaModel.addElement(s);
        }
    }

    public void refresh() {
        refreshSemestriLista();
    }

}
