package view;

import dto.RezervacijaDTO;
import model.Nastavnik;
import model.Sala;
import net.miginfocom.swing.MigLayout;
import service.NastavnikService;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;

import controller.RezervacijaController;
import model.*;
import service.IzvjestajGenerator;
import service.NastavnikService;
import service.ProdekanService;
import dto.RezervacijaDTO;
import util.JPAUtil;


import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;


public class NastavnikPanel extends JPanel {

    private Nastavnik nastavnik;
    private NastavnikService nastavnikService;
    private ProdekanService prodekanService;
    private RezervacijaController rezervacijaController;

    private SchedulePanel schedulePanel;
    private JPanel centralniPanel; // ovdje ćemo mijenjati panele (main menu <-> raspored)

    private LocalDate trenutniPocetniDatumSedmice;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    // Kontrole rasporeda
    private JComboBox<Integer> godinaComboBox;
    private JComboBox<String> mjesecComboBox;
    private JComboBox<Integer> sedmicaComboBox;
    private JButton prikaziBtn;

    private JToggleButton themeToggleBtn;



    public FilterPanel filterPanel;

    public NastavnikPanel(Nastavnik nastavnik, NastavnikService nastavnikService) {
        this.nastavnik = nastavnik;
        this.nastavnikService = nastavnikService;
        this.prodekanService = new ProdekanService();
        this.rezervacijaController = new RezervacijaController(this.nastavnikService, this.nastavnik.getId());
        this.trenutniPocetniDatumSedmice = LocalDate.now().with(DayOfWeek.MONDAY);
        this.godinaComboBox = new JComboBox<>();
        this.mjesecComboBox = new JComboBox<>();
        this.sedmicaComboBox = new JComboBox<>();
        this.filterPanel = new FilterPanel(this::refreshScheduleView);

        setLayout(new BorderLayout());

        //HEADER
        NastavnikHeaderPanel headerPanel = new NastavnikHeaderPanel(
                this::prikaziMainMenu,
                this::prikaziRasporedPanel
        );
        add(headerPanel, BorderLayout.NORTH);

        //  CENTRALNI PANEL (mijenja se)
        centralniPanel = new JPanel(new BorderLayout());
        add(centralniPanel, BorderLayout.CENTER);

        // Prvo prikažemo glavni meni
        createSchedulePanel();
        prikaziMainMenu();
    }

    private void prikaziStudentskiPanel() {
        centralniPanel.removeAll();


        Student student = new Student();

        StudentPanel studentPanel = new StudentPanel(student);

        centralniPanel.add(studentPanel, BorderLayout.CENTER);

        centralniPanel.revalidate();
        centralniPanel.repaint();
    }

    private void prikaziMainMenu() {
        centralniPanel.removeAll();

        NastavnikMainMenuPanel mainMenu = new NastavnikMainMenuPanel(
                this::prikaziRasporedPanel,
                this::otvoriReservationDialog,
                this::otvoriReportDialog,
                this::prikaziStudentskiPanel // Nova akcija
        );

        centralniPanel.add(mainMenu, BorderLayout.CENTER);
        centralniPanel.revalidate();
        centralniPanel.repaint();
    }

