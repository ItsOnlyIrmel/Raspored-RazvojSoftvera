package view;

import controller.*;
import dto.RasporedDTO;
import mapper.RasporedMapper;
import model.*;
import service.ProdekanService;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ItemListener;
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

        JPanel centerPanel = new JPanel(new BorderLayout());

        schedulePanel = new SchedulePanel();
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);
        centerPanel.add(schedulePanel, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel dateSelectionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        dateSelectionPanel.setBorder(BorderFactory.createTitledBorder("Odabir sedmice"));

        godinaComboBox = new JComboBox<>();
        mjesecComboBox = new JComboBox<>();
        sedmicaComboBox = new JComboBox<>();

        godinaComboBox.setPreferredSize(new Dimension(80, 25));
        mjesecComboBox.setPreferredSize(new Dimension(120, 25));
        sedmicaComboBox.setPreferredSize(new Dimension(200, 25));

        dateSelectionPanel.add(new JLabel("Godina:"));
        dateSelectionPanel.add(godinaComboBox);
        dateSelectionPanel.add(new JLabel("Mjesec:"));
        dateSelectionPanel.add(mjesecComboBox);
        dateSelectionPanel.add(new JLabel("Sedmica:"));
        dateSelectionPanel.add(sedmicaComboBox);

        topPanel.add(dateSelectionPanel, BorderLayout.NORTH);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutBtn = new JButton("🔒 Odjavi se");
        buttonPanel.add(logoutBtn);
        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame());
            }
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

        JButton resetujFiltereBtn = new JButton("↩️ Resetuj filtere");
        buttonPanel.add(resetujFiltereBtn);
        resetujFiltereBtn.addActionListener(e -> {
            resetFilters();
            filtriraj();
        });

        JButton filtrirajBtn = new JButton("🔍 Filtriraj");
        buttonPanel.add(filtrirajBtn);
        filtrirajBtn.addActionListener(e -> filtriraj());

        topPanel.add(buttonPanel, BorderLayout.SOUTH);


        JPanel filtersPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        filtersPanel.setBorder(BorderFactory.createTitledBorder("Filtriranje (više odabira moguće)"));
        predmetFilter = new CheckBoxList(service.getAllPredmeti().stream().sorted(Comparator.comparing(p -> p.getNaziv())).collect(Collectors.toList()));
        predmetFilter.setBorder(BorderFactory.createTitledBorder("Predmeti"));
        nastavnikFilter = new CheckBoxList(service.getSviNastavnici().stream().sorted(Comparator.comparing(n -> n.getUsername())).collect(Collectors.toList()));
        nastavnikFilter.setBorder(BorderFactory.createTitledBorder("Nastavnici"));
        grupaFilter = new CheckBoxList(service.getSveGrupe().stream().sorted(Comparator.comparing(g -> g.getOznaka())).collect(Collectors.toList()));
        grupaFilter.setBorder(BorderFactory.createTitledBorder("Grupe"));
        semestarFilter = new CheckBoxList(service.getSviSemestri().stream().sorted(Comparator.comparing(s -> s.getAkademskaGodina())).collect(Collectors.toList()));
        semestarFilter.setBorder(BorderFactory.createTitledBorder("Semestar"));
        tipCasaFilter = new CheckBoxList(Arrays.asList(TipGrupe.values()));
        tipCasaFilter.setBorder(BorderFactory.createTitledBorder("Tip časa"));
        List<Integer> godineStudija = service.getSviSemestri().stream().map(Semestar::getAkademskaGodina).distinct().sorted().collect(Collectors.toList());
        godinaFilter = new CheckBoxList(godineStudija);
        godinaFilter.setBorder(BorderFactory.createTitledBorder("Godina studija"));
        usmjerenjeFilter = new CheckBoxList(service.getSvaUsmjerenja());
        usmjerenjeFilter.setBorder(BorderFactory.createTitledBorder("Usmjerenja"));
        zgradaFilter = new CheckBoxList(service.getSveZgrade());
        zgradaFilter.setBorder(BorderFactory.createTitledBorder("Zgrade"));
        salaFilter = new CheckBoxList(service.getSveSale());
        salaFilter.setBorder(BorderFactory.createTitledBorder("Sale"));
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
        rezervacijaFilter.setBorder(BorderFactory.createTitledBorder("Rezervacije"));

        filtersPanel.add(new JScrollPane(predmetFilter));
        filtersPanel.add(new JScrollPane(nastavnikFilter));
        filtersPanel.add(new JScrollPane(grupaFilter));
        filtersPanel.add(new JScrollPane(semestarFilter));
        filtersPanel.add(new JScrollPane(tipCasaFilter));
        filtersPanel.add(new JScrollPane(godinaFilter));
        filtersPanel.add(new JScrollPane(usmjerenjeFilter));
        filtersPanel.add(new JScrollPane(zgradaFilter));
        filtersPanel.add(new JScrollPane(salaFilter));
        filtersPanel.add(new JScrollPane(rezervacijaFilter));

        centerPanel.add(filtersPanel, BorderLayout.SOUTH);

        add(dateSelectionPanel, BorderLayout.NORTH);

        add(schedulePanel, BorderLayout.CENTER);

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(buttonPanel, BorderLayout.NORTH);
        bottomContainer.add(filtersPanel, BorderLayout.CENTER);

        add(bottomContainer, BorderLayout.SOUTH);
        setupDatePickers();

        isInitializing = false;

        filtriraj();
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
        semestarFilter.setAllSelected(false);
        tipCasaFilter.setAllSelected(false);
        godinaFilter.setAllSelected(false);
        usmjerenjeFilter.setAllSelected(false);
        zgradaFilter.setAllSelected(false);
        salaFilter.setAllSelected(false);
        rezervacijaFilter.setAllSelected(false);
    }

    private void filtriraj() {
        if (isInitializing) return;

        List<Integer> predmetIds = predmetFilter.getCheckedItems().stream().map(p -> ((model.Predmet) p).getId()).collect(Collectors.toList());
        List<Integer> nastavnikIds = nastavnikFilter.getCheckedItems().stream().map(n -> ((model.Nastavnik) n).getId()).collect(Collectors.toList());
        List<Integer> grupaIds = grupaFilter.getCheckedItems().stream().map(g -> ((model.Grupa) g).getId()).collect(Collectors.toList());
        List<Integer> semestarIds = semestarFilter.getCheckedItems().stream().map(s -> ((model.Semestar) s).getId()).collect(Collectors.toList());
        List<TipGrupe> tipoviCasa = tipCasaFilter.getCheckedItems().stream().map(t -> (TipGrupe) t).collect(Collectors.toList());
        List<Integer> godinaIds = godinaFilter.getCheckedItems().stream().map(g -> (Integer) g).collect(Collectors.toList());
        List<Integer> usmjerenjeIds = usmjerenjeFilter.getCheckedItems().stream().map(u -> ((model.Usmjerenje) u).getId()).collect(Collectors.toList());
        List<Integer> zgradaIds = zgradaFilter.getCheckedItems().stream().map(z -> ((model.Zgrada) z).getId()).collect(Collectors.toList());
        List<Integer> salaIds = salaFilter.getCheckedItems().stream().map(s -> ((model.Sala) s).getId()).collect(Collectors.toList());
        List<String> odabraneSvrhe = rezervacijaFilter.getCheckedItems().stream()
                .map(Object::toString)
                .collect(Collectors.toList());

        boolean scheduleFiltersOn = !predmetIds.isEmpty() || !grupaIds.isEmpty() || !semestarIds.isEmpty() || !tipoviCasa.isEmpty() || !godinaIds.isEmpty() || !usmjerenjeIds.isEmpty();
        boolean reservationFiltersOn = !odabraneSvrhe.isEmpty();

        List<Object> sviTermini = new ArrayList<>();
        if(scheduleFiltersOn && !reservationFiltersOn) {
            List<Raspored> filtriraniPoKriterijima = service.filtrirajPoKombinaciji(
                    predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa,
                    godinaIds, usmjerenjeIds, zgradaIds, salaIds
            );
            sviTermini.addAll(filtriraniPoKriterijima);
        }
        else if(!scheduleFiltersOn && reservationFiltersOn) {
            List<Rezervacija> filtriraneRezervacije = service.filtrirajRezervacije(odabraneSvrhe, nastavnikIds, zgradaIds, salaIds);
            sviTermini.addAll(filtriraneRezervacije);
        } else {
            List<Raspored> filtriraniCasovi = service.filtrirajPoKombinaciji(
                    predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa,
                    godinaIds, usmjerenjeIds, zgradaIds, salaIds
            );
            List<Rezervacija> filtriraneRezervacije = service.filtrirajRezervacije(
                    odabraneSvrhe, nastavnikIds, zgradaIds, salaIds
            );
            sviTermini.addAll(filtriraniCasovi);
            sviTermini.addAll(filtriraneRezervacije);
        }
        LocalDate pocetakSedmice = this.trenutniPocetniDatumSedmice;
        LocalDate krajSedmice = pocetakSedmice.plusDays(6);

        List<Object> konacnoFiltrirani = sviTermini.stream()
                .filter(termin -> {
                    LocalDate datum;
                    if (termin instanceof Raspored) {
                        datum = ((Raspored) termin).getDatum();
                    } else if (termin instanceof Rezervacija) {
                        datum = ((Rezervacija) termin).getDatum();
                    } else {
                        return false;
                    }
                    return datum != null && !datum.isBefore(pocetakSedmice) && !datum.isAfter(krajSedmice);
                })
                .collect(Collectors.toList());

        refreshSchedule(konacnoFiltrirani);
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
                for (int i = 0; i < dani.length; i++) danToTermini.put(i, new ArrayList<>());

                for (Object r : this.trenutniTermini) {
                    int idx = -1;
                    if (r instanceof Raspored) {
                        idx = danIndex(((Raspored) r).getDan());
                    } else if (r instanceof Rezervacija) {
                        idx = ((Rezervacija) r).getDatum().getDayOfWeek().getValue() - 1;
                    }
                    if (idx != -1) danToTermini.get(idx).add(r);
                }

                for (int danIdx = 0; danIdx < dani.length; danIdx++) {
                    List<Object> termini = danToTermini.get(danIdx);
                    termini.sort(Comparator.comparing(t -> (t instanceof Raspored) ? ((Raspored) t).getVrijemePocetka() : ((Rezervacija) t).getVrijemePocetka()));

                    List<List<Object>> kolone = new ArrayList<>();
                    for (Object novi : termini) {
                        LocalTime noviPocetak = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemePocetka() : ((Rezervacija) novi).getVrijemePocetka();
                        boolean smjesten = false;
                        for (List<Object> kolona : kolone) {
                            if (kolona.isEmpty()) {
                                kolona.add(novi);
                                smjesten = true;
                                break;
                            }
                            Object zadnjiUKoloni = kolona.get(kolona.size() - 1);
                            LocalTime krajZadnjeg = (zadnjiUKoloni instanceof Raspored) ? ((Raspored) zadnjiUKoloni).getVrijemeKraja() : ((Rezervacija) zadnjiUKoloni).getVrijemeKraja();

                            if (!noviPocetak.isBefore(krajZadnjeg)) {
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
                    int totalKolona = kolone.size();
                    for (int colIdx = 0; colIdx < totalKolona; colIdx++) {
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
                                red3 = rez.getNastavnik().getUsername();
                                red4 = rez.getSala().getNaziv() + " (" + pocetak + "-" + kraj + ")";
                                tooltipText = String.format("<html><b>Svrha:</b> %s<br><b>Odgovorni:</b> %s<br><b>Lokacija:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                        red2, red3, rez.getSala().getNaziv(), pocetak, kraj);
                                background = tamnaTemaAktivna ? new Color(255, 165, 0) : new Color(255, 140, 0);
                            } else {
                                Raspored termin = (Raspored) terminObj;
                                pocetak = termin.getVrijemePocetka();
                                kraj = termin.getVrijemeKraja();
                                naslov = termin.getPredmet().getNaziv();
                                red2 = termin.getNastavnik().getUsername();
                                red3 = termin.getGrupa().getOznaka() + " / " + termin.getSala().getNaziv();
                                red4 = pocetak + "-" + kraj;
                                tooltipText = String.format("<html><b>Predmet:</b> %s<br><b>Nastavnik:</b> %s<br><b>Grupa:</b> %s<br><b>Sala:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                        naslov, red2, termin.getGrupa().getOznaka(), termin.getSala().getNaziv(), pocetak, kraj);
                                if(termin.getGrupa().getTip() == TipGrupe.PREDAVANJA)
                                    background = tamnaTemaAktivna ? new Color(255, 100, 100) : new Color(255, 125, 125);
                                else if(termin.getGrupa().getTip() == TipGrupe.AUDITORNE)
                                    background = tamnaTemaAktivna ? new Color(100, 150, 255) : new Color(120, 150, 255);
                                else
                                    background = tamnaTemaAktivna ? new Color(100, 220, 100) : new Color(125, 255, 125);

                            }

                            long startMin = ChronoUnit.MINUTES.between(pocetakRasporeda, pocetak);
                            long durMin = ChronoUnit.MINUTES.between(pocetak, kraj);
                            int x = HEADER_WIDTH + danIdx * colWidth + colIdx * (colWidth / totalKolona);
                            int y = HEADER_HEIGHT + (int) (startMin * pixelsPerMinute);
                            int w = colWidth / totalKolona;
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
                            label.setFont(new Font("SansSerif", Font.PLAIN, 10));
                            label.setForeground(bojaTeksta);
                            terminPanel.setBorder(new LineBorder(bojaBorderaTermina));
                            terminPanel.setBounds(x, y, w, h);
                            terminPanel.add(label, BorderLayout.CENTER);
                            add(terminPanel);
                            terminPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        }
                    }
                }

                // 3. Osvježi prikaz
                revalidate();
                repaint();
            });
        }

        private Raspored convertDTOToRaspored(RasporedDTO dto) {
            try {

                Raspored raspored = new Raspored();
                raspored.setDan(dto.getDan());
                raspored.setVrijemePocetka(dto.getVrijemePocetka());
                raspored.setVrijemeKraja(dto.getVrijemeKraja());
                raspored.setTipCasa(dto.getTipCasa());

                Predmet predmet = new Predmet();
                predmet.setId(dto.getPredmetId());
                predmet.setNaziv(dto.getNazivPredmeta());
                raspored.setPredmet(predmet);

                Sala sala = new Sala();
                sala.setId(dto.getSalaId());
                sala.setNaziv(dto.getNazivSale());
                raspored.setSala(sala);

                Grupa grupa = new Grupa();
                grupa.setOznaka(dto.getOznakaGrupe());
                grupa.setTip(dto.getGrupa().getTip());
                raspored.setGrupa(grupa);

                Nastavnik nastavnik = new Nastavnik();
                nastavnik.setUsername(dto.getUsernameNastavnika());
                raspored.setNastavnik(nastavnik);

                return raspored;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        private int danIndex(String dan) {
            for (int i = 0; i < dani.length; i++) if (dani[i].equalsIgnoreCase(dan)) return i;
            return -1;
        }
    }

    private static class CheckBoxList extends JPanel {
        private final Map<JCheckBox, Object> checkBoxes = new LinkedHashMap<>();

        public CheckBoxList(List<?> items) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            for (Object item : items) {
                JCheckBox cb = new JCheckBox(item.toString());
                checkBoxes.put(cb, item);
                add(cb);
            }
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
            removeAll();
            checkBoxes.clear();
            for (Object item : items) {
                JCheckBox cb = new JCheckBox(item.toString());
                checkBoxes.put(cb, item);
                add(cb);
            }
            revalidate();
            repaint();
        }
    }
}