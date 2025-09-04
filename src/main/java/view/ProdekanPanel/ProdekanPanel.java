package view.ProdekanPanel;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.time.LocalDate;
import java.time.DayOfWeek;

import controller.*;
import jakarta.persistence.EntityManager;
import model.Prodekan;
import util.JPAUtil;
import view.LoginFrame;
import model.Raspored;
import service.ProdekanService;
import java.time.format.DateTimeParseException;


public class ProdekanPanel extends JPanel {
    private final Prodekan prodekan;
    private final ProdekanService service;

    private ZgradeISalePanel zgradePanel;
    private PredmetiPanel predmetiPanel;
    private TerminiIGrupePanel grupePanel;
    private AkademskeGodineSemestriPanel akademskePanel;
    private TerminiPanel terminiPanel;
    private SchedulePanel schedulePanel;

    private final PredmetController predmetController;
    private final SemestarController semestarController;
    private final GrupaController grupaController;
    private final RasporedController rasporedController;
    private final ZgradaController zgradaController;
    private final SalaController salaController;
    private final NastavnikController nastavnikController;

    private LocalDate trenutniPocetniDatumSedmice;

    public void refreshScheduleByDates(LocalDate startDate) {
        this.trenutniPocetniDatumSedmice = startDate;
        schedulePanel.refreshScheduleByDates(startDate);
    }

    public LocalDate getTrenutniPocetniDatumSedmice() {
        return trenutniPocetniDatumSedmice;
    }

    public SchedulePanel getSchedulePanel() {
        return schedulePanel;
    }