    private void prikaziRasporedPanel() {
        centralniPanel.removeAll();

        JPanel rasporedWrapper = new JPanel(new BorderLayout());

        // Kreiraj SchedulePanel
        schedulePanel = new SchedulePanel(nastavnik);

        //  Gornji panel sa datumima
        JPanel datumControlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        //  Dugme za promjenu teme
        themeToggleBtn = new JToggleButton();
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();

        themeToggleBtn.setSelected(isDark);
        themeToggleBtn.setText(isDark ? "☀ Svijetla Tema" : "Tamna Tema");

        themeToggleBtn.addActionListener(e -> {
            try {
                if (themeToggleBtn.isSelected()) {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
                    themeToggleBtn.setText("☀ Svijetla Tema");
                } else {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                    themeToggleBtn.setText("Tamna Tema");
                }

                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                SwingUtilities.updateComponentTreeUI(topFrame);

                // Ponovo postavi boje nakon update-a
                schedulePanel.postaviBojeZaTemu(themeToggleBtn.isSelected());
                recolorButtons(centralniPanel, themeToggleBtn.isSelected());

            } catch (Exception ex) {
                System.err.println("Greška prilikom promjene teme: " + ex.getMessage());
            }
        });

        godinaComboBox = new JComboBox<>(new Integer[]{2023, 2024, 2025, 2026});
        godinaComboBox.setSelectedIndex(0);
        mjesecComboBox = new JComboBox<>(new String[]{
                "Januar", "Februar", "Mart", "April", "Maj", "Juni",
                "Juli", "August", "Septembar", "Oktobar", "Novembar", "Decembar"
        });
        sedmicaComboBox = new JComboBox<>();
        prikaziBtn = new JButton("Prikaži raspored");

        datumControlsPanel.add(new JLabel("Godina:"));
        datumControlsPanel.add(godinaComboBox);
        datumControlsPanel.add(new JLabel("Mjesec:"));
        datumControlsPanel.add(mjesecComboBox);
        datumControlsPanel.add(new JLabel("Sedmica:"));
        datumControlsPanel.add(sedmicaComboBox);
        datumControlsPanel.add(prikaziBtn);
        datumControlsPanel.add(themeToggleBtn);
        rasporedWrapper.add(datumControlsPanel, BorderLayout.NORTH);

        // Panel sa filterima
        filterPanel = new FilterPanel(this::refreshScheduleView);

        rasporedWrapper.add(schedulePanel, BorderLayout.CENTER);
        rasporedWrapper.add(filterPanel, BorderLayout.SOUTH);

        centralniPanel.add(rasporedWrapper, BorderLayout.CENTER);
        centralniPanel.revalidate();
        centralniPanel.repaint();

        //  Eventi
        prikaziBtn.addActionListener(e -> prikaziRasporedZaOdabranuSedmicu());
        godinaComboBox.addActionListener(e -> popuniSedmice((int) godinaComboBox.getSelectedItem(), mjesecComboBox.getSelectedIndex() + 1));
        mjesecComboBox.addActionListener(e -> popuniSedmice((int) godinaComboBox.getSelectedItem(), mjesecComboBox.getSelectedIndex() + 1));

        //  popuni sedmice i prikazi trenutnu sedmicu
        popuniSedmice(LocalDate.now().getYear(), LocalDate.now().getMonthValue());
        SwingUtilities.invokeLater(this::prikaziRasporedZaOdabranuSedmicu);
        schedulePanel.postaviBojeZaTemu(isDark);

        // Primijeni boju na dugmad odmah
        recolorButtons(centralniPanel, isDark);
    }


    private void recolorButtons(Container container, boolean isDark) {
        Color fg = isDark ? Color.WHITE : Color.BLACK;

        UIManager.put("Button.foreground", fg);
        UIManager.put("ToggleButton.foreground", fg);

        for (Component c : container.getComponents()) {
            if (c instanceof JButton btn) {
                btn.setForeground(fg);
                btn.setContentAreaFilled(true);
                btn.setOpaque(true);
                btn.repaint();
            } else if (c instanceof JToggleButton toggle) {
                toggle.setForeground(fg);
                toggle.setOpaque(true);
                toggle.repaint();
            } else if (c instanceof Container nested) {
                recolorButtons(nested, isDark);
            }
        }
    }






