package view;

import jakarta.persistence.EntityManager;
import model.Nastavnik;
import model.Rezervacija;
import model.Sala;
import service.NastavnikService;
import util.JPAUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class NastavnikPanel extends JFrame {

    private final Nastavnik nastavnik;
    private final NastavnikService service;
    private final DefaultListModel<Rezervacija> model = new DefaultListModel<>();
    private final JList<Rezervacija> lista = new JList<>(model);

    public NastavnikPanel(Nastavnik nastavnik) {
        this.nastavnik = nastavnik;
        EntityManager em = JPAUtil.getEntityManager();
        this.service = new NastavnikService(em, nastavnik);
        setTitle("Nastavnik panel - " + nastavnik.getUsername());
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initGUI();
        refreshLista();
        setVisible(true);
    }

    private void initGUI() {
        setLayout(new BorderLayout());

        // Lista rezervacija
        JScrollPane scrollPane = new JScrollPane(lista);
        add(scrollPane, BorderLayout.CENTER);

        // Forma za unos
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        JTextField txtDatum = new JTextField("2025-07-10");
        JTextField txtPocetak = new JTextField("10:00");
        JTextField txtKraj = new JTextField("12:00");
        JTextField txtSvrha = new JTextField();
        JComboBox<Sala> cmbSale = new JComboBox<>(service.getSveSale().toArray(new Sala[0]));

        form.add(new JLabel("Datum (yyyy-MM-dd):")); form.add(txtDatum);
        form.add(new JLabel("Vrijeme početka (HH:mm):")); form.add(txtPocetak);
        form.add(new JLabel("Vrijeme kraja (HH:mm):")); form.add(txtKraj);
        form.add(new JLabel("Svrha:")); form.add(txtSvrha);
        form.add(new JLabel("Sala:")); form.add(cmbSale);

        JButton btnDodaj = new JButton("Dodaj rezervaciju");
        btnDodaj.addActionListener(e -> {
            LocalDate d = LocalDate.parse(txtDatum.getText().trim());
            LocalTime poc = LocalTime.parse(txtPocetak.getText().trim());
            LocalTime kraj = LocalTime.parse(txtKraj.getText().trim());
            Sala s = (Sala) cmbSale.getSelectedItem();
            String svrha = txtSvrha.getText().trim();

            boolean uspjeh = service.dodajRezervaciju(d, poc, kraj, svrha, s);
            if (uspjeh) {
                JOptionPane.showMessageDialog(this, "Rezervacija dodana.");
                refreshLista();
            } else {
                JOptionPane.showMessageDialog(this, "Konflikt: Sala zauzeta u tom terminu.");
            }
        });

        JButton btnObrisi = new JButton("Obriši selektovanu");
        btnObrisi.addActionListener(e -> {
            Rezervacija sel = lista.getSelectedValue();
            if (sel != null) {
                service.obrisiRezervaciju(sel.getId());
                refreshLista();
            }
        });

        JButton btnIzmijeni = new JButton("Izmijeni selektovanu");
        btnIzmijeni.addActionListener(e -> {
            Rezervacija sel = lista.getSelectedValue();
            if (sel != null) {
                LocalDate d = LocalDate.parse(txtDatum.getText().trim());
                LocalTime poc = LocalTime.parse(txtPocetak.getText().trim());
                LocalTime kraj = LocalTime.parse(txtKraj.getText().trim());
                String svrha = txtSvrha.getText().trim();
                service.izmijeniRezervaciju(sel.getId(), d, poc, kraj, svrha);
                refreshLista();
            }
        });

        JPanel buttons = new JPanel();
        buttons.add(btnDodaj);
        buttons.add(btnIzmijeni);
        buttons.add(btnObrisi);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        add(south, BorderLayout.SOUTH);
    }

    private void refreshLista() {
        model.clear();
        for (Rezervacija r : service.getMojeRezervacije()) {
            model.addElement(r);
        }
    }
}
