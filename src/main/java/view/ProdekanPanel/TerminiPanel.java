
package view.ProdekanPanel;
import controller.RasporedController;
import dto.RasporedDTO;
import model.*;
import net.miginfocom.swing.MigLayout;
import service.ProdekanService;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
public class TerminiPanel extends JPanel {
    private final ProdekanPanel parentPanel;
    private final ProdekanService service;
    private final RasporedController rasporedController;
    private final Runnable onUpdateSchedule;
    private JComboBox<Usmjerenje> usmjerenjeFilterBox;
    private JComboBox<Semestar> semestarFilterBox;
    private JComboBox<Predmet> predmetBox;
    private JComboBox<Grupa> grupaBox;
    private JTextField nastavnikField, tipGrupeField, brojStudenataField;
    private JComboBox<Sala> salaBox;
    private JComboBox<String> danBox;
    private JComboBox<String> godinaBox;
    private JSpinner pocetakSpinner, krajSpinner;
    private SchedulePanel miniSchedulePreview;
    private WeekSelectorPanel weekSelector;
    public TerminiPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.service = parentPanel.getService();
        this.rasporedController = parentPanel.getRasporedController();
        this.onUpdateSchedule = parentPanel::osvjeziPrikazRasporeda;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new HeaderPanel(parentPanel), BorderLayout.NORTH);
        weekSelector = new WeekSelectorPanel(LocalDate.now().getYear(), this.service, (odabraniDatum) -> {
            Integer usmjerenjeId = weekSelector.getSelectedUsmjerenjeId();
            Integer semestarBroj = weekSelector.getSelectedSemestarBroj();
            miniSchedulePreview.refreshScheduleByDates(odabraniDatum, usmjerenjeId, semestarBroj);
        });
        JPanel formPanel = createFormPanel();
        JPanel desniPanel = new JPanel(new BorderLayout());
        miniSchedulePreview = new SchedulePanel(service);
        miniSchedulePreview.setBorder(new TitledBorder("Pregled Sedmice"));
        desniPanel.add(weekSelector, BorderLayout.NORTH);
        desniPanel.add(new JScrollPane(miniSchedulePreview), BorderLayout.CENTER);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, desniPanel);
        splitPane.setDividerLocation(420);
        add(splitPane, BorderLayout.CENTER);
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
        ucitajInicijalnePodatke();
        azurirajMiniRaspored();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        panel.setPreferredSize(new Dimension(430, 0));
        JPanel predmetGrupaPanel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        predmetGrupaPanel.setBorder(new TitledBorder("Odabir predmeta i grupe"));
        predmetBox = new JComboBox<>();
        grupaBox = new JComboBox<>();
        grupaBox.setEnabled(false);
        usmjerenjeFilterBox = new JComboBox<>();
        predmetGrupaPanel.add(new JLabel("Filtriraj po usmjerenju:"));
        predmetGrupaPanel.add(usmjerenjeFilterBox);
        semestarFilterBox = new JComboBox<>();
        predmetGrupaPanel.add(new JLabel("Filtriraj po semestru:"));
        predmetGrupaPanel.add(semestarFilterBox);
        predmetGrupaPanel.add(new JLabel("Predmet:"));
        predmetGrupaPanel.add(predmetBox);
        predmetGrupaPanel.add(new JLabel("Grupa:"));
        predmetGrupaPanel.add(grupaBox);
        JPanel infoPanel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        infoPanel.setBorder(new TitledBorder("Informacije o grupi"));
        nastavnikField = new JTextField();
        tipGrupeField = new JTextField();
        brojStudenataField = new JTextField();
        nastavnikField.setEditable(false);
        tipGrupeField.setEditable(false);
        brojStudenataField.setEditable(false);
        infoPanel.add(new JLabel("Nastavnik:"));
        infoPanel.add(nastavnikField);
        infoPanel.add(new JLabel("Tip grupe:"));
        infoPanel.add(tipGrupeField);
        infoPanel.add(new JLabel("Broj studenata:"));
        infoPanel.add(brojStudenataField);
        JPanel vrijemeMjestoPanel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        vrijemeMjestoPanel.setBorder(new TitledBorder("Vrijeme i mjesto održavanja"));
        danBox = new JComboBox<>(new String[]{"PONEDJELJAK", "UTORAK", "SRIJEDA", "ČETVRTAK", "PETAK", "SUBOTA"});
        salaBox = new JComboBox<>();
        godinaBox = new JComboBox<>();
        int trenutnaGodina = LocalDate.now().getYear();
        for (int i = -5; i <= 5; i++) {
            int pocetnaGodina = trenutnaGodina + i;
            godinaBox.addItem(pocetnaGodina + "/" + (pocetnaGodina + 1));
        }
        int akademskaGodina = (LocalDate.now().getMonthValue() < 9) ? trenutnaGodina - 1 : trenutnaGodina;
        godinaBox.setSelectedItem(akademskaGodina + "/" + (akademskaGodina + 1));
        pocetakSpinner = new JSpinner(new SpinnerDateModel());
        pocetakSpinner.setEditor(new JSpinner.DateEditor(pocetakSpinner, "HH:mm"));
        krajSpinner = new JSpinner(new SpinnerDateModel());
        krajSpinner.setEditor(new JSpinner.DateEditor(krajSpinner, "HH:mm"));
        pocetakSpinner.setValue(new Date(0,0,0,8,0));
        krajSpinner.setValue(new Date(0,0,0,9,30));
        vrijemeMjestoPanel.add(new JLabel("Akademska godina (početak):"));
        vrijemeMjestoPanel.add(godinaBox);
        vrijemeMjestoPanel.add(new JLabel("Dan u sedmici:"));
        vrijemeMjestoPanel.add(danBox);
        vrijemeMjestoPanel.add(new JLabel("Vrijeme početka:"));
        vrijemeMjestoPanel.add(pocetakSpinner);
        vrijemeMjestoPanel.add(new JLabel("Vrijeme kraja:"));
        vrijemeMjestoPanel.add(krajSpinner);
        vrijemeMjestoPanel.add(new JLabel("Dostupne sale:"));
        vrijemeMjestoPanel.add(salaBox);
        javax.swing.event.ChangeListener timeListener = e -> azurirajSaleBox();
        pocetakSpinner.addChangeListener(timeListener);
        krajSpinner.addChangeListener(timeListener);

        java.awt.event.ActionListener selectionListener = e -> azurirajSaleBox();
        godinaBox.addActionListener(selectionListener);
        danBox.addActionListener(selectionListener);
        predmetBox.addActionListener(e -> azurirajGrupeBox());
        grupaBox.addActionListener(e -> azurirajInfoPanel());
        semestarFilterBox.addActionListener(e -> azurirajPredmetBox());
        usmjerenjeFilterBox.addActionListener(e -> azurirajPredmetBox());
        //danBox.addActionListener(e -> azurirajMiniRaspored());
        panel.add(predmetGrupaPanel, "growx, span");
        panel.add(infoPanel, "growx, span");
        panel.add(vrijemeMjestoPanel, "growx, span");
        return panel;
    }

    private void azurirajMiniRaspored() {
        try {
            String odabranaGodinaString = (String) godinaBox.getSelectedItem();
            if (odabranaGodinaString == null) {
                return;
            }
            int godina = Integer.parseInt(odabranaGodinaString.substring(0, 4));
            String danString = (String) danBox.getSelectedItem();
            if (danString == null) return;
            weekSelector.setGodina(godina);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private DayOfWeek konvertujDan(String danString) {
        switch (danString.toUpperCase()) {
            case "PONEDJELJAK":
                return DayOfWeek.MONDAY;
            case "UTORAK":
                return DayOfWeek.TUESDAY;
            case "SRIJEDA":
                return DayOfWeek.WEDNESDAY;
            case "ČETVRTAK":
                return DayOfWeek.THURSDAY;
            case "PETAK":
                return DayOfWeek.FRIDAY;
            case "SUBOTA":
                return DayOfWeek.SATURDAY;
            default:
                throw new IllegalArgumentException("Nepoznat dan.");
        }
    }
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton dodajBtn = new JButton("✔ Dodaj Termin u Raspored");
        dodajBtn.setFont(dodajBtn.getFont().deriveFont(Font.BOLD));
        dodajBtn.addActionListener(e -> dodajTermin());
        panel.add(dodajBtn);
        return panel;
    }
    private void azurirajPredmetBox() {
        predmetBox.removeAllItems();
        predmetBox.addItem(null);
        predmetBox.setRenderer(new PlaceholderRenderer<>("-- Odaberite predmet --"));

        Usmjerenje odabranoUsmjerenje = (Usmjerenje) usmjerenjeFilterBox.getSelectedItem();
        Integer usmjerenjeId = (odabranoUsmjerenje != null) ? odabranoUsmjerenje.getId() : null;

        Semestar odabraniSemestar = (Semestar) semestarFilterBox.getSelectedItem();
        Integer semestarId = (odabraniSemestar != null) ? odabraniSemestar.getId() : null;

        service.findPredmetiByUsmjerenjeAndSemestar(usmjerenjeId, semestarId)
                .stream().sorted(Comparator.comparing(Predmet::getNaziv))
                .forEach(predmetBox::addItem);

        predmetBox.setSelectedIndex(0);
    }

    public void ucitajInicijalnePodatke() {
        usmjerenjeFilterBox.removeAllItems();
        usmjerenjeFilterBox.addItem(null);
        usmjerenjeFilterBox.setRenderer(new PlaceholderRenderer<>("-- Sva usmjerenja --"));
        service.getSvaUsmjerenja().forEach(usmjerenjeFilterBox::addItem);

        semestarFilterBox.removeAllItems();
        semestarFilterBox.addItem(null);
        semestarFilterBox.setRenderer(new PlaceholderRenderer<>("-- Svi semestri --"));
        service.getSviSemestri().stream()
                .sorted(Comparator.comparing(Semestar::getBroj))
                .forEach(semestarFilterBox::addItem);

        azurirajPredmetBox();
    }
    private void azurirajGrupeBox() {
        Predmet odabraniPredmet = (Predmet) predmetBox.getSelectedItem();
        grupaBox.removeAllItems();
        if (odabraniPredmet != null) {
            grupaBox.setEnabled(true);
            grupaBox.addItem(null);
            grupaBox.setRenderer(new PlaceholderRenderer<>("-- Odaberite grupu --"));
            service.getGrupeZaPredmet(odabraniPredmet.getId())
                    .stream().sorted(Comparator.comparing(Grupa::getOznaka))
                    .forEach(grupaBox::addItem);
        } else {
            grupaBox.setEnabled(false);
        }
        azurirajInfoPanel();
    }
    private void azurirajInfoPanel() {
        Grupa odabranaGrupa = (Grupa) grupaBox.getSelectedItem();
        if (odabranaGrupa != null) {
            nastavnikField.setText(odabranaGrupa.getNastavnik().toString());
            tipGrupeField.setText(odabranaGrupa.getTip().toString());
            brojStudenataField.setText(String.valueOf(odabranaGrupa.getBrojStudenata()));
        } else {
            nastavnikField.setText("");

            tipGrupeField.setText("");
            brojStudenataField.setText("");
        }
        azurirajSaleBox();
    }
    private void azurirajSaleBox() {
        salaBox.removeAllItems();

        try {
            Grupa grupa = (Grupa) grupaBox.getSelectedItem();
            int potrebanKapacitet = 0;
            if (grupa != null) {
                potrebanKapacitet = grupa.getBrojStudenata();
            } else {
                return;
            }

            String odabranaGodinaString = (String) godinaBox.getSelectedItem();
            if (odabranaGodinaString == null) return;
            int godina = Integer.parseInt(odabranaGodinaString.substring(0, 4));

            String dan = (String) danBox.getSelectedItem();
            if (dan == null) return;

            Date pocetakDate = (Date) pocetakSpinner.getValue();
            LocalTime pocetak = pocetakDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();

            Date krajDate = (Date) krajSpinner.getValue();
            LocalTime kraj = krajDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();

            if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                return;
            }

            List<Sala> dostupneSale = service.findDostupneSale(godina, dan, pocetak, kraj, potrebanKapacitet, grupa.getSemestar().getId());

            dostupneSale.forEach(salaBox::addItem);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void dodajTermin() {
        try {
            Grupa grupa = (Grupa) grupaBox.getSelectedItem();
            Sala sala = (Sala) salaBox.getSelectedItem();
            String danString = (String) danBox.getSelectedItem();
            String odabranaGodinaString = (String) godinaBox.getSelectedItem();
            if (odabranaGodinaString == null) {
                return;
            }
            int godina = Integer.parseInt(odabranaGodinaString.substring(0, 4));
            if (grupa == null || sala == null || danString == null) {
                JOptionPane.showMessageDialog(this, "Sva polja su obavezna.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Nastavnik nastavnik = grupa.getNastavnik();
            Date pocetakDate = (Date) pocetakSpinner.getValue();
            Date krajDate = (Date) krajSpinner.getValue();
            LocalTime pocetak = pocetakDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
            LocalTime kraj = krajDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
            if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                JOptionPane.showMessageDialog(this, "Greška: Vrijeme početka mora biti prije vremena kraja.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                return;
            }
            DayOfWeek dayOfWeek;
            switch (danString) {
                case "PONEDJELJAK": dayOfWeek = DayOfWeek.MONDAY; break;
                case "UTORAK": dayOfWeek = DayOfWeek.TUESDAY; break;
                case "SRIJEDA": dayOfWeek = DayOfWeek.WEDNESDAY; break;
                case "ČETVRTAK": dayOfWeek = DayOfWeek.THURSDAY; break;
                case "PETAK": dayOfWeek = DayOfWeek.FRIDAY; break;
                case "SUBOTA": dayOfWeek = DayOfWeek.SATURDAY; break;
                default: throw new IllegalArgumentException("Nepoznat dan.");
            }
            RasporedDTO dto = new RasporedDTO();
            dto.setPredmetId(grupa.getPredmet().getId());
            dto.setSalaId(sala.getId());
            dto.setGrupaId(grupa.getId());
            dto.setNastavnikId(nastavnik.getId());
            dto.setDan(danString);
            dto.setVrijemePocetka(pocetak);
            dto.setVrijemeKraja(kraj);

            dto.setTipCasa(grupa.getTip());
            dto.setAkademskaGodina(godina);
            try {
                rasporedController.dodajTerminURaspored(dto);
                JOptionPane.showMessageDialog(this, "✔ Termin uspješno dodan u raspored.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                azurirajMiniRaspored();
                if (onUpdateSchedule != null) {
                    onUpdateSchedule.run();
                }
            } catch (RuntimeException konfliktEx) {
                JOptionPane.showMessageDialog(this, "⚠ " + konfliktEx.getMessage(), "Konflikt Termina", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Dogodila se neočekivana greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class PlaceholderRenderer<T> extends DefaultListCellRenderer {
        private final String placeholder;
        private final Color placeholderColor = Color.GRAY;

        public PlaceholderRenderer(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            if (value == null) {
                setText(placeholder);
                setForeground(placeholderColor);
            } else {
                // Ako je vrijednost stvarni objekat, prikazujemo njegov toString()
                setText(value.toString());
            }
            return this;
        }
    }
}