    private void otvoriReservationDialog() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        // Pozivamo novi konstruktor sa samo 4 argumenta
        ReservationDialog dialog = new ReservationDialog(frame, nastavnik, nastavnikService,
                (datum) -> refreshScheduleView());
        dialog.setVisible(true);
    }

    private void otvoriReportDialog() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
        ReportDialog dialog = new ReportDialog(frame, this);
        dialog.setVisible(true);
    }

    public LocalDate getTrenutniPocetniDatumSedmice() {
        return this.trenutniPocetniDatumSedmice;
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

        // Start sedmice u mjesecu prema combo box-u
        LocalDate startOfWeek = prviDanMjeseca.with(WeekFields.of(Locale.getDefault()).weekOfMonth(), sedmica)
                .with(DayOfWeek.MONDAY);

        this.trenutniPocetniDatumSedmice = startOfWeek;

        refreshScheduleView();
    }


    private void createSchedulePanel() {
        schedulePanel = new SchedulePanel(this.nastavnik);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("📅 Raspored časova"));
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);
        schedulePanel.setPreferredSize(new Dimension(800, 420));
    }

    private void refreshScheduleView() {
        try {
            // ... (dio koda za datume ostaje isti) ...
            int godina = (godinaComboBox.getSelectedItem() != null)
                    ? (int) godinaComboBox.getSelectedItem()
                    : LocalDate.now().getYear();

            int mjesec = (mjesecComboBox.getSelectedIndex() >= 0)
                    ? mjesecComboBox.getSelectedIndex() + 1
                    : LocalDate.now().getMonthValue();

            if (sedmicaComboBox.getSelectedItem() == null) {
                popuniSedmice(godina, mjesec);
            }

            int odabranaSedmica = (sedmicaComboBox.getSelectedItem() != null)
                    ? (int) sedmicaComboBox.getSelectedItem()
                    : 1;

            LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);
            LocalDate prviPonedjeljak = prviDanMjeseca;
            while (prviPonedjeljak.getDayOfWeek() != DayOfWeek.MONDAY) {
                prviPonedjeljak = prviPonedjeljak.plusDays(1);
            }

            LocalDate startOfWeek = prviPonedjeljak.plusWeeks(odabranaSedmica - 1);
            this.trenutniPocetniDatumSedmice = startOfWeek;

            // Provjeravamo stanje checkboxova kroz 'filterPanel'
            if (filterPanel.getMineReservationsCheckBox().isSelected()) {
                loadMyReservationsOnly();
            } else if (filterPanel.getAllReservationsCheckBox().isSelected()) {
                loadAllReservationsOnly();
            } else if (filterPanel.getMySubjectsCheckBox().isSelected()) {
                loadMySubjectsOnly();
            } else { // Po defaultu, ili ako je showAllCheckBox označen
                loadAllSchedulesOnly(startOfWeek);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Greška pri osvježavanju rasporeda: " + e.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }




    /*
private void refreshScheduleView() {
    if (mineReservationsCheckBox == null || allReservationsCheckBox == null ||
            showAllCheckBox == null || mySubjectsCheckBox == null || schedulePanel == null) {
        return;
    }

    LocalDate trenutni = getTrenutniPocetniDatumSedmice();

    if (mineReservationsCheckBox.isSelected()) {
        loadMyReservationsOnly();
    } else if (allReservationsCheckBox.isSelected()) {
        loadAllReservationsOnly();
    } else if (mySubjectsCheckBox.isSelected()) {
        loadMySubjectsOnly();
    } else {
        loadAllSchedulesOnly(trenutni);
    }
}

*/


    JPanel inputPanel = new JPanel();
    String[] mjeseci = {
            "Januar", "Februar", "Mart", "April", "Maj", "Juni",
            "Juli", "August", "Septembar", "Oktobar", "Novembar", "Decembar"
    };
    JComboBox<String> mjesecCombo = new JComboBox<>(mjeseci);
    JTextField godinaField = new JTextField(String.valueOf(java.time.Year.now().getValue()), 6);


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
    //mjesecni izvjestaj
    public void generateMonthlyReport(int mjesec, int godina) {
        try {
            String mjesecString = switch (mjesec) {
                case 1 -> "Januar";
                case 2 -> "Februar";
                case 3 -> "Mart";
                case 4 -> "April";
                case 5 -> "Maj";
                case 6 -> "Juni";
                case 7 -> "Juli";
                case 8 -> "August";
                case 9 -> "Septembar";
                case 10 -> "Oktobar";
                case 11 -> "Novembar";
                case 12 -> "Decembar";
                default -> "Nepoznato";
            };

            List<Raspored> rasporedi = nastavnikService.getRasporedZaMjesece(nastavnik.getId(), mjesec, godina);
            List<Rezervacija> rezervacije = nastavnikService.getRezervacijeZaMjesec(nastavnik.getId(), mjesec, godina);

            // --- SORTIRANJE LISTA ---
            // Sortiranje rasporeda: prvo po datumu, zatim po vremenu početka
            rasporedi.sort(Comparator.comparing(Raspored::getDatum).thenComparing(Raspored::getVrijemePocetka));

            // Sortiranje rezervacija: prvo po datumu, zatim po vremenu početka
            rezervacije.sort(Comparator.comparing(Rezervacija::getDatum).thenComparing(Rezervacija::getVrijemePocetka));

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Sačuvaj izvještaj kao");
            fileChooser.setSelectedFile(new java.io.File("izvjestaj_" + nastavnik.getUsername() + "_" + mjesec + "_" + godina + ".pdf"));

            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();

                IzvjestajGenerator.generisiIzvjestajPDF(rasporedi, rezervacije,
                        fileToSave.getAbsolutePath(), mjesecString, godina);

                JOptionPane.showMessageDialog(this, "Izvještaj je uspješno generisan:\n"
                        + fileToSave.getAbsolutePath(), "Izvještaj", JOptionPane.INFORMATION_MESSAGE);

                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(fileToSave);
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Unesite validne numeričke vrijednosti za mjesec i godinu.",
                    "Greška", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Greška pri generisanju izvještaja:\n" + ex.getMessage(),
                    "Greška", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }


    //funkcije za panele
    private List<Rezervacija> getFilteredReservations(List<Rezervacija> reservations) {
        return reservations.stream()
                .filter(rez -> !rez.getDatum().isBefore(trenutniPocetniDatumSedmice) && !rez.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)))
                .collect(Collectors.toList());
    }

    private List<Raspored> getFilteredSchedules(List<Raspored> schedules) {
        List<Raspored> ponavljajuciRasporedi = schedules.stream()
                .filter(r -> r.getDatum() == null)
                .collect(Collectors.toList());

        List<Raspored> jednokratniRasporedi = schedules.stream()
                .filter(r -> r.getDatum() != null)
                .filter(r -> !r.getDatum().isBefore(trenutniPocetniDatumSedmice) && !r.getDatum().isAfter(trenutniPocetniDatumSedmice.plusDays(5)))
                .collect(Collectors.toList());

        List<Raspored> finalniRasporedi = new ArrayList<>();
        finalniRasporedi.addAll(jednokratniRasporedi);
        finalniRasporedi.addAll(ponavljajuciRasporedi);
        return finalniRasporedi;
    }

    private void loadAllSchedulesOnly() {
        List<Raspored> sviRasporedi = prodekanService.getSviTerminiRasporeda();
        List<Raspored> finalniRasporedi = getFilteredSchedules(sviRasporedi);
        List<Rezervacija> praznaListaRezervacija = new ArrayList<>();
        schedulePanel.refreshWithAllSchedules(finalniRasporedi, praznaListaRezervacija);
    }
/*
    private List<Raspored> getFilteredSchedulesBySemester(List<Raspored> schedules, LocalDate startOfWeek) {
        List<Raspored> filteredList = new ArrayList<>();

        LocalDate endOfWeek = startOfWeek.plusDays(6);

        for (Raspored pravilo : schedules) {
            // Provjerite da li pravilo ima semestar
            if (pravilo.getGrupa() == null || pravilo.getGrupa().getSemestar() == null) {
                continue; // Preskočite ako ne postoji informacija o semestru
            }

            // Dobijte granice semestra
            LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());
            LocalDate pocetakSemestra = graniceSemestra[0];
            LocalDate krajSemestra = graniceSemestra[1];

            // Provjerite da li se trenutna sedmica uopće preklapa sa semestrom
            if (startOfWeek.isAfter(krajSemestra) || endOfWeek.isBefore(pocetakSemestra)) {
                continue;
            }

            // Dobijte tačan datum za dan u sedmici
            DayOfWeek danPravila = konvertujDan(pravilo.getDan());
            LocalDate datumTermina = startOfWeek.with(danPravila);

            // Ako je taj datum unutar semestra, dodajte ga u listu
            if (!datumTermina.isBefore(pocetakSemestra) && !datumTermina.isAfter(krajSemestra)) {
                // Kreirajte "virtuelni" termin s datumom
                Raspored virtuelniTermin = new Raspored();
                virtuelniTermin.setDan(pravilo.getDan());
                virtuelniTermin.setVrijemePocetka(pravilo.getVrijemePocetka());
                virtuelniTermin.setVrijemeKraja(pravilo.getVrijemeKraja());
                virtuelniTermin.setTipCasa(pravilo.getTipCasa());
                virtuelniTermin.setGrupa(pravilo.getGrupa());
                virtuelniTermin.setSala(pravilo.getSala());
                virtuelniTermin.setNastavnik(pravilo.getNastavnik());
                virtuelniTermin.setPredmet(pravilo.getPredmet());
                virtuelniTermin.setAkademskaGodina(pravilo.getAkademskaGodina());
                virtuelniTermin.setDatum(datumTermina); // Ključno: dodajte datum!

                filteredList.add(virtuelniTermin);
            }
        }
        return filteredList;
    }
*/
private List<Raspored> getFilteredSchedulesBySemester(List<Raspored> schedules, LocalDate startOfWeek) {
    List<Raspored> filteredList = new ArrayList<>();
    LocalDate endOfWeek = startOfWeek.plusDays(6);

    for (Raspored pravilo : schedules) {
        if (pravilo.getGrupa() == null || pravilo.getGrupa().getSemestar() == null) continue;

        LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());
        LocalDate pocetakSemestra = graniceSemestra[0];
        LocalDate krajSemestra = graniceSemestra[1];

        // datum termina za taj dan u sedmici
        DayOfWeek danPravila = konvertujDan(pravilo.getDan());
        LocalDate datumTermina = startOfWeek.with(danPravila);

        // provjeri da li je datum u sedmici i unutar semestra
        if (!datumTermina.isBefore(startOfWeek) &&
                !datumTermina.isAfter(endOfWeek) &&
                !datumTermina.isBefore(pocetakSemestra) &&
                !datumTermina.isAfter(krajSemestra)) {

            Raspored virtuelniTermin = new Raspored();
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

            filteredList.add(virtuelniTermin);
        }
    }
    return filteredList;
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
        if (semestar.getBroj() % 2 != 0) { // Zimski
            pocetak = LocalDate.of(akademskaGodina, 10, 1);
            kraj = LocalDate.of(akademskaGodina + 1, 2, 1).with(TemporalAdjusters.lastDayOfMonth());
        } else { // Ljetni
            pocetak = LocalDate.of(akademskaGodina + 1, 3, 1);
            kraj = LocalDate.of(akademskaGodina + 1, 9, 30);
        }
        return new LocalDate[]{pocetak, kraj};
    }
    private String mapirajDan(DayOfWeek dan) {
        return switch (dan) {
            case MONDAY -> "PONEDJELJAK";
            case TUESDAY -> "UTORAK";
            case WEDNESDAY -> "SRIJEDA";
            case THURSDAY -> "ČETVRTAK";
            case FRIDAY -> "PETAK";
            case SATURDAY -> "SUBOTA";
            case SUNDAY -> "NEDJELJA";
        };
    }
    private List<Raspored> getFilteredSchedules(List<Raspored> schedules, LocalDate startOfWeek) {
        // Definiramo dane u sedmici na osnovu početnog datuma sedmice
        Set<String> daniUSedmici = startOfWeek.datesUntil(startOfWeek.plusDays(7))
                .map(LocalDate::getDayOfWeek)
                .map(this::mapirajDan) // Pretpostavljam da imate ovu pomoćnu metodu
                .collect(Collectors.toSet());

        // Filtriramo stalne rasporede da se poklapaju s danima u sedmici
        return schedules.stream()
                .filter(r -> daniUSedmici.contains(r.getDan()))
                .collect(Collectors.toList());
    }

    private void loadAllSchedulesOnly(LocalDate trenutniPocetniDatumSedmice) {
        // Dohvatamo sve stalne rasporede iz baze
        List<Raspored> sviRasporedi = prodekanService.getSviTerminiRasporeda();

        // Filtriramo samo one koji se poklapaju s danima u trenutnoj sedmici
        List<Raspored> finalniRasporedi = getFilteredSchedulesBySemester(sviRasporedi, trenutniPocetniDatumSedmice);

        // Lista rezervacija je prazna jer ova metoda prikazuje samo stalne rasporede
        List<Rezervacija> praznaListaRezervacija = new ArrayList<>();

        // Osvježavamo UI s filtriranim rasporedima i praznom listom rezervacija
        schedulePanel.refreshWithAllSchedules(finalniRasporedi, praznaListaRezervacija);
    }
    private void loadMySubjectsOnly() {
        List<Raspored> mojiPredmeti = nastavnikService.getRasporedZaNastavnika(nastavnik.getId());
        // public LocalDate getTrenutniPocetniDatumSedmice() {
        //        return this.trenutniPocetniDatumSedmice;
        //    }
        LocalDate trenutni=getTrenutniPocetniDatumSedmice();
        List<Raspored> filtriraniPredmeti = getFilteredSchedulesBySemester(mojiPredmeti,trenutni);
        schedulePanel.refreshWithAllSchedules(filtriraniPredmeti, new ArrayList<>());
    }

    private void loadMyReservationsOnly() {
        List<Rezervacija> sveMojeRezervacije = rezervacijaController.getMojeRezervacije();
        List<Rezervacija> filtriraneRezervacije = getFilteredReservations(sveMojeRezervacije);
        schedulePanel.refreshWithAllSchedules(new ArrayList<>(), filtriraneRezervacije);
    }

    private void loadAllReservationsOnly() {
        List<Rezervacija> sveRezervacije = rezervacijaController.getSveRezervacije();
        List<Rezervacija> filtriraneRezervacije = getFilteredReservations(sveRezervacije);
        schedulePanel.refreshWithAllSchedules(new ArrayList<>(), filtriraneRezervacije);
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
                refreshScheduleView();
            } else {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju rezervacije.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    //PANEL za raspored
    private class SchedulePanel extends JPanel {
        private final Nastavnik loggedInNastavnik;
        private final String[] dani = {"PONEDJELJAK", "UTORAK", "SRIJEDA", "ČETVRTAK", "PETAK", "SUBOTA"};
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
                        refreshScheduleView();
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
            refreshScheduleView();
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

            /*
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
            */
            for (Raspored r : rasporedi) {
                int idx = danIndex(r.getDan());
                if (idx != -1) {
                    danToTermini.get(idx).add(r);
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
                        Color background;
                        boolean tamnaTema = com.formdev.flatlaf.FlatLaf.isLafDark();

                        if (isReservation) {
                            background = tamnaTema ? new Color(255, 165, 0) : new Color(255, 140, 0);                        } else {
                            Raspored termin = (Raspored) terminObj;

                            switch (termin.getTipCasa()) {
                                case TipGrupe.PREDAVANJA:
                                    background = tamnaTema ? new Color(255, 100, 100) : new Color(255, 125, 125);                                    break;
                                case TipGrupe.AUDITORNE:
                                    background = tamnaTema ? new Color(100, 150, 255) : new Color(120, 150, 255);                                    break;
                                case TipGrupe.LABORATORIJSKE:
                                    background = tamnaTema ? new Color(100, 220, 100) : new Color(125, 255, 125);                                    break;
                                default:
                                    background = Color.LIGHT_GRAY;
                                    break;
                            }
                        }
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
                                    otvoriDijalogZaUredjivanjeRezervacije((Rezervacija) terminObj);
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

        private void otvoriDijalogZaUredjivanjeRezervacije(Rezervacija rez) {
            // Provjera da li nastavnik smije mijenjati ovu rezervaciju
            if (!rez.getNastavnik().getId().equals(nastavnik.getId())) {
                JOptionPane.showMessageDialog(this, "Ne možete uređivati rezervaciju koja nije vaša.", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Uredi Rezervaciju", Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setSize(450, 300);
            dialog.setLayout(new BorderLayout(10, 10));

            JPanel panel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField svrhaField = new JTextField(rez.getSvrha());
            JComboBox<Sala> salaBox = new JComboBox<>();
            prodekanService.getSveSale().forEach(salaBox::addItem);
            salaBox.setSelectedItem(rez.getSala());

            JSpinner datumSpinner = new JSpinner(new SpinnerDateModel(java.sql.Date.valueOf(rez.getDatum()), null, null, java.util.Calendar.DAY_OF_MONTH));
            datumSpinner.setEditor(new JSpinner.DateEditor(datumSpinner, "dd.MM.yyyy"));

            JSpinner pocetakSpinner = new JSpinner(new SpinnerDateModel(java.sql.Time.valueOf(rez.getVrijemePocetka()), null, null, java.util.Calendar.MINUTE));
            pocetakSpinner.setEditor(new JSpinner.DateEditor(pocetakSpinner, "HH:mm"));

            JSpinner krajSpinner = new JSpinner(new SpinnerDateModel(java.sql.Time.valueOf(rez.getVrijemeKraja()), null, null, java.util.Calendar.MINUTE));
            krajSpinner.setEditor(new JSpinner.DateEditor(krajSpinner, "HH:mm"));

            panel.add(new JLabel("Svrha:"));
            panel.add(svrhaField);
            panel.add(new JLabel("Sala:"));
            panel.add(salaBox);
            panel.add(new JLabel("Datum:"));
            panel.add(datumSpinner);
            panel.add(new JLabel("Vrijeme početka:"));
            panel.add(pocetakSpinner);
            panel.add(new JLabel("Vrijeme kraja:"));
            panel.add(krajSpinner);

            JButton sacuvajBtn = new JButton("✔ Sačuvaj Izmjene");
            sacuvajBtn.addActionListener(e -> {
                try {
                    String novaSvrha = svrhaField.getText();
                    Sala novaSala = (Sala) salaBox.getSelectedItem();
                    Date noviDatumUtil = (Date) datumSpinner.getValue();
                    LocalDate noviDatum = new java.sql.Date(noviDatumUtil.getTime()).toLocalDate();

                    Date pocetakDate = (Date) pocetakSpinner.getValue();
                    LocalTime pocetak = pocetakDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
                    Date krajDate = (Date) krajSpinner.getValue();
                    LocalTime kraj = krajDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();

                    if (novaSala == null || novaSvrha.trim().isEmpty()) throw new RuntimeException("Sva polja moraju biti popunjena.");
                    if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) throw new RuntimeException("Vrijeme početka mora biti prije vremena kraja.");

                    RezervacijaDTO dto = new RezervacijaDTO();
                    dto.setId(rez.getId());
                    dto.setSvrha(novaSvrha);
                    dto.setDatum(noviDatum);
                    dto.setVrijemePocetka(pocetak);
                    dto.setVrijemeKraja(kraj);
                    dto.setSalaId(novaSala.getId());
                    dto.setNastavnikId(rez.getNastavnik().getId());

                    rezervacijaController.izmijeniRezervaciju(dto);
                        JOptionPane.showMessageDialog(dialog, "Rezervacija je uspješno ažurirana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                        refreshScheduleView();
                        dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton obrisiBtn = new JButton("🗑 Obriši Rezervaciju");
            obrisiBtn.setForeground(Color.RED);
            obrisiBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(dialog, "Da li ste sigurni da želite obrisati ovu rezervaciju?", "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        rezervacijaController.obrisiRezervaciju(rez.getId());
                        JOptionPane.showMessageDialog(dialog, "Rezervacija obrisana.");
                        refreshScheduleView();
                        dialog.dispose();
                    } catch(Exception ex) {
                        JOptionPane.showMessageDialog(dialog, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottomPanel.add(obrisiBtn);
            bottomPanel.add(sacuvajBtn);

            dialog.add(panel, BorderLayout.CENTER);
            dialog.add(bottomPanel, BorderLayout.SOUTH);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        }

    }
    //PANEL za rezervacije i funkcije ispod dole do kraja
    public static class ReservationPanel extends JPanel {
        private Nastavnik nastavnik;
        private NastavnikService nastavnikService;
        private Consumer<LocalDate> onReservationAdded;

        // --- NOVE UI KOMPONENTE ---
        private JDatePickerImpl datePicker; // Umjesto JSpinner-a za datum
        private JSpinner vrijemePocetkaSpinner; // Umjesto JTextField-a
        private JSpinner vrijemeKrajaSpinner;   // Umjesto JTextField-a

        private JComboBox<String> salaComboBox;
        private JComboBox<String> svrhaBox;
        private JButton dodajRezervacijuBtn;

        public ReservationPanel(Nastavnik nastavnik, NastavnikService nastavnikService, Consumer<LocalDate> onReservationAdded) {
            this.nastavnik = nastavnik;
            this.nastavnikService = nastavnikService;
            this.onReservationAdded = onReservationAdded;
            setupUI();
            loadSale();
        }

        private void setupUI() {
            setLayout(new GridBagLayout());
            setBorder(BorderFactory.createTitledBorder("Kreiraj Rezervaciju"));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            // --- ODABIR DATUMA (JDatePicker) ---
            UtilDateModel model = new UtilDateModel();
            model.setSelected(true); // Današnji datum je selektovan
            Properties p = new Properties();
            p.put("text.today", "Danas");
            p.put("text.month", "Mjesec");
            p.put("text.year", "Godina");
            JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
            datePicker = new JDatePickerImpl(datePanel, new DateLabelFormatter());

            // --- ODABIR VREMENA (JSpinner sa listom) ---
            List<String> timeSlots = generateTimeSlots(15); // Generiše termine na svakih 15 min
            SpinnerListModel pocetakModel = new SpinnerListModel(timeSlots);
            SpinnerListModel krajModel = new SpinnerListModel(timeSlots);
            vrijemePocetkaSpinner = new JSpinner(pocetakModel);
            vrijemeKrajaSpinner = new JSpinner(krajModel);
            vrijemePocetkaSpinner.setValue("08:00"); // Početna vrijednost
            vrijemeKrajaSpinner.setValue("10:00");   // Početna vrijednost

            // Ostale komponente
            salaComboBox = new JComboBox<>();
            String[] opcije = { "Nadoknada", "Simpozij", "Odbrana diplomskog rada", "Seminar", "Other"};
            svrhaBox = new JComboBox<>(opcije);

            svrhaBox.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String odabrano = (String) svrhaBox.getSelectedItem();

                    if ("Other".equals(odabrano)) {
                        String customText = JOptionPane.showInputDialog(
                                SwingUtilities.getWindowAncestor(ReservationPanel.this),
                                "Unesite opis:",
                                "Nova svrha rezervacije", //OVDJE ide naslov prozora
                                JOptionPane.PLAIN_MESSAGE
                        );

                        if (customText != null && !customText.trim().isEmpty()) {
                            svrhaBox.insertItemAt(customText, svrhaBox.getItemCount() - 1);
                            svrhaBox.setSelectedItem(customText);
                        } else {
                            svrhaBox.setSelectedIndex(0);
                        }
                    }
                }
            });
            JScrollPane svrhaScrollPane = new JScrollPane(svrhaBox);
            dodajRezervacijuBtn = new JButton("Dodaj Rezervaciju");

            // Dodavanje komponenti na panel
            gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.EAST;
            add(new JLabel("Sala:"), gbc);
            gbc.gridy = 1; add(new JLabel("Datum:"), gbc);
            gbc.gridy = 2; add(new JLabel("Vrijeme početka:"), gbc);
            gbc.gridy = 3; add(new JLabel("Vrijeme kraja:"), gbc);
            gbc.gridy = 4; add(new JLabel("Svrha:"), gbc);

            gbc.gridx = 1; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
            add(salaComboBox, gbc);
            gbc.gridy = 1; add(datePicker, gbc);
            gbc.gridy = 2; add(vrijemePocetkaSpinner, gbc);
            gbc.gridy = 3; add(vrijemeKrajaSpinner, gbc);
            gbc.gridy = 4; add(svrhaBox, gbc);

            gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER; gbc.insets = new Insets(15, 5, 5, 5);
            add(dodajRezervacijuBtn, gbc);

            dodajRezervacijuBtn.addActionListener(e -> dodajRezervaciju());
        }

        private List<String> generateTimeSlots(int intervalUMinutama) {
            List<String> slots = new ArrayList<>();
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime time = LocalTime.of(8, 0);
            LocalTime endTime = LocalTime.of(20, 0);
            while (time.isBefore(endTime.plusMinutes(1))) {
                slots.add(time.format(timeFormatter));
                time = time.plusMinutes(intervalUMinutama);
            }
            return slots;
        }

        private void loadSale() {
            List<Sala> sale = nastavnikService.getSveSale();
            salaComboBox.removeAllItems();
            sale.forEach(s -> salaComboBox.addItem(s.getNaziv()));
        }

        // ... (sav kod prije) ...

        private void dodajRezervaciju() {
            try {
                // Čitanje vrijednosti iz novih komponenti
                java.util.Date selectedDate = (java.util.Date) datePicker.getModel().getValue();
                if (selectedDate == null) {
                    JOptionPane.showMessageDialog(this, "Odaberite datum.", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                LocalDate datum = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

                // **NOVA PROVJERA: Da li je odabrani dan nedjelja?**
                if (datum.getDayOfWeek() == DayOfWeek.SUNDAY) {
                    JOptionPane.showMessageDialog(this, "Nedjelja je neradan dan. Ne možete kreirati rezervaciju.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
                    return; // Prekini daljnje izvršavanje metode
                }

                LocalTime pocetak = LocalTime.parse((String) vrijemePocetkaSpinner.getValue());
                LocalTime kraj = LocalTime.parse((String) vrijemeKrajaSpinner.getValue());

                String svrha = (String) svrhaBox.getSelectedItem();
                String odabranaSalaNaziv = (String) salaComboBox.getSelectedItem();

                if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                    JOptionPane.showMessageDialog(this, "Vrijeme početka mora biti prije vremena kraja.", "Greška", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Sala odabranaSala = nastavnikService.getSalaByNaziv(odabranaSalaNaziv);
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
                    SwingUtilities.getWindowAncestor(this).dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Greška pri dodavanju rezervacije. Provjerite da li je termin ili sala zauzeta.", "Greška", JOptionPane.ERROR_MESSAGE);
                }

            } catch (DateTimeParseException dtpe) {
                JOptionPane.showMessageDialog(this, "Neispravan format vremena.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }

        // Pomoćna klasa za formatiranje datuma u JDatePicker-u
        public static class DateLabelFormatter extends JFormattedTextField.AbstractFormatter {
            private final String datePattern = "dd.MM.yyyy";
            private final SimpleDateFormat dateFormatter = new SimpleDateFormat(datePattern);

            @Override
            public Object stringToValue(String text) throws ParseException {
                return dateFormatter.parseObject(text);
            }

            @Override
            public String valueToString(Object value) throws ParseException {
                if (value != null) {
                    Calendar cal = (Calendar) value;
                    return dateFormatter.format(cal.getTime());
                }
                return "";
            }
        }
    }

}


