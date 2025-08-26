package view;
import model.Nastavnik;
import model.Sala;
import service.NastavnikService;
import dto.RezervacijaDTO;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class ReservationPanel extends JPanel {
    private Nastavnik nastavnik;
    private NastavnikService nastavnikService;
    private Runnable onReservationAdded;

    private JComboBox<String> salaComboBox;
    private JTextField datumField;
    private JTextField vrijemePocetkaField;
    private JTextField vrijemeKrajaField;
    private JTextArea svrhaTextArea;
    private JButton dodajRezervacijuBtn;

    public ReservationPanel(Nastavnik nastavnik, NastavnikService nastavnikService, Runnable onReservationAdded) {
        this.nastavnik = nastavnik;
        this.nastavnikService = nastavnikService;
        this.onReservationAdded = onReservationAdded;
        setupUI();
        loadSale();
    }

    private void setupUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Kreiraj Rezervaciju"));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        salaComboBox = new JComboBox<>();
        datumField = new JTextField(LocalDate.now().toString());
        vrijemePocetkaField = new JTextField("08:00");
        vrijemeKrajaField = new JTextField("10:00");
        svrhaTextArea = new JTextArea(3, 20);
        JScrollPane svrhaScrollPane = new JScrollPane(svrhaTextArea);

        formPanel.add(new JLabel("Sala:"));
        formPanel.add(salaComboBox);
        formPanel.add(new JLabel("Datum (YYYY-MM-DD):"));
        formPanel.add(datumField);
        formPanel.add(new JLabel("Vrijeme početka (HH:mm):"));
        formPanel.add(vrijemePocetkaField);
        formPanel.add(new JLabel("Vrijeme kraja (HH:mm):"));
        formPanel.add(vrijemeKrajaField);
        formPanel.add(new JLabel("Svrha:"));
        formPanel.add(svrhaScrollPane);

        dodajRezervacijuBtn = new JButton("Dodaj Rezervaciju");
        dodajRezervacijuBtn.addActionListener(e -> dodajRezervaciju());

        add(formPanel, BorderLayout.CENTER);
        add(dodajRezervacijuBtn, BorderLayout.SOUTH);
    }

    private void loadSale() {
        List<Sala> sale = nastavnikService.getSveSale();
        salaComboBox.removeAllItems();
        sale.forEach(s -> salaComboBox.addItem(s.getNaziv()));
    }

    private void dodajRezervaciju() {
        try {
            LocalDate datum = LocalDate.parse(datumField.getText().trim());
            LocalTime pocetak = LocalTime.parse(vrijemePocetkaField.getText().trim());
            LocalTime kraj = LocalTime.parse(vrijemeKrajaField.getText().trim());
            String svrha = svrhaTextArea.getText().trim();
            String odabranaSalaNaziv = (String) salaComboBox.getSelectedItem();

            if (pocetak.isAfter(kraj) || pocetak.equals(kraj) || pocetak.isBefore(LocalTime.of(8, 0)) || kraj.isAfter(LocalTime.of(20, 0))) {
                JOptionPane.showMessageDialog(this, "Pogrešno uneseno vrijeme. Vrijeme mora biti između 08:00 i 20:00.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Sala odabranaSala = nastavnikService.getSalaByNaziv(odabranaSalaNaziv);
            if (odabranaSala == null) {
                JOptionPane.showMessageDialog(this, "Sala nije pronađena.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (nastavnikService.postojiKonflikt(datum, pocetak, kraj, odabranaSala.getId(), nastavnik.getId())) {
                JOptionPane.showMessageDialog(this, "Vremenski slot je zauzet. Nije moguće kreirati rezervaciju.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            RezervacijaDTO dto = new RezervacijaDTO();
            dto.setNastavnikId(nastavnik.getId());
            dto.setSalaId(odabranaSala.getId());
            dto.setDatum(datum);
            dto.setVrijemePocetka(pocetak);
            dto.setVrijemeKraja(kraj);
            dto.setSvrha(svrha);

            boolean success = nastavnikService.dodajRezervaciju(dto);
            if (success) {
                JOptionPane.showMessageDialog(this, "Rezervacija je uspješno dodana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                onReservationAdded.run();
            } else {
                JOptionPane.showMessageDialog(this, "Greška pri dodavanju rezervacije.", "Greška", JOptionPane.ERROR_MESSAGE);
            }

        } catch (DateTimeParseException dtpe) {
            JOptionPane.showMessageDialog(this, "Neispravan format datuma ili vremena. Očekivani format: YYYY-MM-DD i HH:mm.", "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }
}
