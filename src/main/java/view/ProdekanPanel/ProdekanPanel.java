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
        this.semestarController = new SemestarController(service);
        this.grupaController = new GrupaController(service);
        this.rasporedController = new RasporedController(service);
        this.zgradaController = new ZgradaController(service);
        this.salaController = new SalaController(service);

        this.trenutniPocetniDatumSedmice = LocalDate.now().with(DayOfWeek.MONDAY);

        setLayout(new BorderLayout());

        schedulePanel = new SchedulePanel(service);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("Trenutni raspored"));
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);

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

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(schedulePanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);


        zgradePanel = new ZgradeISalePanel(zgradaController, salaController, () -> {
            schedulePanel.refreshSchedule();
        });
        predmetiPanel = new PredmetiPanel(predmetController, () -> {
            schedulePanel.refreshSchedule();
        });
        grupePanel = new TerminiIGrupePanel(grupaController);
        akademskePanel = new AkademskeGodineSemestriPanel(semestarController);
        terminiPanel = new TerminiPanel(rasporedController, () -> schedulePanel.refreshSchedule(), this);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Zgrade i sale", zgradePanel);
        tabbedPane.addTab("Predmeti i usmjerenja", new JScrollPane(predmetiPanel));
        tabbedPane.addTab("Akademske godine i semestri", new JScrollPane(akademskePanel));
        tabbedPane.addTab("Grupe", new JScrollPane(grupePanel));
        tabbedPane.addTab("Unos termina", new JScrollPane(terminiPanel));

        // DatumPanel sada prima referencu na 'this'
        tabbedPane.addTab("Datum", new JScrollPane(new DatumPanel(this)));


        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            String selectedTitle = tabbedPane.getTitleAt(selectedIndex);

            switch (selectedTitle) {
                case "Zgrade i sale" -> zgradePanel.refresh();
                case "Predmeti i usmjerenja" -> predmetiPanel.refresh();
                case "Akademske godine i semestri" -> akademskePanel.refresh();
                case "Grupe" -> grupePanel.refresh();
                case "Unos termina" -> terminiPanel.refreshComboBoxes();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
        SwingUtilities.invokeLater(() -> {
            schedulePanel.refreshSchedule();
        });
    }
}
