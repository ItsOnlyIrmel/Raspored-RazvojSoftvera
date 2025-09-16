package view;

import model.*;
import net.miginfocom.swing.MigLayout;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ItemListener;
import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StudentPanel extends JPanel {
    private final Student student;
    private final ProdekanService service;

    private SchedulePanel schedulePanel;

    private JComboBox<Integer> godinaComboBox;
    private JComboBox<Month> mjesecComboBox;
    private JComboBox<WeekItem> sedmicaComboBox;
    private JComboBox<Integer> godinaStudijaBox = new JComboBox<>();
    private JComboBox<Usmjerenje> usmjerenjeBox = new JComboBox<>();
    private JComboBox<Semestar> semestarBox = new JComboBox<>();

    private LocalDate trenutniPocetniDatumSedmice;

    private CheckBoxList predmetFilter;
    private CheckBoxList nastavnikFilter;
    private CheckBoxList grupaFilter;
    private CheckBoxList semestarFilter;
    private CheckBoxList tipCasaFilter;
    private CheckBoxList godinaFilter;
    private CheckBoxList usmjerenjeFilter;
    private CheckBoxList zgradaFilter;
    private CheckBoxList salaFilter;
    private CheckBoxList rezervacijaFilter;

    private List<Object> trenutnoPrikazaniTermini = new ArrayList<>();

    private boolean isInitializing = true;

    private static class WeekItem {
        private final String displayText;
        private final LocalDate startDate;

        public WeekItem(String displayText, LocalDate startDate) {
            this.displayText = displayText;
            this.startDate = startDate;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        @Override
        public String toString() {
            return displayText;
        }
    }

    public StudentPanel(Student student) {
        this.service = new ProdekanService();
        this.student = student;
        setLayout(new BorderLayout());
        this.trenutniPocetniDatumSedmice = LocalDate.now().with(DayOfWeek.MONDAY);

        // Kreiranje svih glavnih dijelova
        schedulePanel = new SchedulePanel();
        schedulePanel.postaviBojeZaTemu(com.formdev.flatlaf.FlatLaf.isLafDark());

        JPanel dateSelectionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        dateSelectionPanel.setBorder(BorderFactory.createTitledBorder("Odabir sedmice"));
        godinaComboBox = new JComboBox<>();
        mjesecComboBox = new JComboBox<>();
        sedmicaComboBox = new JComboBox<>();
        godinaComboBox.setPreferredSize(new Dimension(80, 25));
        mjesecComboBox.setPreferredSize(new Dimension(120, 25));
        sedmicaComboBox.setPreferredSize(new Dimension(200, 25));
        dateSelectionPanel.add(new JLabel("Godina:")); dateSelectionPanel.add(godinaComboBox);
        dateSelectionPanel.add(new JLabel("Mjesec:")); dateSelectionPanel.add(mjesecComboBox);
        dateSelectionPanel.add(new JLabel("Sedmica:")); dateSelectionPanel.add(sedmicaComboBox);
        dateSelectionPanel.add(new JLabel("Ak. godina:")); dateSelectionPanel.add(godinaStudijaBox);
        dateSelectionPanel.add(new JLabel("Usmjerenje:")); dateSelectionPanel.add(usmjerenjeBox);
        dateSelectionPanel.add(new JLabel("Semestar:")); dateSelectionPanel.add(semestarBox);

        List<Integer> godineStudijaSource = service.getSviSemestri().stream().map(Semestar::getAkademskaGodina).distinct().sorted().collect(Collectors.toList());
        for (Integer godina : godineStudijaSource) {
            godinaStudijaBox.addItem(godina);
        }
        if (!godineStudijaSource.isEmpty()) {
            godinaStudijaBox.setSelectedItem(godineStudijaSource.get(0));
        }
        godinaStudijaBox.addActionListener(e -> filtriraj());

        List<Usmjerenje> usmjerenja = service.getSvaUsmjerenja();
        if (usmjerenja != null) {
            usmjerenja.forEach(usmjerenjeBox::addItem);
            usmjerenjeBox.setSelectedItem(usmjerenja.get(0));
        }
        usmjerenjeBox.addActionListener(e -> filtriraj());


        List<Semestar> semestri = service.getSviSemestri();
        if (semestri != null) {
            semestri.forEach(semestarBox::addItem);
            semestarBox.setSelectedItem(semestri.get(0));
        }
        semestarBox.addActionListener(e -> filtriraj());

        godinaStudijaBox.addActionListener(e -> azurirajSadrzajDonjihFiltera());
        usmjerenjeBox.addActionListener(e -> azurirajSadrzajDonjihFiltera());
        semestarBox.addActionListener(e -> azurirajSadrzajDonjihFiltera());

        JPanel buttonPanel = createButtonPanel();
        JPanel advancedFiltersPanel = createAdvancedFiltersPanel();

        // Sastavljanje donjeg dijela ekrana
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(buttonPanel, BorderLayout.NORTH);
        bottomContainer.add(advancedFiltersPanel, BorderLayout.CENTER);

        add(dateSelectionPanel, BorderLayout.NORTH);
        add(new JScrollPane(schedulePanel), BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);

        setupDatePickers();
        isInitializing = false;
        azurirajSadrzajDonjihFiltera();
        filtriraj();
    }

    private void azurirajSadrzajDonjihFiltera() {
        if (isInitializing) return;

        Integer godina = (Integer) godinaStudijaBox.getSelectedItem();
        Usmjerenje usmjerenje = (Usmjerenje) usmjerenjeBox.getSelectedItem();
        Semestar semestar = (Semestar) semestarBox.getSelectedItem();
        List<Predmet> filtriraniPredmeti = service.findPredmeti(godina, usmjerenje != null ? usmjerenje.getId() : null, semestar != null ? semestar.getBroj() : null);
        List<Grupa> filtriraneGrupe = service.findGrupe(semestar != null ? semestar.getBroj() : null);
        List<Nastavnik> filtriraniNastavnici = service.findNastavniciByUsmjerenje(usmjerenje != null ? usmjerenje.getId() : null);
        predmetFilter.setItems(filtriraniPredmeti);
        grupaFilter.setItems(filtriraneGrupe);
        nastavnikFilter.setItems(filtriraniNastavnici);
    }

    private JPanel createAdvancedFiltersPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout(10, 10));
        wrapperPanel.setBorder(BorderFactory.createTitledBorder("Filtriranje (više odabira moguće)"));
        wrapperPanel.setPreferredSize(new Dimension(0, 400));

        JPanel navigationPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        navigationPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        navigationPanel.setPreferredSize(new Dimension(180, 0));

        ButtonGroup buttonGroup = new ButtonGroup();
        String[] filterCategories = {
                "Predmeti", "Nastavnici", "Grupe", "Tip časa",
                "Zgrade", "Sale", "Rezervacije"
        };

        CardLayout cardLayout = new CardLayout();
        JPanel cardPanel = new JPanel(cardLayout);

        predmetFilter = new CheckBoxList(service.getAllPredmeti() != null ? service.getAllPredmeti().stream().sorted(Comparator.comparing(Predmet::getNaziv)).collect(Collectors.toList()) : new ArrayList<>());
        nastavnikFilter = new CheckBoxList(service.getSviNastavnici() != null ? service.getSviNastavnici().stream().sorted(Comparator.comparing(Nastavnik::toString)).collect(Collectors.toList()) : new ArrayList<>());
        grupaFilter = new CheckBoxList(service.getSveGrupe() != null ? service.getSveGrupe().stream().sorted(Comparator.comparing(Grupa::getOznaka)).collect(Collectors.toList()) : new ArrayList<>());
        tipCasaFilter = new CheckBoxList(Arrays.asList(TipGrupe.values()));
        List<Semestar> semestri = service.getSviSemestri();
        zgradaFilter = new CheckBoxList(service.getSveZgrade() != null ? service.getSveZgrade() : new ArrayList<>());
        salaFilter = new CheckBoxList(service.getSveSale() != null ? service.getSveSale() : new ArrayList<>());
        List<String> tipoviRezervacija = new ArrayList<>();
        List<Rezervacija> sveRezervacije = service.getSveRezervacije();
        Set<String> postojeceSvrhe = new HashSet<>();
        for (Rezervacija r : sveRezervacije) {
            if (r.getSvrha() != null && !r.getSvrha().trim().isEmpty()) {
                postojeceSvrhe.add(r.getSvrha());
            }
        }
        tipoviRezervacija.addAll(postojeceSvrhe);

        rezervacijaFilter = new CheckBoxList(tipoviRezervacija);

        for (String category : filterCategories) {
            JToggleButton button = new JToggleButton(category);
            button.addActionListener(e -> cardLayout.show(cardPanel, category));
            buttonGroup.add(button);
            navigationPanel.add(button);

            switch (category) {
                case "Predmeti": cardPanel.add(predmetFilter, "Predmeti"); break;
                case "Nastavnici": cardPanel.add(nastavnikFilter, "Nastavnici"); break;
                case "Grupe": cardPanel.add(grupaFilter, "Grupe"); break;
                case "Tip časa": cardPanel.add(tipCasaFilter, "Tip časa"); break;
                case "Zgrade": cardPanel.add(zgradaFilter, "Zgrade"); break;
                case "Sale": cardPanel.add(salaFilter, "Sale"); break;
                case "Rezervacije": cardPanel.add(rezervacijaFilter, "Rezervacije"); break;
            }
        }

        ((JToggleButton)navigationPanel.getComponent(0)).setSelected(true);
        cardLayout.show(cardPanel, filterCategories[0]);

        wrapperPanel.add(navigationPanel, BorderLayout.WEST);
        wrapperPanel.add(cardPanel, BorderLayout.CENTER);

        return wrapperPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton filtrirajBtn = new JButton("🔍 Filtriraj");
        buttonPanel.add(filtrirajBtn);
        filtrirajBtn.addActionListener(e -> filtriraj());

        JButton resetujFiltereBtn = new JButton("↩️ Resetuj filtere");
        buttonPanel.add(resetujFiltereBtn);
        resetujFiltereBtn.addActionListener(e -> {
            resetFilters();
            filtriraj();
        });

        JToggleButton themeToggleBtn = new JToggleButton();
        boolean dark = com.formdev.flatlaf.FlatLaf.isLafDark();
        themeToggleBtn.setSelected(dark);
        themeToggleBtn.setText(dark ? "☀️ Svijetla Tema" : "🌙 Tamna Tema");
        themeToggleBtn.addActionListener(e -> {
            try {
                if (themeToggleBtn.isSelected()) {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
                    themeToggleBtn.setText("☀️ Svijetla Tema");
                } else {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                    themeToggleBtn.setText("🌙 Tamna Tema");
                }
                SwingUtilities.updateComponentTreeUI(SwingUtilities.getWindowAncestor(this));
                schedulePanel.postaviBojeZaTemu(themeToggleBtn.isSelected());
            } catch (Exception ex) {
                System.err.println("Greška prilikom promjene teme: " + ex.getMessage());
            }
        });
        buttonPanel.add(themeToggleBtn);

        JButton generisiPdfBtn = new JButton("📄 Generiši PDF");
        buttonPanel.add(generisiPdfBtn);
        generisiPdfBtn.addActionListener(e -> generisiPdf());

        JButton logoutBtn = new JButton("🔒 Odjavi se");
        buttonPanel.add(logoutBtn);
        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame());
            }
        });

        return buttonPanel;
    }

    private void generisiPdf() {
        StringBuilder naslovBuilder = new StringBuilder("Raspored");
        Integer kalendarskaGodina = (Integer) godinaComboBox.getSelectedItem();
        Month mjesec = (Month) mjesecComboBox.getSelectedItem();
        if (kalendarskaGodina != null && mjesec != null) {
            int akademskaGodina = (mjesec.getValue() < 9) ? kalendarskaGodina - 1 : kalendarskaGodina;

            if (godinaStudijaBox.getSelectedItem() instanceof Integer) {
                naslovBuilder.append(" za ").append(godinaStudijaBox.getSelectedItem()).append(". godinu studija");
            }
            if (usmjerenjeBox.getSelectedItem() instanceof Usmjerenje) {
                naslovBuilder.append(", ").append(((Usmjerenje) usmjerenjeBox.getSelectedItem()).getNaziv());
            }
            if (semestarBox.getSelectedItem() instanceof Semestar) {
                naslovBuilder.append(", ").append(((Semestar) semestarBox.getSelectedItem()).getNaziv());
            }
            naslovBuilder.append(" semestar (Ak. god. ").append(akademskaGodina).append("/").append(akademskaGodina + 1).append(")");
        }

        StringBuilder fileNameBuilder = new StringBuilder("raspored");

        if (godinaStudijaBox.getSelectedItem() instanceof Integer) {
            fileNameBuilder.append("_").append(godinaStudijaBox.getSelectedItem());
        }
        if (usmjerenjeBox.getSelectedItem() instanceof Usmjerenje) {
            String usmjerenjeNaziv = ((Usmjerenje) usmjerenjeBox.getSelectedItem()).getNaziv();
            fileNameBuilder.append("_").append(sanitizeForFilename(usmjerenjeNaziv));
        }
        if (semestarBox.getSelectedItem() instanceof Semestar) {
            String semestarNaziv = ((Semestar) semestarBox.getSelectedItem()).getNaziv();
            fileNameBuilder.append("_").append(sanitizeForFilename(semestarNaziv));
        }
        fileNameBuilder.append(".pdf");


        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Sačuvaj PDF rasporeda");
        fileChooser.setSelectedFile(new File(fileNameBuilder.toString()));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getName().toLowerCase().endsWith(".pdf")) {
                fileToSave = new File(fileToSave.getParentFile(), fileToSave.getName() + ".pdf");
            }

            try {
                PDFScheduleService pdfService = new PDFScheduleService();
                pdfService.generisiPdfSaSlike(this.schedulePanel, naslovBuilder.toString(), fileToSave);

                JOptionPane.showMessageDialog(this, "PDF je uspješno generisan!", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(fileToSave);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Došlo je do greške prilikom generisanja PDF-a:\n" + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String sanitizeForFilename(String input) {
        if (input == null) return "";
        return input.toLowerCase()
                .replaceAll("\\s+", "_") // Mijenja jedan ili više razmaka sa _
                .replaceAll("[^a-z0-9_.-]", ""); // Uklanja sve što nije slovo, broj, _, . ili -
    }

    private void setupDatePickers() {
        int currentYear = LocalDate.now().getYear();
        IntStream.rangeClosed(currentYear - 6, currentYear + 6).forEach(godinaComboBox::addItem);

        for (Month m : Month.values()) {
            mjesecComboBox.addItem(m);
        }

        godinaComboBox.setSelectedItem(LocalDate.now().getYear());
        mjesecComboBox.setSelectedItem(LocalDate.now().getMonth());

        updateSedmiceComboBox();

        godinaComboBox.addActionListener(e -> {
            if (!isInitializing) updateSedmiceComboBox();
        });
        mjesecComboBox.addActionListener(e -> {
            if (!isInitializing) updateSedmiceComboBox();
        });
        sedmicaComboBox.addActionListener(e -> {
            if (!isInitializing && sedmicaComboBox.getSelectedItem() != null) {
                WeekItem selectedWeek = (WeekItem) sedmicaComboBox.getSelectedItem();
                this.trenutniPocetniDatumSedmice = selectedWeek.getStartDate();
                filtriraj();
            }
        });
    }

    private void updateSedmiceComboBox() {
        isInitializing = true;
        sedmicaComboBox.removeAllItems();

        Integer godina = (Integer) godinaComboBox.getSelectedItem();
        Month mjesec = (Month) mjesecComboBox.getSelectedItem();

        if (godina == null || mjesec == null) return;

        YearMonth yearMonth = YearMonth.of(godina, mjesec);
        DateTimeFormatter weekFormatter = DateTimeFormatter.ofPattern("dd.MM.");

        LocalDate firstOfMonth = yearMonth.atDay(1);
        LocalDate currentMonday = firstOfMonth;

        if(currentMonday.getDayOfWeek() != DayOfWeek.MONDAY){
            currentMonday = currentMonday.with(TemporalAdjusters.previous(DayOfWeek.MONDAY));
        }

        while(currentMonday.getMonth() == mjesec || currentMonday.plusDays(6).getMonth() == mjesec){
            LocalDate weekEnd = currentMonday.plusDays(5);
            String displayText = "Sedmica: " + currentMonday.format(weekFormatter) + " - " + weekEnd.format(weekFormatter);

            sedmicaComboBox.addItem(new WeekItem(displayText, currentMonday));
            currentMonday = currentMonday.plusWeeks(1);
        }

        selectCurrentWeek();

        isInitializing = false;
        if (sedmicaComboBox.getItemCount() > 0) {
            WeekItem selected = (WeekItem) sedmicaComboBox.getSelectedItem();
            if (selected != null) {
                this.trenutniPocetniDatumSedmice = selected.getStartDate();
            }
        }
        filtriraj();
    }

    private void selectCurrentWeek() {
        LocalDate now = LocalDate.now();
        if (now.getYear() == (int)godinaComboBox.getSelectedItem() && now.getMonth() == (Month)mjesecComboBox.getSelectedItem()) {
            LocalDate mondayOfThisWeek = now.with(DayOfWeek.MONDAY);
            for (int i = 0; i < sedmicaComboBox.getItemCount(); i++) {
                WeekItem item = sedmicaComboBox.getItemAt(i);
                if (item.getStartDate().equals(mondayOfThisWeek)) {
                    sedmicaComboBox.setSelectedIndex(i);
                    return;
                }
            }
        }
    }


    private void resetFilters() {
        predmetFilter.setAllSelected(false);
        nastavnikFilter.setAllSelected(false);
        grupaFilter.setAllSelected(false);
        tipCasaFilter.setAllSelected(false);
        zgradaFilter.setAllSelected(false);
        salaFilter.setAllSelected(false);
        rezervacijaFilter.setAllSelected(false);
    }

    private void filtriraj() {
        if (isInitializing) return;

        List<Integer> predmetIds = predmetFilter.getCheckedItems().stream().map(p -> ((model.Predmet) p).getId()).collect(Collectors.toList());
        List<Integer> nastavnikIds = nastavnikFilter.getCheckedItems().stream().map(n -> ((model.Nastavnik) n).getId()).collect(Collectors.toList());
        List<Integer> grupaIds = grupaFilter.getCheckedItems().stream().map(g -> ((model.Grupa) g).getId()).collect(Collectors.toList());
        List<TipGrupe> tipoviCasa = tipCasaFilter.getCheckedItems().stream().map(t -> (TipGrupe) t).collect(Collectors.toList());
        List<Integer> zgradaIds = zgradaFilter.getCheckedItems().stream().map(z -> ((model.Zgrada) z).getId()).collect(Collectors.toList());
        List<Integer> salaIds = salaFilter.getCheckedItems().stream().map(s -> ((model.Sala) s).getId()).collect(Collectors.toList());
        List<String> odabraneSvrhe = rezervacijaFilter.getCheckedItems().stream().map(Object::toString).collect(Collectors.toList());

        List<Integer> godinaIds = new ArrayList<>();
        Integer odabranaGodina = (Integer) godinaStudijaBox.getSelectedItem();
        if (odabranaGodina != null) {
            godinaIds.add(odabranaGodina);
        }

        List<Integer> usmjerenjeIds = new ArrayList<>();
        Usmjerenje odabranoUsmjerenje = (Usmjerenje) usmjerenjeBox.getSelectedItem();
        if (odabranoUsmjerenje != null) {
            usmjerenjeIds.add(odabranoUsmjerenje.getId());
        }

        List<Integer> semestarIds = new ArrayList<>();
        Semestar odabraniSemestar = (Semestar) semestarBox.getSelectedItem();
        if (odabraniSemestar != null)
            semestarIds.add(odabraniSemestar.getId());


        List<Raspored> filtriranaPravila = new ArrayList<>();
        List<Rezervacija> filtriraneRezervacije = new ArrayList<>();

        boolean scheduleFiltersOn = !predmetIds.isEmpty() || !grupaIds.isEmpty() || !semestarIds.isEmpty() || !tipoviCasa.isEmpty() || !godinaIds.isEmpty() || !usmjerenjeIds.isEmpty();
        boolean reservationFiltersOn = !odabraneSvrhe.isEmpty();

        if (scheduleFiltersOn && !reservationFiltersOn) {
            filtriranaPravila = service.filtrirajPoKombinaciji(
                    predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa,
                    godinaIds, usmjerenjeIds, zgradaIds, salaIds
            );
        } else if (!scheduleFiltersOn && reservationFiltersOn) {
            filtriraneRezervacije = service.filtrirajRezervacije(odabraneSvrhe, nastavnikIds, zgradaIds, salaIds);
        } else { // Ukljucujuci i slucaj kad nijedan filter nije aktivan (prikazi sve)
            filtriranaPravila = service.filtrirajPoKombinaciji(
                    predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa,
                    godinaIds, usmjerenjeIds, zgradaIds, salaIds
            );
            filtriraneRezervacije = service.filtrirajRezervacije(
                    odabraneSvrhe, nastavnikIds, zgradaIds, salaIds
            );
        }

        prikaziRezultateZaSedmicu(filtriranaPravila, filtriraneRezervacije, this.trenutniPocetniDatumSedmice);
    }


    private void prikaziRezultateZaSedmicu(List<Raspored> pravila, List<Rezervacija> rezervacije, LocalDate pocetakSedmice) {
        if (pocetakSedmice == null) return;

        List<Object> terminiZaPrikaz = new ArrayList<>();
        LocalDate krajSedmice = pocetakSedmice.plusDays(6);

        // Prvo dodajemo rezervacije koje upadaju u odabranu sedmicu
        rezervacije.stream()
                .filter(rez -> !rez.getDatum().isBefore(pocetakSedmice) && !rez.getDatum().isAfter(krajSedmice))
                .forEach(terminiZaPrikaz::add);

        for (Raspored pravilo : pravila) {
            DayOfWeek danPravila = konvertujDan(pravilo.getDan());
            if (danPravila == null) continue;

            LocalDate datumTermina = pocetakSedmice.with(danPravila);

            LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());
            LocalDate pocetakSemestra = graniceSemestra[0];
            LocalDate krajSemestra = graniceSemestra[1];
            if (!datumTermina.isBefore(pocetakSemestra) && !datumTermina.isAfter(krajSemestra)) {

                // Kreiramo virtuelni termin samo za prikaz
                Raspored virtuelniTermin = new Raspored();
                virtuelniTermin.setId(pravilo.getId());
                virtuelniTermin.setDan(pravilo.getDan());
                virtuelniTermin.setVrijemePocetka(pravilo.getVrijemePocetka());
                virtuelniTermin.setVrijemeKraja(pravilo.getVrijemeKraja());
                virtuelniTermin.setTipCasa(pravilo.getTipCasa());
                virtuelniTermin.setGrupa(pravilo.getGrupa());
                virtuelniTermin.setSala(pravilo.getSala());
                virtuelniTermin.setNastavnik(pravilo.getNastavnik());
                virtuelniTermin.setPredmet(pravilo.getPredmet());
                virtuelniTermin.setAkademskaGodina(pravilo.getAkademskaGodina());

                virtuelniTermin.setDatum(datumTermina);

                terminiZaPrikaz.add(virtuelniTermin);
            }
        }
        this.trenutnoPrikazaniTermini = terminiZaPrikaz;
        refreshSchedule(terminiZaPrikaz);
    }

    private DayOfWeek konvertujDan(String dan) {
        return switch (dan) {
            case "PONEDJELJAK" -> DayOfWeek.MONDAY;
            case "UTORAK" -> DayOfWeek.TUESDAY;
            case "SRIJEDA" -> DayOfWeek.WEDNESDAY;
            case "ČETVRTAK" -> DayOfWeek.THURSDAY;
            case "PETAK" -> DayOfWeek.FRIDAY;
            case "SUBOTA" -> DayOfWeek.SATURDAY;
            default -> throw new IllegalArgumentException("Nepoznat dan.");
        };
    }

    private LocalDate[] getGraniceSemestra(int akademskaGodina, Semestar semestar) {
        LocalDate pocetak, kraj;
        if (semestar.getNaziv().equalsIgnoreCase("Zimski")) {
            pocetak = LocalDate.of(akademskaGodina, 10, 1);
            kraj = LocalDate.of(akademskaGodina + 1, 1, 31);
        } else {
            pocetak = LocalDate.of(akademskaGodina + 1, 2, 15);
            kraj = LocalDate.of(akademskaGodina + 1, 5, 31);
        }
        return new LocalDate[]{pocetak, kraj};
    }

    private void refreshSchedule(List<Object> termini) {
        schedulePanel.refreshSchedule(termini);
    }

    private class SchedulePanel extends JPanel {
        private List<Object> trenutniTermini = new ArrayList<>();
        private final String[] dani = { "PON", "UTO", "SRI", "CET", "PET", "SUB" };
        private final String[][] vremenskiSlotovi = {
                { "08:00", "10:00" }, { "10:00", "12:00" }, { "12:00", "14:00" },
                { "14:00", "16:00" }, { "16:00", "18:00" }, { "18:00", "20:00" }
        };

        private final int HEADER_HEIGHT = 30;
        private final int HEADER_WIDTH = 80;
        private final int CELL_HEIGHT_PER_SLOT = 80;
        private final LocalTime pocetakRasporeda = LocalTime.parse("08:00");
        private final LocalTime krajRasporeda = LocalTime.parse("20:00");

        private Color pozadinaRasporeda = Color.WHITE;
        private Color bojaGridLinija = Color.LIGHT_GRAY;
        private Color bojaTeksta = Color.BLACK;
        private Color bojaSlotPozadine = new Color(210, 210, 210);
        private Color bojaDanaPozadine = new Color(230, 230, 230);
        private boolean tamnaTemaAktivna = false;
        private Color bojaBorderaTermina = Color.DARK_GRAY;
        private Color bojaHoverBorderaTermina = Color.BLACK;

        public SchedulePanel() {
            setLayout(null);
            setBackground(Color.WHITE);


            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    SwingUtilities.invokeLater(() -> {
                        refreshSchedule(trenutniTermini);
                    });
                }
            });

            nacrtajPrazanRaspored();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(Color.LIGHT_GRAY);

            int startHour = 8;
            int endHour = 20;
            int numHours = endHour - startHour;
            int hourHeight = CELL_HEIGHT_PER_SLOT; // 80


            int panelWidth = getWidth();
            int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;


            for (int i = 0; i <= numHours; i++) {
                int y = HEADER_HEIGHT + i * hourHeight;
                g2.drawLine(HEADER_WIDTH, y, panelWidth, y);
            }


            for (int i = 0; i <= dani.length; i++) {
                int x = HEADER_WIDTH + i * colWidth;
                g2.drawLine(x, HEADER_HEIGHT, x, HEADER_HEIGHT + numHours * hourHeight);
            }
        }

        public void postaviBojeZaTemu(boolean tamnaTema) {
            tamnaTemaAktivna = tamnaTema;

            if (tamnaTema) {
                pozadinaRasporeda = Color.BLACK;
                bojaGridLinija = Color.WHITE;
                bojaTeksta = Color.WHITE;
                bojaSlotPozadine = new Color(50, 50, 50);
                bojaDanaPozadine = new Color(70, 70, 70);
                bojaBorderaTermina = Color.WHITE;
                bojaHoverBorderaTermina = new Color(255, 255, 255);
            } else {
                pozadinaRasporeda = Color.WHITE;
                bojaGridLinija = Color.LIGHT_GRAY;
                bojaTeksta = Color.BLACK;
                bojaSlotPozadine = new Color(210, 210, 210);
                bojaDanaPozadine = new Color(230, 230, 230);
                bojaBorderaTermina = Color.DARK_GRAY;
                bojaHoverBorderaTermina = Color.BLACK;
            }

            setBackground(pozadinaRasporeda);
            nacrtajPrazanRaspored();
            refreshSchedule(trenutniTermini);
        }

        private double getPixelsPerMinute() {
            long totalMinutes = ChronoUnit.MINUTES.between(pocetakRasporeda, krajRasporeda);
            int totalPixelHeight = vremenskiSlotovi.length * CELL_HEIGHT_PER_SLOT;
            return (double) totalPixelHeight / totalMinutes;
        }

        private void nacrtajPrazanRaspored() {
            removeAll();


            int panelWidth = getWidth() > 0 ? getWidth() : 800;
            int colWidth = (panelWidth - HEADER_WIDTH) / dani.length;
            int panelHeight = HEADER_HEIGHT + (vremenskiSlotovi.length * CELL_HEIGHT_PER_SLOT);


            setPreferredSize(new Dimension(panelWidth, panelHeight));


            for (int i = 0; i < vremenskiSlotovi.length; i++) {
                int y = HEADER_HEIGHT + i * CELL_HEIGHT_PER_SLOT;

                JLabel slotLabel = new JLabel("<html><div style='text-align:center;'>" + vremenskiSlotovi[i][0] +
                        "<br>" + vremenskiSlotovi[i][1] + "</div></html>", SwingConstants.CENTER);
                slotLabel.setOpaque(true);
                slotLabel.setBackground(bojaSlotPozadine);
                slotLabel.setForeground(bojaTeksta);
                slotLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
                slotLabel.setBounds(0, y, HEADER_WIDTH, CELL_HEIGHT_PER_SLOT);
                add(slotLabel);
            }


            for (int i = 0; i < dani.length; i++) {
                int x = HEADER_WIDTH + i * colWidth;
                JLabel danLabel = new JLabel("<html><center>" + dani[i] + "</center></html>", SwingConstants.CENTER);
                danLabel.setOpaque(true);
                danLabel.setBackground(bojaDanaPozadine);
                danLabel.setForeground(bojaTeksta);
                danLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
                danLabel.setBounds(x, 0, colWidth, HEADER_HEIGHT);
                add(danLabel);
            }
        }

        public void refreshSchedule(List<Object> terminiZaPrikaz) {
            this.trenutniTermini = (terminiZaPrikaz != null) ? terminiZaPrikaz : new ArrayList<>();

            SwingUtilities.invokeLater(() -> {
                removeAll();
                nacrtajPrazanRaspored();

                if (getWidth() <= HEADER_WIDTH) {
                    revalidate();
                    repaint();
                    return;
                }

                double pixelsPerMinute = getPixelsPerMinute();
                int panelWidth = getWidth();
                int colWidth = (panelWidth - HEADER_WIDTH) / dani.length;

                Map<Integer, List<Object>> danToTermini = new HashMap<>();
                for (int i = 0; i < dani.length; i++) {
                    danToTermini.put(i, new ArrayList<>());
                }
                for (Object r : this.trenutniTermini) {
                    LocalDate datumTermina = null;
                    if (r instanceof Raspored) {
                        datumTermina = ((Raspored) r).getDatum();
                    } else if (r instanceof Rezervacija) {
                        datumTermina = ((Rezervacija) r).getDatum();
                    }

                    if (datumTermina != null) {
                        int idx = datumTermina.getDayOfWeek().getValue() - 1;
                        if (idx >= 0 && idx < 6) {
                            danToTermini.get(idx).add(r);
                        }
                    }
                }

                for (int danIdx = 0; danIdx < dani.length; danIdx++) {
                    List<Object> terminiDana = danToTermini.get(danIdx);
                    if (terminiDana.isEmpty()) {
                        continue;
                    }

                    terminiDana.sort(Comparator.comparing(t -> {
                        if (t instanceof Raspored) return ((Raspored) t).getVrijemePocetka();
                        if (t instanceof Rezervacija) return ((Rezervacija) t).getVrijemePocetka();
                        return LocalTime.MIN;
                    }));

                    List<List<Object>> grupeKonflikata = new ArrayList<>();
                    if (!terminiDana.isEmpty()) {
                        List<Object> prvaGrupa = new ArrayList<>();
                        prvaGrupa.add(terminiDana.get(0));
                        grupeKonflikata.add(prvaGrupa);

                        for (int i = 1; i < terminiDana.size(); i++) {
                            Object trenutniTermin = terminiDana.get(i);
                            LocalTime pocetakTrenutnog = (trenutniTermin instanceof Raspored) ? ((Raspored) trenutniTermin).getVrijemePocetka() : ((Rezervacija) trenutniTermin).getVrijemePocetka();
                            List<Object> zadnjaGrupa = grupeKonflikata.get(grupeKonflikata.size() - 1);

                            LocalTime maxKrajZadnjeGrupe = LocalTime.MIN;
                            for (Object t : zadnjaGrupa) {
                                LocalTime krajT = (t instanceof Raspored) ? ((Raspored) t).getVrijemeKraja() : ((Rezervacija) t).getVrijemeKraja();
                                if (krajT.isAfter(maxKrajZadnjeGrupe)) {
                                    maxKrajZadnjeGrupe = krajT;
                                }
                            }

                            if (pocetakTrenutnog.isBefore(maxKrajZadnjeGrupe)) {
                                zadnjaGrupa.add(trenutniTermin);
                            } else {
                                List<Object> novaGrupa = new ArrayList<>();
                                novaGrupa.add(trenutniTermin);
                                grupeKonflikata.add(novaGrupa);
                            }
                        }
                    }

                    for (List<Object> grupa : grupeKonflikata) {
                        List<List<Object>> kolone = new ArrayList<>();
                        for (Object novi : grupa) {
                            boolean smjesten = false;
                            LocalTime noviPocetak = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemePocetka() : ((Rezervacija) novi).getVrijemePocetka();
                            LocalTime noviKraj = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemeKraja() : ((Rezervacija) novi).getVrijemeKraja();
                            for (List<Object> kolona : kolone) {
                                boolean konflikt = false;
                                for (Object postojeci : kolona) {
                                    LocalTime postojeciPocetak = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemePocetka() : ((Rezervacija) postojeci).getVrijemePocetka();
                                    LocalTime postojeciKraj = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemeKraja() : ((Rezervacija) postojeci).getVrijemeKraja();
                                    if (noviPocetak.isBefore(postojeciKraj) && noviKraj.isAfter(postojeciPocetak)) {
                                        konflikt = true;
                                        break;
                                    }
                                }
                                if (!konflikt) {
                                    kolona.add(novi);
                                    smjesten = true;
                                    break;
                                }
                            }
                            if (!smjesten) {
                                List<Object> novaKolona = new ArrayList<>();
                                novaKolona.add(novi);
                                kolone.add(novaKolona);
                            }
                        }

                        int totalKolonaUnutarGrupe = kolone.size();
                        for (int colIdx = 0; colIdx < totalKolonaUnutarGrupe; colIdx++) {
                            for (Object terminObj : kolone.get(colIdx)) {
                                LocalTime pocetak, kraj;
                                String naslov, red2, red3, red4, tooltipText;
                                boolean isReservation = terminObj instanceof Rezervacija;
                                Color background;

                                if (isReservation) {
                                    Rezervacija rez = (Rezervacija) terminObj;
                                    pocetak = rez.getVrijemePocetka();
                                    kraj = rez.getVrijemeKraja();
                                    naslov = "Rezervacija";
                                    red2 = rez.getSvrha();
                                    red3 = rez.getNastavnik().toString();
                                    red4 = rez.getSala().getNaziv() + " (" + pocetak + "-" + kraj + ")";
                                    tooltipText = String.format("<html><b>Svrha:</b> %s<br><b>Odgovorni:</b> %s<br><b>Lokacija:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                            red2, red3, rez.getSala().getNaziv(), pocetak, kraj);
                                    background = tamnaTemaAktivna ? new Color(255, 165, 0) : new Color(255, 140, 0);
                                } else {
                                    Raspored termin = (Raspored) terminObj;
                                    pocetak = termin.getVrijemePocetka();
                                    kraj = termin.getVrijemeKraja();
                                    naslov = termin.getPredmet().getNaziv();
                                    red2 = termin.getNastavnik().toString();
                                    red3 = termin.getGrupa().getOznaka() + " / " + termin.getSala().getNaziv();
                                    red4 = pocetak + "-" + kraj;
                                    tooltipText = String.format("<html><b>Predmet:</b> %s<br><b>Nastavnik:</b> %s<br><b>Grupa:</b> %s<br><b>Sala:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                            naslov, red2, termin.getGrupa().getOznaka(), termin.getSala().getNaziv(), pocetak, kraj);
                                    if (termin.getGrupa().getTip() == TipGrupe.PREDAVANJA)
                                        background = tamnaTemaAktivna ? new Color(255, 100, 100) : new Color(255, 125, 125);
                                    else if (termin.getGrupa().getTip() == TipGrupe.AUDITORNE)
                                        background = tamnaTemaAktivna ? new Color(100, 150, 255) : new Color(120, 150, 255);
                                    else
                                        background = tamnaTemaAktivna ? new Color(100, 220, 100) : new Color(125, 255, 125);
                                }

                                long startMin = ChronoUnit.MINUTES.between(pocetakRasporeda, pocetak);
                                long durMin = ChronoUnit.MINUTES.between(pocetak, kraj);
                                int w = colWidth / totalKolonaUnutarGrupe;
                                int x = HEADER_WIDTH + danIdx * colWidth + colIdx * w;
                                int y = HEADER_HEIGHT + (int) (startMin * pixelsPerMinute);
                                int h = (int) (durMin * pixelsPerMinute);

                                String displayText;
                                if (h >= 70) {
                                    displayText = String.format("<html><center><b>%s</b><br>%s<br>%s<br><font size='-2'>%s</font></center></html>", naslov, red2, red3, red4);
                                } else if (h >= 50) {
                                    displayText = String.format("<html><center><b>%s</b><br>%s</center></html>", naslov, red2);
                                } else {
                                    displayText = String.format("<html><center><b>%s</b></center></html>", naslov);
                                }

                                JPanel terminPanel = new JPanel(new BorderLayout());
                                terminPanel.setBackground(background);
                                terminPanel.setOpaque(true);
                                terminPanel.setToolTipText(tooltipText);
                                JLabel label = new JLabel(displayText, SwingConstants.CENTER);
                                label.setFont(new Font("SansSerif", Font.PLAIN, 12));
                                label.setForeground(bojaTeksta);
                                terminPanel.setBorder(new LineBorder(bojaBorderaTermina));
                                terminPanel.setBounds(x, y, w, h);
                                terminPanel.add(label, BorderLayout.CENTER);
                                add(terminPanel);
                                terminPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                            }
                        }
                    }
                }
                revalidate();
                repaint();
            });
        }
    }

    private static class CheckBoxList extends JPanel {
        private final Map<JCheckBox, Object> checkBoxes = new LinkedHashMap<>();
        private final List<Object> allItems;
        private final JPanel checkboxesPanel;

        public CheckBoxList(List<?> items) {
            this.allItems = new ArrayList<>(items);

            setLayout(new BorderLayout(5, 5));

            JTextField searchField = new JTextField();
            searchField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) { filterItems(); }
                @Override
                public void removeUpdate(DocumentEvent e) { filterItems(); }
                @Override
                public void changedUpdate(DocumentEvent e) { filterItems(); }

                private void filterItems() {
                    String searchText = searchField.getText().toLowerCase().trim();
                    checkboxesPanel.removeAll();

                    for (Object item : allItems) {
                        JCheckBox cb = findCheckBoxForItem(item);
                        // Ako tekst iz checkboxa odgovara pretrazi, prikazi ga
                        if (cb != null && cb.getText().toLowerCase().contains(searchText)) {
                            checkboxesPanel.add(cb);
                        }
                    }
                    checkboxesPanel.revalidate();
                    checkboxesPanel.repaint();
                }
            });
            add(searchField, BorderLayout.NORTH);

            checkboxesPanel = new JPanel(new MigLayout("insets 0, gap 2, wrap 4")); // <<<< OVO JE MAGIJA
            for (Object item : items) {
                JCheckBox cb = new JCheckBox(item.toString());
                checkBoxes.put(cb, item);
                checkboxesPanel.add(cb);
            }
            add(new JScrollPane(checkboxesPanel), BorderLayout.CENTER);
        }

        private JCheckBox findCheckBoxForItem(Object item) {
            for (Map.Entry<JCheckBox, Object> entry : checkBoxes.entrySet()) {
                if (entry.getValue().equals(item)) {
                    return entry.getKey();
                }
            }
            return null;
        }
        public List<Object> getCheckedItems() {
            List<Object> selected = new ArrayList<>();
            for (Map.Entry<JCheckBox, Object> entry : checkBoxes.entrySet()) {
                if (entry.getKey().isSelected()) {
                    selected.add(entry.getValue());
                }
            }
            return selected;
        }

        public void setAllSelected(boolean selected) {
            for (JCheckBox cb : checkBoxes.keySet()) {
                cb.setSelected(selected);
            }
        }

        public void addItemListenerToCheckboxes(ItemListener listener) {
            for (JCheckBox cb : checkBoxes.keySet()) {
                cb.addItemListener(listener);
            }
        }

        public void setItems(List<?> items) {

            this.allItems.clear();
            this.allItems.addAll(items);

            // 2. Brisemo samo panel koji sadrzi checkboxove, ne cijelu komponentu
            checkboxesPanel.removeAll();
            checkBoxes.clear();

            for (Object item : this.allItems) {
                JCheckBox cb = new JCheckBox(item.toString());
                checkBoxes.put(cb, item);
                checkboxesPanel.add(cb);
            }

            checkboxesPanel.revalidate();
            checkboxesPanel.repaint();
        }
    }

    private static class WrappingFlowPanel extends JPanel implements Scrollable {
        public WrappingFlowPanel(FlowLayout layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 160;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}