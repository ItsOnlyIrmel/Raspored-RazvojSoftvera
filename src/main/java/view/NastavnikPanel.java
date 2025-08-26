package view;

import controller.RezervacijaController;
import model.Nastavnik;
import model.Raspored;
import model.Rezervacija;
import service.IzvjestajGenerator;
import service.NastavnikService;
import service.ProdekanService;
import dto.RezervacijaDTO;
import util.JPAUtil;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class NastavnikPanel extends JPanel {
    private Nastavnik nastavnik;
    private NastavnikService nastavnikService;
    private ProdekanService prodekanService;
    private RezervacijaController rezervacijaController;

    private SchedulePanel schedulePanel;
    private JCheckBox mineReservationsCheckBox;
    private JCheckBox allReservationsCheckBox;

    private LocalDate trenutniPocetniDatumSedmice;
    private JLabel dateRangeLabel;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private JComboBox<Integer> godinaComboBox;
    private JComboBox<String> mjesecComboBox;
    private JComboBox<Integer> sedmicaComboBox;
    private JButton prikaziBtn;

    public NastavnikPanel(Nastavnik nastavnik, NastavnikService nastavnikService) {
        this.nastavnik = nastavnik;
        this.nastavnikService = nastavnikService;
        this.prodekanService = new ProdekanService();
        this.rezervacijaController = new RezervacijaController(this.nastavnikService, this.nastavnik.getId());

        this.trenutniPocetniDatumSedmice = LocalDate.now().with(DayOfWeek.MONDAY);

        setLayout(new BorderLayout());

        createSchedulePanel();

        JPanel datumControlsPanel = new JPanel();
        datumControlsPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        godinaComboBox = new JComboBox<>(new Integer[]{2019,2020,2021,2022,2023,2024,2025,2026});
        mjesecComboBox = new JComboBox<>(new String[]{"Januar", "Februar", "Mart", "April", "Maj", "Juni", "Juli", "August", "Septembar", "Oktobar", "Novembar", "Decembar"});
        sedmicaComboBox = new JComboBox<>();

        prikaziBtn = new JButton("Prikaži raspored");

        datumControlsPanel.add(new JLabel("Godina:"));
        datumControlsPanel.add(godinaComboBox);
        datumControlsPanel.add(new JLabel("Mjesec:"));
        datumControlsPanel.add(mjesecComboBox);
        datumControlsPanel.add(new JLabel("Sedmica:"));
        datumControlsPanel.add(sedmicaComboBox);
        datumControlsPanel.add(prikaziBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(datumControlsPanel, BorderLayout.NORTH);
        topPanel.add(schedulePanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton isprazniRezervacijeBtn = new JButton("🗑 Isprazni moje rezervacije");
        buttonPanel.add(isprazniRezervacijeBtn);

        isprazniRezervacijeBtn.addActionListener(e -> {
            int potvrda = JOptionPane.showConfirmDialog(
                    this,
                    "Da li ste sigurni da želite obrisati sve svoje rezervacije?",
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION
            );
            if (potvrda == JOptionPane.YES_OPTION) {
                try {
                    nastavnikService.obrisiSveRezervacijeZaNastavnika(nastavnik.getId());
                    refreshScheduleView();
                    JOptionPane.showMessageDialog(this, "Sve vaše rezervacije su uspješno obrisane.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Greška prilikom brisanja rezervacija: " + ex.getMessage());
                }
            }
        });

        JButton logoutBtn = new JButton("Odjavi se");
        buttonPanel.add(logoutBtn);

        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame());
            }
        });

        JToggleButton themeToggleBtn = new JToggleButton();
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        themeToggleBtn.setSelected(isDark);
        themeToggleBtn.setText(isDark ? "☀ Svijetla Tema" : "🌙 Tamna Tema");

        themeToggleBtn.addActionListener(e -> {
            try {
                if (themeToggleBtn.isSelected()) {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
                    themeToggleBtn.setText("☀ Svijetla Tema");
                } else {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                    themeToggleBtn.setText("🌙 Tamna Tema");
                }
                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                SwingUtilities.updateComponentTreeUI(topFrame);
                schedulePanel.postaviBojeZaTemu(themeToggleBtn.isSelected());
            } catch (Exception ex) {
                System.err.println("Greška prilikom promjene teme: " + ex.getMessage());
            }
        });
        buttonPanel.add(themeToggleBtn);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 12));

        createReservationTab(tabbedPane);
        createReportTab(tabbedPane);
        add(tabbedPane, BorderLayout.CENTER);

        godinaComboBox.addActionListener(e -> popuniSedmice((int) godinaComboBox.getSelectedItem(), mjesecComboBox.getSelectedIndex() + 1));
        mjesecComboBox.addActionListener(e -> popuniSedmice((int) godinaComboBox.getSelectedItem(), mjesecComboBox.getSelectedIndex() + 1));
        prikaziBtn.addActionListener(e -> prikaziRasporedZaOdabranuSedmicu());

        popuniSedmice(LocalDate.now().getYear(), LocalDate.now().getMonthValue());

        SwingUtilities.invokeLater(() -> {
            prikaziRasporedZaOdabranuSedmicu();
        });
    }

    private void popuniSedmice(int godina, int mjesec) {
        sedmicaComboBox.removeAllItems();
        LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);

        LocalDate prviPonedjeljak = prviDanMjeseca;
        while(prviPonedjeljak.getDayOfWeek() != DayOfWeek.MONDAY) {
            prviPonedjeljak = prviPonedjeljak.plusDays(1);
        }

        int brojacSedmica = 1;
        while (prviPonedjeljak.getMonthValue() == mjesec || (prviPonedjeljak.getMonthValue() != mjesec && prviPonedjeljak.with(DayOfWeek.MONDAY).getMonthValue() == mjesec)) {
            LocalDate krajSedmice = prviPonedjeljak.plusDays(5);
            if (krajSedmice.getMonthValue() == mjesec || prviPonedjeljak.getMonthValue() == mjesec) {
                sedmicaComboBox.addItem(brojacSedmica);
            }
            brojacSedmica++;
            prviPonedjeljak = prviPonedjeljak.plusWeeks(1);
        }
    }

    private void prikaziRasporedZaOdabranuSedmicu() {
        if (godinaComboBox.getSelectedItem() == null || mjesecComboBox.getSelectedItem() == null || sedmicaComboBox.getSelectedItem() == null) {
            return;
        }

        int godina = (int) godinaComboBox.getSelectedItem();
        int mjesec = mjesecComboBox.getSelectedIndex() + 1;
        int sedmica = (int) sedmicaComboBox.getSelectedItem();

        LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);
        LocalDate pocetakSedmice = prviDanMjeseca;
        while(pocetakSedmice.getDayOfWeek() != DayOfWeek.MONDAY) {
            pocetakSedmice = pocetakSedmice.plusDays(1);
        }

        pocetakSedmice = pocetakSedmice.plusWeeks(sedmica - 1);
        this.trenutniPocetniDatumSedmice = pocetakSedmice;

        refreshScheduleView();
    }

    private void createSchedulePanel() {
        schedulePanel = new SchedulePanel(this.nastavnik);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("📅 Raspored časova"));
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);
        schedulePanel.setPreferredSize(new Dimension(800, 420));
    }

    private void createReservationTab(JTabbedPane tabbedPane) {
        JPanel reservationTab = new JPanel(new BorderLayout(10, 10));

        Consumer<LocalDate> onReservationAdded = (reservationDate) -> {
            if (!reservationDate.isBefore(trenutniPocetniDatumSedmice) && !reservationDate.isAfter(trenutniPocetniDatumSedmice.plusDays(6))) {
                refreshScheduleView();
            }
        };

        ReservationPanel reservationPanel = new ReservationPanel(
                this.nastavnik,
                nastavnikService,
                onReservationAdded
        );
        JScrollPane reservationScrollPane = new JScrollPane(reservationPanel);

        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filteri"));
        filterPanel.setAlignmentY(Component.TOP_ALIGNMENT);

        mineReservationsCheckBox = new JCheckBox("Moje rezervacije");
        allReservationsCheckBox = new JCheckBox("Sve rezervacije");

        ButtonGroup group = new ButtonGroup();
        group.add(mineReservationsCheckBox);
        group.add(allReservationsCheckBox);
        mineReservationsCheckBox.setSelected(true);

        mineReservationsCheckBox.addActionListener(e -> prikaziRasporedZaOdabranuSedmicu());
        allReservationsCheckBox.addActionListener(e -> prikaziRasporedZaOdabranuSedmicu());

        filterPanel.add(mineReservationsCheckBox);
        filterPanel.add(allReservationsCheckBox);

        JPanel creationPanel = new JPanel(new BorderLayout());
        creationPanel.add(filterPanel, BorderLayout.NORTH);
        creationPanel.add(reservationScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("Kreiraj Rezervaciju", creationPanel);
    }

    private void refreshScheduleView() {
        if (mineReservationsCheckBox.isSelected()) {
            loadMySchedule();
        } else {
            loadAllSchedule();
        }
    }

    JPanel inputPanel = new JPanel();
    String[] mjeseci = {
            "Januar", "Februar", "Mart", "April", "Maj", "Juni",
            "Juli", "August", "Septembar", "Oktobar", "Novembar", "Decembar"
    };
    JComboBox<String> mjesecCombo = new JComboBox<>(mjeseci);
    JTextField godinaField = new JTextField(String.valueOf(java.time.Year.now().getValue()), 6);

    private void createReportTab(JTabbedPane tabbedPane) {
        JPanel reportTab = new JPanel(new BorderLayout());
        reportTab.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        inputPanel.add(new JLabel("Mjesec:"));
        inputPanel.add(mjesecCombo);
        inputPanel.add(new JLabel("Godina:"));
        inputPanel.add(godinaField);

        reportTab.add(inputPanel, BorderLayout.NORTH);

        JButton reportButton = new JButton("Generiraj Izvještaj");

        reportButton.addActionListener(e -> generateMonthlyReport());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(reportButton);
        reportTab.add(buttonPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Generiraj Izvještaj", reportTab);
    }
    private int mjesecUBroj(String mjesecIme) {
        Map<String, Integer> mapa = new HashMap<>();
        mapa.put("Januar", 1);
        mapa.put("Februar", 2);
        mapa.put("Mart", 3);
        mapa.put("April", 4);
        mapa.put("Maj", 5);
        mapa.put("Juni", 6);
        mapa.put("Juli", 7);
        mapa.put("August", 8);
        mapa.put("Septembar", 9);
        mapa.put("Oktobar", 10);
        mapa.put("Novembar", 11);
        mapa.put("Decembar", 12);

        return mapa.getOrDefault(mjesecIme, 1);
    }
    private void generateMonthlyReport() {
        try {
            String mjesecString = (String) mjesecCombo.getSelectedItem();
            Integer mjesec = mjesecUBroj(mjesecString);
            int godina = Integer.parseInt(godinaField.getText().trim());

            List<Raspored> rasporedi = nastavnikService.getRasporedZaMjesec(nastavnik.getId(), mjesec, godina);
            List<Rezervacija> rezervacije = nastavnikService.getRezervacijeZaMjesec(nastavnik.getId(), mjesec, godina);

            String userHome = System.getProperty("user.home");
            String putanja = userHome + "/izvjestaj_" + nastavnik.getUsername() + "_" + mjesec + "_" + godina + ".pdf";

            IzvjestajGenerator.generisiIzvjestajPDF(rasporedi, rezervacije, putanja, String.valueOf(mjesec), godina);

            JOptionPane.showMessageDialog(this, "Izvještaj je uspješno generisan:\n" + putanja, "Izvještaj", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Unesite validne numeričke vrijednosti za mjesec i godinu.", "Greška", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Greška pri generisanju izvještaja:\n" + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void loadMySchedule() {
        List<Raspored> sviRasporedi = nastavnikService.getRasporedZaNastavnika(nastavnik.getId());

        List<Raspored> filtriraniRasporedi = sviRasporedi.stream()
                .filter(r -> r.getDatum() != null) // Filtriraj rasporede koji imaju datum
                .filter(r -> !r.getDatum().isBefore(trenutniPocetniDatumSedmice) && !r.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)))
                .collect(Collectors.toList());

        List<Raspored> ponavljajuciRasporedi = sviRasporedi.stream()
                .filter(r -> r.getDatum() == null) // Filtriraj ponavljajuće rasporede (bez datuma)
                .collect(Collectors.toList());

        // Spoji sve ponavljajuće termine i one sa specifičnim datumom koji se nalaze u odabranoj sedmici
        List<Raspored> finalniRasporedi = new ArrayList<>();
        finalniRasporedi.addAll(filtriraniRasporedi);
        finalniRasporedi.addAll(ponavljajuciRasporedi);

        List<Rezervacija> sveMojeRezervacije = rezervacijaController.getMojeRezervacije();
        List<Rezervacija> filtriraneRezervacije = sveMojeRezervacije.stream()
                .filter(rez -> !rez.getDatum().isBefore(trenutniPocetniDatumSedmice) && !rez.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)))
                .collect(Collectors.toList());

        schedulePanel.refreshWithAllSchedules(finalniRasporedi, filtriraneRezervacije);
    }

    private void loadAllSchedule() {
        List<Raspored> sviRasporedi = prodekanService.getSviTerminiRasporeda();

        List<Raspored> filtriraniRasporedi = sviRasporedi.stream()
                .filter(r -> r.getDatum() != null) // Filtriraj rasporede koji imaju datum
                .filter(r -> !r.getDatum().isBefore(trenutniPocetniDatumSedmice) && !r.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)))
                .collect(Collectors.toList());

        List<Raspored> ponavljajuciRasporedi = sviRasporedi.stream()
                .filter(r -> r.getDatum() == null) // Filtriraj ponavljajuće rasporede (bez datuma)
                .collect(Collectors.toList());

        // Spoji sve ponavljajuće termine i one sa specifičnim datumom koji se nalaze u odabranoj sedmici
        List<Raspored> finalniRasporedi = new ArrayList<>();
        finalniRasporedi.addAll(filtriraniRasporedi);
        finalniRasporedi.addAll(ponavljajuciRasporedi);

        List<Rezervacija> rezervacije = rezervacijaController.getSveRezervacije();
        List<Rezervacija> filtriraneRezervacije = rezervacije.stream()
                .filter(rez -> !rez.getDatum().isBefore(trenutniPocetniDatumSedmice) && !rez.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)))
                .collect(Collectors.toList());

        schedulePanel.refreshWithAllSchedules(finalniRasporedi, filtriraneRezervacije);
    }

    private void deleteOwnReservation(Integer reservationId) {
        Rezervacija rez = nastavnikService.findRezervacijaById(reservationId);
        if (rez == null || !rez.getNastavnik().getId().equals(nastavnik.getId())) {
            JOptionPane.showMessageDialog(this, "Ne možete obrisati rezervaciju koja nije vaša.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati rezervaciju?", "Potvrda", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = rezervacijaController.obrisiRezervaciju(reservationId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Rezervacija obrisana.");
                if (mineReservationsCheckBox.isSelected()) {
                    loadMySchedule();
                } else {
                    loadAllSchedule();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju rezervacije.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class SchedulePanel extends JPanel {
        private final Nastavnik loggedInNastavnik;
        private final String[] dani = {"PON", "UTO", "SRI", "CET", "PET", "SUB"};
        private final int HEADER_HEIGHT = 30;
        private final int HEADER_WIDTH = 80;
        private final int CELL_HEIGHT_PER_SLOT = 45;
        private final LocalTime pocetakRasporeda = LocalTime.parse("08:00");
        private final LocalTime krajRasporeda = LocalTime.parse("20:00");
        private Color pozadinaRasporeda = Color.WHITE;
        private Color bojaGridLinija = Color.LIGHT_GRAY;
        private Color bojaTeksta = Color.BLACK;
        private Color bojaSlotPozadine = new Color(210, 210, 210);
        private Color bojaDanaPozadine = new Color(230, 230, 230);
        private Color bojaBorderaTermina = Color.DARK_GRAY;
        private Color bojaHoverBorderaTermina = Color.BLACK;

        public SchedulePanel(Nastavnik nastavnik) {
            this.loggedInNastavnik = nastavnik;
            setLayout(null);
            setBackground(Color.WHITE);
            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    SwingUtilities.invokeLater(() -> {
                        removeAll();
                        nacrtajPrazanRaspored();
                        if (NastavnikPanel.this.mineReservationsCheckBox != null && NastavnikPanel.this.mineReservationsCheckBox.isSelected()) {
                            loadMySchedule();
                        } else {
                            loadAllSchedule();
                        }
                        revalidate();
                        repaint();
                    });
                }
            });
            nacrtajPrazanRaspored();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(bojaGridLinija);
            int startHour = 8;
            int endHour = 20;
            int numHours = endHour - startHour;
            int hourHeight = CELL_HEIGHT_PER_SLOT;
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
            if (tamnaTema) {
                pozadinaRasporeda = Color.BLACK;
                bojaGridLinija = Color.WHITE;
                bojaTeksta = Color.WHITE;
                bojaSlotPozadine = new Color(50, 50, 50);
                bojaDanaPozadine = new Color(70, 70, 70);
                bojaBorderaTermina = Color.WHITE;
                bojaHoverBorderaTermina = Color.WHITE;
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
            if (NastavnikPanel.this.mineReservationsCheckBox != null && NastavnikPanel.this.mineReservationsCheckBox.isSelected()) {
                loadMySchedule();
            } else {
                loadAllSchedule();
            }
        }

        private double getPixelsPerMinute() {
            long totalMinutes = ChronoUnit.MINUTES.between(pocetakRasporeda, krajRasporeda);
            int totalPixelHeight = (int) ChronoUnit.HOURS.between(pocetakRasporeda, krajRasporeda) * CELL_HEIGHT_PER_SLOT;
            return (double) totalPixelHeight / totalMinutes;
        }

        private void nacrtajPrazanRaspored() {
            removeAll();
            int panelWidth = getWidth() > 0 ? getWidth() : 800;
            int colWidth = (panelWidth - HEADER_WIDTH) / dani.length;
            int panelHeight = HEADER_HEIGHT + (int) ChronoUnit.HOURS.between(pocetakRasporeda, krajRasporeda) * CELL_HEIGHT_PER_SLOT;
            setPreferredSize(new Dimension(panelWidth, panelHeight));

            for (int i = 0; i < 12; i++) {
                int y = HEADER_HEIGHT + i * CELL_HEIGHT_PER_SLOT;
                JLabel slotLabel = new JLabel(LocalTime.of(8 + i, 0).toString() + "-" + LocalTime.of(9 + i, 0).toString(), SwingConstants.CENTER);
                slotLabel.setOpaque(true);
                slotLabel.setBackground(bojaSlotPozadine);
                slotLabel.setForeground(bojaTeksta);
                slotLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
                slotLabel.setBounds(0, y, HEADER_WIDTH, CELL_HEIGHT_PER_SLOT);
                add(slotLabel);
            }
            for (int i = 0; i < dani.length; i++) {
                int x = HEADER_WIDTH + i * colWidth;
                LocalDate dayDate = trenutniPocetniDatumSedmice.plusDays(i);
                JLabel danLabel = new JLabel("<html><center>" + dani[i] + "<br>" + dayDate.format(formatter) + "</center></html>", SwingConstants.CENTER);
                danLabel.setOpaque(true);
                danLabel.setBackground(bojaDanaPozadine);
                danLabel.setForeground(bojaTeksta);
                danLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
                danLabel.setBounds(x, 0, colWidth, HEADER_HEIGHT);
                add(danLabel);
            }
        }

        public void refreshWithAllSchedules(List<Raspored> rasporedi, List<Rezervacija> rezervacije) {
            removeAll();
            nacrtajPrazanRaspored();
            double pixelsPerMinute = getPixelsPerMinute();
            int panelWidth = getWidth();
            int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;

            Map<Integer, List<Object>> danToTermini = new HashMap<>();
            for (int i = 0; i < dani.length; i++) danToTermini.put(i, new ArrayList<>());

            for (Raspored r : rasporedi) {
                if (r.getDatum() != null) {
                    if (r.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)) || r.getDatum().isBefore(trenutniPocetniDatumSedmice)) {
                        continue;
                    }
                    int idx = r.getDatum().getDayOfWeek().getValue() - 1;
                    if (idx >= 0 && idx < dani.length) {
                        danToTermini.get(idx).add(r);
                    }
                } else {
                    int idx = danIndex(r.getDan());
                    if (idx != -1) {
                        danToTermini.get(idx).add(r);
                    }
                }
            }

            for (Rezervacija r : rezervacije) {
                int idx = r.getDatum().getDayOfWeek().getValue() - 1;
                if (idx >= 0 && idx < dani.length) {
                    danToTermini.get(idx).add(r);
                }
            }

            for (int danIdx = 0; danIdx < dani.length; danIdx++) {
                List<Object> termini = danToTermini.get(danIdx);
                termini.sort(Comparator.comparing(t -> {
                    if (t instanceof Raspored) return ((Raspored) t).getVrijemePocetka();
                    if (t instanceof Rezervacija) return ((Rezervacija) t).getVrijemePocetka();
                    return LocalTime.of(0, 0);
                }));
                List<List<Object>> kolone = new ArrayList<>();
                for (Object novi : termini) {
                    boolean smjesten = false;
                    LocalTime noviPocetak = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemePocetka() : ((Rezervacija) novi).getVrijemePocetka();
                    LocalTime noviKraj = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemeKraja() : ((Rezervacija) novi).getVrijemeKraja();
                    for (List<Object> kolona : kolone) {
                        boolean konflikt = false;
                        for (Object postojeci : kolona) {
                            LocalTime postojeciPocetak = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemePocetka() : ((Rezervacija) postojeci).getVrijemePocetka();
                            LocalTime postojeciKraj = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemeKraja() : ((Rezervacija) postojeci).getVrijemeKraja();
                            boolean sePreklapaju = !(noviPocetak.equals(postojeciKraj) || noviKraj.equals(postojeciPocetak)) &&
                                    noviPocetak.isBefore(postojeciKraj) && noviKraj.isAfter(postojeciPocetak);
                            if (sePreklapaju) {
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
                int totalKolona = kolone.size();
                for (int colIdx = 0; colIdx < totalKolona; colIdx++) {
                    for (Object terminObj : kolone.get(colIdx)) {
                        LocalTime pocetak, kraj;
                        String text;
                        Integer terminNastavnikId;
                        boolean isReservation = terminObj instanceof Rezervacija;
                        if (isReservation) {
                            Rezervacija rez = (Rezervacija) terminObj;
                            pocetak = rez.getVrijemePocetka();
                            kraj = rez.getVrijemeKraja();
                            text = String.format("<html><center><b>Rezervacija</b><br>%s<br>%s-%s</center></html>",
                                    rez.getSvrha(), rez.getVrijemePocetka(), rez.getVrijemeKraja());
                            terminNastavnikId = rez.getNastavnik().getId();
                        } else {
                            Raspored termin = (Raspored) terminObj;
                            pocetak = termin.getVrijemePocetka();
                            kraj = termin.getVrijemeKraja();
                            text = String.format("<html><center><b>%s</b><br>%s / %s<br>%s-%s</center></html>",
                                    termin.getPredmet().getNaziv(), termin.getGrupa().getOznaka(), termin.getSala().getNaziv(),
                                    termin.getVrijemePocetka(), termin.getVrijemeKraja());
                            terminNastavnikId = termin.getNastavnik().getId();
                        }
                        long startMin = ChronoUnit.MINUTES.between(pocetakRasporeda, pocetak.truncatedTo(ChronoUnit.MINUTES));
                        long durMin = ChronoUnit.MINUTES.between(pocetak.truncatedTo(ChronoUnit.MINUTES), kraj.truncatedTo(ChronoUnit.MINUTES));
                        int x = HEADER_WIDTH + danIdx * colWidth + colIdx * (colWidth / totalKolona);
                        int y = HEADER_HEIGHT + (int) (startMin * pixelsPerMinute);
                        int w = colWidth / totalKolona;
                        int h = (int) (durMin * pixelsPerMinute);
                        JPanel terminPanel = new JPanel(new BorderLayout());
                        Color background = isReservation ? new Color(255, 165, 0) : new Color(135, 206, 250); // Narandžasta i Svijetlo plava
                        terminPanel.setBackground(background);
                        terminPanel.setOpaque(true);
                        JLabel label = new JLabel(text, SwingConstants.CENTER);
                        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
                        label.setForeground(bojaTeksta);
                        terminPanel.setBorder(new LineBorder(bojaBorderaTermina));
                        terminPanel.setBounds(x, y, w, h);
                        terminPanel.add(label, BorderLayout.CENTER);
                        add(terminPanel);
                        terminPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                        terminPanel.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseEntered(MouseEvent e) {
                                terminPanel.setBorder(BorderFactory.createLineBorder(bojaHoverBorderaTermina, 2));
                            }
                            @Override
                            public void mouseExited(MouseEvent e) {
                                terminPanel.setBorder(new LineBorder(bojaBorderaTermina));
                            }
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                if (isReservation && Objects.equals(terminNastavnikId, loggedInNastavnik.getId())) {
                                    JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(NastavnikPanel.this), "Uredi rezervaciju", Dialog.ModalityType.APPLICATION_MODAL);
                                    dialog.setLayout(new FlowLayout());
                                    JButton obrisiBtn = new JButton("Obriši");
                                    obrisiBtn.addActionListener(ev -> {
                                        deleteOwnReservation(((Rezervacija) terminObj).getId());
                                        dialog.dispose();
                                    });
                                    dialog.add(obrisiBtn);
                                    dialog.pack();
                                    dialog.setLocationRelativeTo(NastavnikPanel.this);
                                    dialog.setVisible(true);
                                } else {
                                    JOptionPane.showMessageDialog(SchedulePanel.this,
                                            "Ne možete mijenjati ili brisati tuđe termine ili rezervacije.",
                                            "Pristup odbijen",
                                            JOptionPane.ERROR_MESSAGE);
                                }
                            }
                        });
                    }
                }
            }
            revalidate();
            repaint();
        }

        private int danIndex(String dan) {
            for (int i = 0; i < dani.length; i++) if (dani[i].equalsIgnoreCase(dan)) return i;
            return -1;
        }
    }

    private class ReservationPanel extends JPanel {
        private Nastavnik nastavnik;
        private NastavnikService nastavnikService;
        private Consumer<LocalDate> onReservationAdded;
        private JComboBox<String> salaComboBox;
        private JTextField datumField;
        private JTextField vrijemePocetkaField;
        private JTextField vrijemeKrajaField;
        private JTextArea svrhaTextArea;
        private JButton dodajRezervacijuBtn;

        public ReservationPanel(Nastavnik nastavnik, NastavnikService nastavnikService, Consumer<LocalDate> onReservationAdded) {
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
            List<model.Sala> sale = nastavnikService.getSveSale();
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

                model.Sala odabranaSala = nastavnikService.getSalaByNaziv(odabranaSalaNaziv);
                if (odabranaSala == null) {
                    JOptionPane.showMessageDialog(this, "Sala nije pronađena.", "Greška", JOptionPane.ERROR_MESSAGE);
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
                    onReservationAdded.accept(datum);
                } else {
                    JOptionPane.showMessageDialog(this, "Greška pri dodavanju rezervacije.", "Greška", JOptionPane.ERROR_MESSAGE);
                }

            } catch (DateTimeParseException dtpe) {
                JOptionPane.showMessageDialog(this, "Neispravan format datuma ili vremena. Očekivani format: YYYY-MM-DD i HH:mm.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

