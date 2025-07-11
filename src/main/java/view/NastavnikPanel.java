package view;

import jakarta.persistence.EntityManager;
import model.*;
import service.NastavnikService;
import util.JPAUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;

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
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initGUI();
        refreshLista();
        setVisible(true);
    }

    private void initGUI() {
        setLayout(new BorderLayout());

        JScrollPane scrollPane = new JScrollPane(lista);
        add(scrollPane, BorderLayout.CENTER);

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
                JOptionPane.showMessageDialog(this, "Konflikt sa rasporedom ili rezervacijama.");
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

        JButton btnIzvjestaj = new JButton("Mjesečni izvještaj");
        btnIzvjestaj.addActionListener(e -> {
            YearMonth ym = YearMonth.now();
            JSpinner godina = new JSpinner(new SpinnerNumberModel(ym.getYear(), 2020, 2030, 1));
            String[] mjeseci = java.util.Arrays.stream(java.time.Month.values())
                    .map(m -> m.name().substring(0, 1) + m.name().substring(1).toLowerCase())
                    .toArray(String[]::new);

            JComboBox<String> cmbMjeseci = new JComboBox<>(mjeseci);
            JPanel panel = new JPanel();
            panel.add(new JLabel("Godina:")); panel.add(godina);
            panel.add(new JLabel("Mjesec:")); panel.add(cmbMjeseci);

            int ok = JOptionPane.showConfirmDialog(this, panel, "Odaberi mjesec", JOptionPane.OK_CANCEL_OPTION);
            if (ok == JOptionPane.OK_OPTION) {
                int year = (int) godina.getValue();
                int month = cmbMjeseci.getSelectedIndex() + 1;
                LocalDate start = LocalDate.of(year, month, 1);
                LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

                List<Rezervacija> rezervacije = service.getMojeRezervacije().stream()
                        .filter(r -> !r.getDatum().isBefore(start) && !r.getDatum().isAfter(end))
                        .toList();
                List<Raspored> rasporedi = service.getMojRasporedZaPeriod(start, end);

                StringBuilder sb = new StringBuilder();
                sb.append("IZVJEŠTAJ O ODRŽANOJ NASTAVI/VJEŽBAMA\n");
                sb.append("za mjesec ").append(month).append(" - ak. ").append(year).append("/" + (year + 1)).append(" godine\n\n");
                sb.append("Nastavni predmet(i):\n\n");
                sb.append(String.format("%-15s %-30s %-40s\n", "Datum/Dan", "Predmet / Svrha", "Mjesto i vrijeme"));
                sb.append("=".repeat(90)).append("\n");

                for (Raspored r : rasporedi) {
                    sb.append(String.format("%-15s %-30s %-40s\n",
                            r.getDan(),
                            r.getPredmet().getNaziv(),
                            r.getSala().getNaziv() + " " + r.getVrijemePocetka() + "-" + r.getVrijemeKraja()
                    ));
                }
                for (Rezervacija r : rezervacije) {
                    sb.append(String.format("%-15s %-30s %-40s\n",
                            r.getDatum().toString(),
                            r.getSvrha(),
                            r.getSala().getNaziv() + " " + r.getVrijemePocetka() + "-" + r.getVrijemeKraja()
                    ));
                }

                JTextArea area = new JTextArea(sb.toString());
                area.setEditable(false);
                JScrollPane pane = new JScrollPane(area);
                pane.setPreferredSize(new Dimension(800, 400));
                JOptionPane.showMessageDialog(this, pane, "Mjesečni izvještaj", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JPanel buttons = new JPanel();
        buttons.add(btnDodaj);
        buttons.add(btnIzmijeni);
        buttons.add(btnObrisi);
        buttons.add(btnIzvjestaj);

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
