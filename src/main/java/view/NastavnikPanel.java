package view;

import controller.RezervacijaController;
import dto.RezervacijaDTO;
import jakarta.persistence.EntityManager;
import model.Nastavnik;
import model.Sala;
import service.NastavnikService;
import util.JPAUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class NastavnikPanel extends JFrame {

    private final Nastavnik nastavnik;
    private final NastavnikService service;
    private final RezervacijaController controller;

    private JComboBox<Sala> cmbSale;
    private DefaultListModel<RezervacijaDTO> listModel;
    private JList<RezervacijaDTO> listaRezervacija;

    public NastavnikPanel(Nastavnik nastavnik) {
        this.nastavnik = nastavnik;

        EntityManager em = JPAUtil.getEntityManager();
        this.service = new NastavnikService(em, nastavnik);
        this.controller = new RezervacijaController(service);

        setTitle("Nastavnik panel - " + nastavnik.getUsername());
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Rezervacije forma
        JPanel formaPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        JTextField txtDatum = new JTextField(); // format: yyyy-MM-dd
        JTextField txtPocetak = new JTextField(); // format: HH:mm
        JTextField txtKraj = new JTextField(); // format: HH:mm
        JTextField txtSvrha = new JTextField();
        cmbSale = new JComboBox<>();

        for (Sala s : service.getSveSale()) {
            cmbSale.addItem(s);
        }

        JButton btnDodaj = new JButton("Dodaj rezervaciju");

        btnDodaj.addActionListener(e -> {
            try {
                RezervacijaDTO dto = new RezervacijaDTO();
                dto.setDatum(LocalDate.parse(txtDatum.getText()));
                dto.setVrijemePocetka(LocalTime.parse(txtPocetak.getText()));
                dto.setVrijemeKraja(LocalTime.parse(txtKraj.getText()));
                dto.setSvrha(txtSvrha.getText());
                dto.setSalaId(((Sala) cmbSale.getSelectedItem()).getId());

                controller.dodajRezervaciju(dto);
                if (true) {
                    JOptionPane.showMessageDialog(this, "Rezervacija uspješno dodana!");
                    osvjeziListu();
                } else {
                    JOptionPane.showMessageDialog(this, "Rezervacija se preklapa s postojećom.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
            }
        });

        formaPanel.add(new JLabel("Datum (yyyy-MM-dd):")); formaPanel.add(txtDatum);
        formaPanel.add(new JLabel("Početak (HH:mm):")); formaPanel.add(txtPocetak);
        formaPanel.add(new JLabel("Kraj (HH:mm):")); formaPanel.add(txtKraj);
        formaPanel.add(new JLabel("Svrha:")); formaPanel.add(txtSvrha);
        formaPanel.add(new JLabel("Sala:")); formaPanel.add(cmbSale);
        formaPanel.add(new JLabel()); formaPanel.add(btnDodaj);

        // Lista rezervacija
        listModel = new DefaultListModel<>();
        listaRezervacija = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(listaRezervacija);

        // Dugmad za izmjenu i brisanje
        JButton btnObrisi = new JButton("Obriši rezervaciju");
        btnObrisi.addActionListener(e -> {
            RezervacijaDTO selektovana = listaRezervacija.getSelectedValue();
            if (selektovana != null) {
                controller.obrisiRezervaciju(selektovana.getId());
                    JOptionPane.showMessageDialog(this, "Rezervacija obrisana.");

            }
        });

        JButton btnIzmijeni = new JButton("Izmijeni rezervaciju");
        btnIzmijeni.addActionListener(e -> {
            RezervacijaDTO selektovana = listaRezervacija.getSelectedValue();
            if (selektovana != null) {
                try {
                    selektovana.setDatum(LocalDate.parse(txtDatum.getText()));
                    selektovana.setVrijemePocetka(LocalTime.parse(txtPocetak.getText()));
                    selektovana.setVrijemeKraja(LocalTime.parse(txtKraj.getText()));
                    selektovana.setSvrha(txtSvrha.getText());

                    controller.updateRezervacija(selektovana);
                        JOptionPane.showMessageDialog(this, "Rezervacija izmijenjena.");
                        osvjeziListu();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
                }
            }
        });

        JPanel dugmiciPanel = new JPanel();
        dugmiciPanel.add(btnObrisi);
        dugmiciPanel.add(btnIzmijeni);

        add(formaPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(dugmiciPanel, BorderLayout.SOUTH);

        osvjeziListu();
    }

    private void osvjeziListu() {
        List<RezervacijaDTO> lista = controller.getMojeRezervacije();
        listModel.clear();
        for (RezervacijaDTO r : lista) {
            listModel.addElement(r);
        }
    }
}
