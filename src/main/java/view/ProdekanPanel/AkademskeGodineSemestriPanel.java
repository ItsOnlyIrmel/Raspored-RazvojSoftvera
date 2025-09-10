package view.ProdekanPanel;

import controller.SemestarController;
import dto.SemestarDTO;
import mapper.SemestarMapper;
import service.ProdekanService;
import model.Semestar;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AkademskeGodineSemestriPanel extends JPanel {
    private ProdekanService service;
    private ProdekanPanel parentPanel;
    private SemestarController semestarController;

    private DefaultListModel<Semestar> listaModel;
    private JList<Semestar> listaSemestara;

    private JTextField akademskaGodinaField;
    private JComboBox<String> semestarComboBox;
    private JButton dodajButton;
    private JButton obrisiButton;

    public AkademskeGodineSemestriPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.service = parentPanel.getService();
        this.semestarController = parentPanel.getSemestarController();

        setLayout(new BorderLayout(10, 10));

        JPanel mainContentPanel = new JPanel(new GridLayout(1, 2, 10, 10));

        // Lijevi panel (lista semestara)
        listaModel = new DefaultListModel<>();
        listaSemestara = new JList<>(listaModel);
        listaSemestara.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listaScroll = new JScrollPane(listaSemestara);
        listaScroll.setBorder(BorderFactory.createTitledBorder("Semestri i akademske godine"));
        mainContentPanel.add(listaScroll);

        // Desni panel (formular)
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Upravljanje semestrima"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Akademska godina:"), gbc);

        akademskaGodinaField = new JTextField();
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(akademskaGodinaField, gbc);

        gbc.weightx = 0;
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Semestar:"), gbc);

        semestarComboBox = new JComboBox<>(new String[]{"Zimski", "Ljetni"});
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(semestarComboBox, gbc);

        dodajButton = new JButton("Dodaj semestar");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        formPanel.add(dodajButton, gbc);

        obrisiButton = new JButton("Obriši selektovani semestar");
        gbc.gridy = 3;
        formPanel.add(obrisiButton, gbc);

        mainContentPanel.add(formPanel);

        add(mainContentPanel, BorderLayout.CENTER);

        JButton backButton = new JButton("Nazad na Meni");
        backButton.addActionListener(e -> parentPanel.showPanel(new MainMenuPanel(parentPanel)));

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.add(backButton);
        add(buttonWrapper, BorderLayout.SOUTH);

        refreshSemestriLista();

        dodajButton.addActionListener(e -> {
            try {
                String godinaText = akademskaGodinaField.getText().trim();
                if (godinaText.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Unesite godinu.", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Integer godina = Integer.valueOf(godinaText);
                String tip = (String) semestarComboBox.getSelectedItem();

                Semestar noviSemestar = new Semestar();
                noviSemestar.setNaziv(tip);
                noviSemestar.setAkademskaGodina(godina);

                int brojSemestra = (godina - 1) * 2 + (tip.equalsIgnoreCase("Zimski") ? 1 : 2);
                noviSemestar.setBroj(brojSemestra);

                SemestarDTO dto = SemestarMapper.toDTO(noviSemestar);
                semestarController.dodajSemestar(dto);
                akademskaGodinaField.setText("");
                semestarComboBox.setSelectedIndex(0);
                refreshSemestriLista();
                JOptionPane.showMessageDialog(this, "Semestar je uspješno dodan.");
                // Osvježi glavni prikaz
                parentPanel.osvjeziPrikazRasporeda();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Godina mora biti broj.", "Greška", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška prilikom dodavanja: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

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
                    JOptionPane.showMessageDialog(this, "Semestar uspješno obrisan.");
                    // Osvježi glavni prikaz
                    parentPanel.osvjeziPrikazRasporeda();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Greška prilikom brisanja: " + ex.getMessage(),
                            "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    private void refreshSemestriLista() {
        listaModel.clear();
        // Vaša metoda je u SemestarController, pa je treba pozvati preko kontrolera
        List<Semestar> semestri = semestarController.getSviSemestri();
        for (Semestar s : semestri) {
            listaModel.addElement(s);
        }
    }

    public void refresh() {
        refreshSemestriLista();
    }
}