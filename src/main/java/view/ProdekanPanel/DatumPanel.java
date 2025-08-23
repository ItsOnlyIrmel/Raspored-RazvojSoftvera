package view.ProdekanPanel;

import javax.swing.*;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

public class DatumPanel extends JPanel {

    private ProdekanPanel prodekanPanel;
    private JComboBox<Integer> godinaComboBox;
    private JComboBox<String> mjesecComboBox;
    private JComboBox<Integer> sedmicaComboBox;

    public DatumPanel(ProdekanPanel prodekanPanel) {
        this.prodekanPanel = prodekanPanel;

        setLayout(new BorderLayout());

        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new FlowLayout(FlowLayout.LEFT));

        controlsPanel.add(new JLabel("Godina:"));
        godinaComboBox = new JComboBox<>(new Integer[]{2019,2020,2021,2022,2023,2024,2025,2026});
        controlsPanel.add(godinaComboBox);

        controlsPanel.add(new JLabel("Mjesec:"));
        mjesecComboBox = new JComboBox<>(new String[]{"Januar", "Februar", "Mart", "April", "Maj", "Juni", "Juli", "August", "Septembar", "Oktobar", "Novembar", "Decembar"});
        controlsPanel.add(mjesecComboBox);

        controlsPanel.add(new JLabel("Sedmica:"));
        sedmicaComboBox = new JComboBox<>();
        controlsPanel.add(sedmicaComboBox);

        JButton prikaziBtn = new JButton("Prikaži raspored");
        controlsPanel.add(prikaziBtn);

        add(controlsPanel, BorderLayout.NORTH);

        godinaComboBox.addActionListener(e -> popuniSedmice());
        mjesecComboBox.addActionListener(e -> popuniSedmice());

        prikaziBtn.addActionListener(e -> {
            prikaziRasporedZaOdabranuSedmicu();
        });

        popuniSedmice();
    }


    private void popuniGodine() {
        int trenutnaGodina = LocalDate.now().getYear();
        for (int i = trenutnaGodina - 2; i <= trenutnaGodina + 2; i++) {
            godinaComboBox.addItem(i);
        }
        godinaComboBox.setSelectedItem(trenutnaGodina);
    }

    private void popuniSedmice() {
        sedmicaComboBox.removeAllItems();
        int godina = (int) godinaComboBox.getSelectedItem();
        int mjesec = mjesecComboBox.getSelectedIndex() + 1;

        LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);
        int brojDanaUMjesecu = prviDanMjeseca.lengthOfMonth();


        LocalDate prviPonedjeljak = prviDanMjeseca;
        while(prviPonedjeljak.getDayOfWeek() != DayOfWeek.MONDAY) {
            prviPonedjeljak = prviPonedjeljak.plusDays(1);
        }

        int brojacSedmica = 1;
        while (prviPonedjeljak.getMonthValue() == mjesec) {
            sedmicaComboBox.addItem(brojacSedmica);
            brojacSedmica++;
            prviPonedjeljak = prviPonedjeljak.plusWeeks(1);
        }
    }

    private void prikaziRasporedZaOdabranuSedmicu() {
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

        prodekanPanel.refreshScheduleByDates(pocetakSedmice);
    }
}