package view.ProdekanPanel;

import controller.RasporedController;
import service.ProdekanService;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.DayOfWeek;

public class ScheduleViewPanel extends JPanel {

    private final ProdekanPanel parentPanel;
    private final ProdekanService service;
    private SchedulePanel schedulePanel;
    private LocalDate trenutniPocetniDatumSedmice;

    public ScheduleViewPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        this.service = parentPanel.getService();
        this.trenutniPocetniDatumSedmice = LocalDate.now().with(DayOfWeek.MONDAY);

        setLayout(new BorderLayout());
        setBackground(new Color(240, 240, 240));

        schedulePanel = new SchedulePanel(service);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("Trenutni raspored"));
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);

        // Kontrole za datum
        JPanel datumControlsPanel = new JPanel();
        datumControlsPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        JComboBox<Integer> godinaComboBox = new JComboBox<>(new Integer[]{2019, 2020, 2021, 2022, 2023, 2024, 2025, 2026});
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

        // Dugmad za raspored
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton isprazniBtn = new JButton("🗑 Isprazni raspored");
        JToggleButton themeToggleBtn = new JToggleButton();
        themeToggleBtn.setSelected(isDark);
        themeToggleBtn.setText(isDark ? "☀ Svijetla Tema" : "Tamna Tema");

        buttonPanel.add(isprazniBtn);
        buttonPanel.add(themeToggleBtn);

        JButton backButton = new JButton("Nazad na Meni");
        buttonPanel.add(backButton);
        backButton.addActionListener(e -> parentPanel.showPanel(new MainMenuPanel(parentPanel)));

        // Sastavljanje panela
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(datumControlsPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(schedulePanel, BorderLayout.CENTER);

        // Listeners za kontrolu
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
                schedulePanel.postaviBojeZaTemu(themeToggleBtn.isSelected());
            } catch (Exception ex) {
                System.err.println("Greška prilikom promjene teme: " + ex.getMessage());
            }
        });

        Runnable popuniSedmice = () -> {
            sedmicaComboBox.removeAllItems();
            int godina = (int) godinaComboBox.getSelectedItem();
            int mjesec = mjesecComboBox.getSelectedIndex() + 1;
            LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);
            LocalDate prviPonedjeljak = prviDanMjeseca;
            while (prviPonedjeljak.getDayOfWeek() != DayOfWeek.MONDAY) {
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
            while (pocetakSedmice.getDayOfWeek() != DayOfWeek.MONDAY) {
                pocetakSedmice = pocetakSedmice.plusDays(1);
            }
            pocetakSedmice = pocetakSedmice.plusWeeks(sedmica - 1);
            schedulePanel.refreshScheduleByDates(pocetakSedmice);
        };

        godinaComboBox.addActionListener(e -> popuniSedmice.run());
        mjesecComboBox.addActionListener(e -> popuniSedmice.run());
        prikaziBtn.addActionListener(e -> prikaziRasporedZaOdabranuSedmicu.run());

        popuniSedmice.run();

        SwingUtilities.invokeLater(() -> prikaziRasporedZaOdabranuSedmicu.run());
    }
}