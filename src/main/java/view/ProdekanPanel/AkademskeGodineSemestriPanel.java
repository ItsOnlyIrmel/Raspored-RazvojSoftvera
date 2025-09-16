package view.ProdekanPanel;

import controller.SemestarController;
import dto.SemestarDTO;
import mapper.SemestarMapper;
import service.ProdekanService;
import model.Semestar;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.TitledBorder;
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

    private static final Color POZADINA_BOJA = new Color(245, 240, 255);
    private static final Color SVJETLO_LJUBICASTA = new Color(221, 160, 221);
    private static final Color TAMNA_LJUBICASTA = new Color(75, 0, 130);
    private static final Color BORDER_BOJA = new Color(186, 85, 211);
    private static final Color SVJETLI_TEKST = Color.WHITE;

    public AkademskeGodineSemestriPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.service = parentPanel.getService();
        this.semestarController = parentPanel.getSemestarController();

        setLayout(new BorderLayout(10, 10));
        setBackground(POZADINA_BOJA);



        JPanel mainContentPanel = new JPanel(new MigLayout("wrap 2, fill", "[grow, fill][grow, fill]"));
        mainContentPanel.setOpaque(false);

        listaModel = new DefaultListModel<>();
        listaSemestara = new JList<>(listaModel);
        listaSemestara.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        postaviStilZaListu(listaSemestara);

        JScrollPane listaScroll = new JScrollPane(listaSemestara);
        listaScroll.setOpaque(false);
        listaScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNA_LJUBICASTA),
                "Semestri i akademske godine",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), TAMNA_LJUBICASTA
        ));
        mainContentPanel.add(listaScroll, "grow");

        JPanel formPanel = new JPanel(new MigLayout("wrap 2, fill", "[][grow, fill]", "[]10[]"));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(TAMNA_LJUBICASTA),
                "Upravljanje semestrima",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 16), TAMNA_LJUBICASTA
        ));

        JLabel akademskaGodinaLabel = new JLabel("Akademska godina:");
        akademskaGodinaLabel.setForeground(TAMNA_LJUBICASTA);
        akademskaGodinaField = new JTextField();
        postaviStilZaTekstualnoPolje(akademskaGodinaField);

        JLabel semestarLabel = new JLabel("Semestar:");
        semestarLabel.setForeground(TAMNA_LJUBICASTA);
        semestarComboBox = new JComboBox<>(new String[]{"Zimski", "Ljetni"});
        postaviStilZaComboBox(semestarComboBox);

        formPanel.add(akademskaGodinaLabel);
        formPanel.add(akademskaGodinaField);
        formPanel.add(semestarLabel);
        formPanel.add(semestarComboBox);

        dodajButton = new JButton("Dodaj semestar");
        obrisiButton = new JButton("Obriši selektovani semestar");
        postaviStilZaGumb(dodajButton);
        postaviStilZaGumb(obrisiButton);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(dodajButton);
        buttonPanel.add(obrisiButton);

        formPanel.add(buttonPanel, "span 2, gaptop 15, align center");

        mainContentPanel.add(formPanel, "grow, pushy");
        add(mainContentPanel, BorderLayout.CENTER);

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

                if (tip == null || tip.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Odaberite tip semestra.", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }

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
        List<Semestar> semestri = semestarController.getSviSemestri();
        for (Semestar s : semestri) {
            listaModel.addElement(s);
        }
    }

    public void refresh() {
        refreshSemestriLista();
    }

    private void postaviStilZaListu(JList<Semestar> list) {
        list.setBackground(POZADINA_BOJA);
        list.setForeground(TAMNA_LJUBICASTA);
        list.setFont(new Font("SansSerif", Font.PLAIN, 16));
        list.setFixedCellHeight(30);
        list.setSelectionBackground(SVJETLO_LJUBICASTA);
        list.setSelectionForeground(TAMNA_LJUBICASTA);
        list.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));
    }

    private void postaviStilZaGumb(JButton button) {
        button.setBackground(SVJETLO_LJUBICASTA);
        button.setForeground(TAMNA_LJUBICASTA);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(TAMNA_LJUBICASTA, 1));
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
    }

    private void postaviStilZaTekstualnoPolje(JTextField textField) {
        textField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));
        textField.setBackground(Color.WHITE);
        textField.setForeground(TAMNA_LJUBICASTA);
    }

    private void postaviStilZaComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER_BOJA));
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TAMNA_LJUBICASTA);
    }
}