    public ProdekanPanel(Prodekan prodekan) {
        this.prodekan = prodekan;

        EntityManager em = JPAUtil.getEntityManager();
        this.service = new ProdekanService();
        this.predmetController = new PredmetController(service);
        this.semestarController = new SemestarController();
        this.grupaController = new GrupaController(service);
        this.rasporedController = new RasporedController(service);
        this.zgradaController = new ZgradaController(service);
        this.salaController = new SalaController(service);
        this.nastavnikController = new NastavnikController(service);

        this.trenutniPocetniDatumSedmice = LocalDate.of(2019, 1, 1);

        setLayout(new BorderLayout());

        schedulePanel = new SchedulePanel(service);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("Trenutni raspored"));
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);

        JPanel datumControlsPanel = new JPanel();
        datumControlsPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JComboBox<Integer> godinaComboBox = new JComboBox<>(new Integer[]{2019,2020,2021,2022,2023,2024,2025,2026});
        JComboBox<String> mjesecComboBox = new JComboBox<>(new String[]{"Januar", "Februar", "Mart", "April", "Maj", "Juni", "Juli", "August", "Septembar", "Oktobar", "Novembar", "Decembar"});
        JComboBox<Integer> sedmicaComboBox = new JComboBox<>();

        JButton prikaziBtn = new JButton("Prikaži raspored");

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
        JButton isprazniBtn = new JButton("🗑Isprazni raspored");
        buttonPanel.add(isprazniBtn);

        isprazniBtn.addActionListener(e -> {
            int potvrda = JOptionPane.showConfirmDialog(
                    this,
                    "Da li ste sigurni da želite obrisati cijeli raspored?",
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION
            );

            if (potvrda == JOptionPane.YES_OPTION) {
                try {
                    service.obrisiSveTermine();
                    schedulePanel.refreshSchedule();
                    JOptionPane.showMessageDialog(this, "Raspored je uspješno obrisan.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Greška prilikom brisanja rasporeda: " + ex.getMessage());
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
        boolean dark = com.formdev.flatlaf.FlatLaf.isLafDark();
        themeToggleBtn.setSelected(dark);
        themeToggleBtn.setText(dark ? "☀Svijetla Tema" : "Tamna Tema");

        themeToggleBtn.addActionListener(e -> {
            try {
                if (themeToggleBtn.isSelected()) {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
                    themeToggleBtn.setText("☀Svijetla Tema");
                } else {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                    themeToggleBtn.setText("Tamna Tema");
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
        JButton upravljajZgradamaBtn = new JButton("Upravljaj Zgradama i Salama");
// Dodajte ovo dugme na neko vidno mjesto, npr. u panel sa dugmadima na vrhu

        upravljajZgradamaBtn.addActionListener(e -> {
            // Kreiranje kontrolera
            ZgradaController zgradaCtrl = new ZgradaController(service);
            SalaController salaCtrl = new SalaController(service);

            // Kreiranje panela
            ZgradeISalePanel panel = new ZgradeISalePanel(zgradaCtrl, salaCtrl, this::osvjeziPrikazRasporeda);

            // Kreiranje i prikazivanje novog prozora (JDialog)
            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Upravljanje Zgradama i Salama", true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setSize(900, 600);
            dialog.add(panel);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
        buttonPanel.add(upravljajZgradamaBtn);

        JButton upravljajPredmetimaBtn = new JButton("Upravljaj Predmetima i Usmjerenjima");

        upravljajPredmetimaBtn.addActionListener(e -> {
            PredmetController pCtrl = new PredmetController(new ProdekanService());
            UsmjerenjeController uCtrl = new UsmjerenjeController();
            SemestarController sCtrl = new SemestarController();

            PredmetiPanel panel = new PredmetiPanel(pCtrl, uCtrl, sCtrl, this::osvjeziPrikazRasporeda);

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Upravljanje Predmetima i Usmjerenjima", true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setSize(1200, 700);
            dialog.add(panel);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
        buttonPanel.add(upravljajPredmetimaBtn);

        JButton upravljajGrupamaBtn = new JButton("Upravljaj Grupama");

        upravljajGrupamaBtn.addActionListener(e -> {
            GrupaController grupaCtrl = new GrupaController(new ProdekanService());
            ProdekanService service = new ProdekanService();

            TerminiIGrupePanel panel = new TerminiIGrupePanel(grupaCtrl, service);

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Upravljanje Grupama", true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setSize(800, 600);
            dialog.add(panel);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });

        buttonPanel.add(upravljajGrupamaBtn);
        JButton unosTerminaBtn = new JButton("📅 Novi Termin");

        unosTerminaBtn.addActionListener(e -> {
            RasporedController rasporedCtrl = new RasporedController(new ProdekanService());
            ProdekanService service = new ProdekanService();

            TerminiPanel panel = new TerminiPanel(rasporedCtrl, service, this::osvjeziPrikazRasporeda);

            JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Unos Novog Termina u Raspored", true);
            dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            dialog.setSize(1300, 700);
            dialog.add(panel);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        });
        buttonPanel.add(unosTerminaBtn);

        akademskePanel = new AkademskeGodineSemestriPanel(semestarController);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Zgrade i sale", zgradePanel);
        tabbedPane.addTab("Predmeti i usmjerenja", new JScrollPane(predmetiPanel));
        tabbedPane.addTab("Akademske godine i semestri", new JScrollPane(akademskePanel));
        tabbedPane.addTab("Grupe", new JScrollPane(grupePanel));
        tabbedPane.addTab("Unos termina", new JScrollPane(terminiPanel));

        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            String selectedTitle = tabbedPane.getTitleAt(selectedIndex);

            switch (selectedTitle) {
                case "Zgrade i sale" -> zgradePanel.refreshZgrade();
                case "Predmeti i usmjerenja" -> predmetiPanel.refreshSve();
                case "Akademske godine i semestri" -> akademskePanel.refresh();
                case "Grupe" -> grupePanel.refreshGrupeTable();
                case "Unos termina" -> terminiPanel.ucitajInicijalnePodatke();
            }
        });
        UpravljanjeNastavnicimaPanel nastavniciPanel = new UpravljanjeNastavnicimaPanel(nastavnikController, service);
        tabbedPane.addTab("Upravljanje Nastavnicima", null, nastavniciPanel, "Alati za dodavanje, izmjenu i brisanje nastavnika");


        add(tabbedPane, BorderLayout.CENTER);


        add(tabbedPane, BorderLayout.CENTER);

        Runnable popuniSedmice = () -> {
            sedmicaComboBox.removeAllItems();
            int godina = (int) godinaComboBox.getSelectedItem();
            int mjesec = mjesecComboBox.getSelectedIndex() + 1;
            LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);

            LocalDate prviPonedjeljak = prviDanMjeseca;
            while(prviPonedjeljak.getDayOfWeek() != DayOfWeek.MONDAY) {
                prviPonedjeljak = prviPonedjeljak.plusDays(1);
            }

            int brojacSedmica = 1;
            while (prviPonedjeljak.getMonthValue() == mjesec || (prviPonedjeljak.getMonthValue() == mjesec + 1 && prviPonedjeljak.getYear() == godina && prviPonedjeljak.with(DayOfWeek.MONDAY).getMonthValue() == mjesec)) {
                LocalDate krajSedmice = prviPonedjeljak.plusDays(5);
                if (krajSedmice.getMonthValue() == mjesec || prviPonedjeljak.getMonthValue() == mjesec) {
                    sedmicaComboBox.addItem(brojacSedmica);
                }
                brojacSedmica++;
                prviPonedjeljak = prviPonedjeljak.plusWeeks(1);
            }
        };

        Runnable prikaziRasporedZaOdabranuSedmicu = () -> {
            if (godinaComboBox.getSelectedItem() == null || mjesecComboBox.getSelectedItem() == null || sedmicaComboBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Odaberite godinu, mjesec i sedmicu.", "Greška", JOptionPane.ERROR_MESSAGE);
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

            refreshScheduleByDates(pocetakSedmice);
        };

        godinaComboBox.addActionListener(e -> popuniSedmice.run());
        mjesecComboBox.addActionListener(e -> popuniSedmice.run());
        prikaziBtn.addActionListener(e -> prikaziRasporedZaOdabranuSedmicu.run());

        popuniSedmice.run();

        SwingUtilities.invokeLater(() -> {
            prikaziRasporedZaOdabranuSedmicu.run();
        });

    }
    public void osvjeziPrikazRasporeda() {
        LocalDate pocetniDatum = this.trenutniPocetniDatumSedmice;

        if (pocetniDatum == null) {
            pocetniDatum = LocalDate.now().with(DayOfWeek.MONDAY);
        }

        refreshScheduleByDates(pocetniDatum);
    }
}

