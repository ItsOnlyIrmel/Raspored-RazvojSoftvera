package view.ProdekanPanel;

import controller.RasporedController;
import dto.GrupaDTO;
import dto.PredmetDTO;
import dto.RasporedDTO;
import mapper.GrupaMapper;
import mapper.PredmetMapper;
import model.*;
import service.ProdekanService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Objects;

public class TerminiPanel extends JPanel {
    private final ProdekanService service;
    private final RasporedController rasporedController;
    private final Runnable onTerminAdded;
    private final ProdekanPanel prodekanPanel;

    private JComboBox<Predmet> predmetBox;
    private JComboBox<Sala> salaBox;
    private JComboBox<Grupa> grupaBox;
    private JComboBox<Nastavnik> nastavnikBox;
    private JComboBox<String> danBox;

    private boolean isForNastavnik = false;



    public TerminiPanel(RasporedController controller, Runnable onTerminAdded, ProdekanPanel prodekanPanel) {
        this.service = new ProdekanService();
        this.rasporedController = controller;
        this.onTerminAdded = onTerminAdded;
        this.prodekanPanel = prodekanPanel;

        setLayout(new GridLayout(10, 2, 5, 5));

        predmetBox = new JComboBox<>();
        predmetBox.addActionListener(e -> filtrirajGrupePoSemestru());

        salaBox = new JComboBox<>();
        grupaBox = new JComboBox<>();
        nastavnikBox = new JComboBox<>();
        danBox = new JComboBox<>(new String[]{"PON", "UTO", "SRI", "ČET", "PET", "SUB"});

        JTextField pocetakField = new JTextField("08:00");
        JTextField krajField = new JTextField("09:30");
        JComboBox<TipGrupe> tipBox = new JComboBox<>(TipGrupe.values());

        add(new JLabel("Predmet:"));
        add(predmetBox);
        add(new JLabel("Grupa:"));
        add(grupaBox);
        add(new JLabel("Nastavnik:"));
        add(nastavnikBox);
        add(new JLabel("Sala:"));
        add(salaBox);
        add(new JLabel("Dan:"));
        add(danBox);
        add(new JLabel("Vrijeme početka (hh:mm):"));
        add(pocetakField);
        add(new JLabel("Vrijeme kraja (hh:mm):"));
        add(krajField);

        nastavnikBox.setEnabled(false);

        predmetBox.addActionListener(e -> filtrirajGrupeNaOsnovuPredmeta());
        grupaBox.addActionListener(e -> postaviNastavnikaNaOsnovuGrupe());

        JButton dodajBtn = new JButton("➕ Dodaj termin");
        dodajBtn.addActionListener(e -> {
            try {
                Predmet predmet = (Predmet) predmetBox.getSelectedItem();
                Sala sala = (Sala) salaBox.getSelectedItem();
                Grupa grupa = (Grupa) grupaBox.getSelectedItem();
                Nastavnik nastavnik = (Nastavnik) nastavnikBox.getSelectedItem();

                if (predmet == null || sala == null || grupa == null || nastavnik == null) {
                    JOptionPane.showMessageDialog(this, "⚠ Popunite sva polja.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                LocalTime pocetak = LocalTime.parse(pocetakField.getText());
                LocalTime kraj = LocalTime.parse(krajField.getText());

                LocalTime minVrijeme = LocalTime.of(8, 0);
                LocalTime maxVrijeme = LocalTime.of(20, 0);

                if (pocetak.isBefore(minVrijeme) || kraj.isAfter(maxVrijeme)) {
                    JOptionPane.showMessageDialog(this, "Greška: Vrijeme mora biti između 08:00 i 20:00.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                    JOptionPane.showMessageDialog(this, "Greška: Pogresno uneseno vrijeme.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                PredmetDTO predmetDTO = PredmetMapper.toDTO(predmet);
                GrupaDTO grupaDTO = GrupaMapper.toDTO(grupa);
                String dan = (String) danBox.getSelectedItem();
                TipGrupe tip = grupa.getTip();
                DayOfWeek dayOfWeek;
                switch (dan.toUpperCase()) {
                    case "PON": dayOfWeek = DayOfWeek.MONDAY; break;
                    case "UTO": dayOfWeek = DayOfWeek.TUESDAY; break;
                    case "SRI": dayOfWeek = DayOfWeek.WEDNESDAY; break;
                    case "ČET":
                    case "CET": dayOfWeek = DayOfWeek.THURSDAY; break;
                    case "PET": dayOfWeek = DayOfWeek.FRIDAY; break;
                    case "SUB": dayOfWeek = DayOfWeek.SATURDAY; break;
                    default: throw new IllegalArgumentException("Nepoznat dan u sedmici: " + dan);
                }

                LocalDate odabraniDatum = prodekanPanel.getTrenutniPocetniDatumSedmice()
                        .with(dayOfWeek);

                RasporedDTO dto = new RasporedDTO();
                dto.setPredmetId(predmetDTO.getId());
                dto.setSalaId(sala.getId());
                dto.setGrupaId(grupaDTO.getId());
                dto.setNastavnikId(nastavnik.getId());
                dto.setDan(dan);
                dto.setVrijemePocetka(pocetak);
                dto.setVrijemeKraja(kraj);
                dto.setTipCasa(grupa.getTip());
                dto.setDatum(odabraniDatum);

                try {
                    rasporedController.dodajTerminURaspored(dto);
                    JOptionPane.showMessageDialog(this, "✔ Termin uspješno dodan.");

                    LocalDate trenutniDatum = prodekanPanel.getTrenutniPocetniDatumSedmice();
                    if (trenutniDatum != null) {
                        prodekanPanel.refreshScheduleByDates(trenutniDatum);
                    }
                } catch (RuntimeException konfliktEx) {
                    JOptionPane.showMessageDialog(this, "⚠ " + konfliktEx.getMessage(), "Konflikt", JOptionPane.WARNING_MESSAGE);
                }

            } catch (java.time.format.DateTimeParseException dtpe) {
                JOptionPane.showMessageDialog(this, "Greška: Neispravan format vremena (očekivano: HH:mm).", "Pogrešan format", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "⚠ Greška pri unosu termina: " + ex.getMessage());
            }
        });

        add(new JLabel());
        add(dodajBtn);

        refreshComboBoxes();
    }

    public TerminiPanel(RasporedController controller, Runnable onTerminAdded) {
        this(null, controller, onTerminAdded);
    }

    public TerminiPanel(Nastavnik loggedInNastavnik, RasporedController controller, Runnable onTerminAdded) {
        this.service = new ProdekanService();
        this.rasporedController = controller;
        this.onTerminAdded = onTerminAdded;
        this.isForNastavnik = loggedInNastavnik != null;
        this.prodekanPanel = null;
        setLayout(new GridLayout(10, 2, 5, 5));

        predmetBox = new JComboBox<>();
        predmetBox.addActionListener(e -> filtrirajGrupePoSemestru());

        salaBox = new JComboBox<>();
        grupaBox = new JComboBox<>();
        nastavnikBox = new JComboBox<>();

        JComboBox<String> danBox = new JComboBox<>(new String[]{"PON", "UTO", "SRI", "CET", "PET", "SUB"});
        JTextField pocetakField = new JTextField("08:00");
        JTextField krajField = new JTextField("09:30");
        JComboBox<TipGrupe> tipBox = new JComboBox<>(TipGrupe.values());

        add(new JLabel("Predmet:"));
        add(predmetBox);
        add(new JLabel("Sala:"));
        add(salaBox);
        add(new JLabel("Grupa:"));
        add(grupaBox);

        if (isForNastavnik) {
            nastavnikBox.addItem(loggedInNastavnik);
            nastavnikBox.setEnabled(false);
            nastavnikBox.setEditable(false);
            add(new JLabel("Nastavnik:"));
            add(nastavnikBox);
        } else {
            add(new JLabel("Nastavnik:"));
            add(nastavnikBox);
        }

        add(new JLabel("Dan:"));
        add(danBox);
        add(new JLabel("Vrijeme početka (hh:mm):"));
        add(pocetakField);
        add(new JLabel("Vrijeme kraja (hh:mm):"));
        add(krajField);

        JButton dodajBtn = new JButton("➕ Dodaj termin");
        dodajBtn.addActionListener(e -> {
            try {
                Predmet predmet = (Predmet) predmetBox.getSelectedItem();
                Sala sala = (Sala) salaBox.getSelectedItem();
                Grupa grupa = (Grupa) grupaBox.getSelectedItem();

                Nastavnik nastavnik = isForNastavnik
                        ? (Nastavnik) nastavnikBox.getItemAt(0)
                        : (Nastavnik) nastavnikBox.getSelectedItem();

                if (predmet == null || sala == null || grupa == null || nastavnik == null) {
                    JOptionPane.showMessageDialog(this, "⚠ Popunite sva polja.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                LocalTime pocetak = LocalTime.parse(pocetakField.getText());
                LocalTime kraj = LocalTime.parse(krajField.getText());

                LocalTime minVrijeme = LocalTime.of(8, 0);
                LocalTime maxVrijeme = LocalTime.of(20, 0);

                if (pocetak.isBefore(minVrijeme) || kraj.isAfter(maxVrijeme)) {
                    JOptionPane.showMessageDialog(this, "Greška: Vrijeme mora biti između 08:00 i 20:00.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                    JOptionPane.showMessageDialog(this, "Greška: Pogresno uneseno vrijeme.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                PredmetDTO predmetDTO = PredmetMapper.toDTO(predmet);
                GrupaDTO grupaDTO = GrupaMapper.toDTO(grupa);
                String dan = (String) danBox.getSelectedItem();
                TipGrupe tip = grupa.getTip();

                RasporedDTO dto = new RasporedDTO();
                dto.setPredmetId(predmetDTO.getId());
                dto.setSalaId(sala.getId());
                dto.setGrupaId(grupaDTO.getId());
                dto.setNastavnikId(nastavnik.getId());
                dto.setDan(dan);
                dto.setVrijemePocetka(pocetak);
                dto.setVrijemeKraja(kraj);
                dto.setTipCasa(tip);

                try {
                    rasporedController.dodajTerminURaspored(dto);
                    JOptionPane.showMessageDialog(this, "Termin uspješno dodan.");
                    onTerminAdded.run();
                } catch (RuntimeException konfliktEx) {
                    JOptionPane.showMessageDialog(this, "" + konfliktEx.getMessage(), "Konflikt", JOptionPane.WARNING_MESSAGE);
                }
            } catch (java.time.format.DateTimeParseException dtpe) {
                JOptionPane.showMessageDialog(this, "Greška: Neispravan format vremena (očekivano: HH:mm).", "Pogrešan format", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Greška pri unosu termina: " + ex.getMessage());
            }
        });

        add(new JLabel());
        add(dodajBtn);

        refreshComboBoxes();
    }


    private void azurirajNastavnike() {
        Predmet odabraniPredmet = (Predmet) predmetBox.getSelectedItem();
        nastavnikBox.removeAllItems();

        if (odabraniPredmet != null) {
            List<Nastavnik> nastavniciZaPredmet = service.getNastavniciZaPredmet(odabraniPredmet.getId());
            for (Nastavnik n : nastavniciZaPredmet) {
                nastavnikBox.addItem(n);
            }
        }
    }

    public void refreshComboBoxes() {
        Object selectedPredmet = predmetBox.getSelectedItem();

        predmetBox.removeAllItems();
        for (Predmet p : service.getAllPredmeti()) {
            predmetBox.addItem(p);
        }
        predmetBox.setSelectedItem(selectedPredmet);

        salaBox.removeAllItems();
        for (Sala s : service.getSveSale()) {
            salaBox.addItem(s);
        }

        if (predmetBox.getSelectedIndex() == -1 && predmetBox.getItemCount() > 0) {
            predmetBox.setSelectedIndex(0);
        } else {
            filtrirajGrupeNaOsnovuPredmeta();
        }
    }

    private void filtrirajGrupePoSemestru() {
        grupaBox.removeAllItems();

        Predmet odabraniPredmet = (Predmet) predmetBox.getSelectedItem();
        if (odabraniPredmet == null) return;

        Integer brojSemestraPredmeta = odabraniPredmet.getSemestar().getBroj();
        if (brojSemestraPredmeta == null) return;

        List<Grupa> sveGrupe = service.getSveGrupe();
        for (Grupa g : sveGrupe) {
            if (g.getSemestar() != null && Objects.equals(g.getSemestar().getBroj(), brojSemestraPredmeta)) {
                grupaBox.addItem(g);
            }
        }
    }

    private void filtrirajGrupeNaOsnovuPredmeta() {
        Predmet odabraniPredmet = (Predmet) predmetBox.getSelectedItem();

        Object prethodnoOdabranaGrupa = grupaBox.getSelectedItem();

        grupaBox.removeAllItems();

        if (odabraniPredmet != null) {
            List<Grupa> sveGrupe = service.getSveGrupe();
            for (Grupa g : sveGrupe) {
                if (g.getPredmet() != null && Objects.equals(g.getPredmet().getId(), odabraniPredmet.getId())) {
                    grupaBox.addItem(g);
                }
            }
            grupaBox.setSelectedItem(prethodnoOdabranaGrupa);
        }

        if (grupaBox.getSelectedIndex() == -1) {
            postaviNastavnikaNaOsnovuGrupe();
        }
    }

    private void postaviNastavnikaNaOsnovuGrupe() {
        Grupa odabranaGrupa = (Grupa) grupaBox.getSelectedItem();
        nastavnikBox.removeAllItems();

        if (odabranaGrupa != null && odabranaGrupa.getNastavnik() != null) {
            Nastavnik nastavnikZaGrupu = odabranaGrupa.getNastavnik();
            nastavnikBox.addItem(nastavnikZaGrupu);
            nastavnikBox.setSelectedItem(nastavnikZaGrupu);
        }
    }
}




