package view.ProdekanPanel;

import model.Semestar;
import model.Usmjerenje;
import service.ProdekanService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Consumer;

public class WeekSelectorPanel extends JPanel {
    private final JComboBox<String> mjesecBox;
    private final JComboBox<String> sedmicaBox;
    private final JSpinner godinaSpinner;
    private final Consumer<LocalDate> onDateChange;
    private JComboBox<Usmjerenje> usmjerenjeBox;
    private JComboBox<Semestar> semestarBox;
    private final ProdekanService service;
    private int odabranaGodina;
    private boolean isInitializing = true;

    public WeekSelectorPanel(int initialYear, ProdekanService service, Consumer<LocalDate> onDateChange) {
        this.odabranaGodina = initialYear;
        this.service = service;
        this.onDateChange = onDateChange;
        setLayout(new FlowLayout(FlowLayout.LEFT));

        godinaSpinner = new JSpinner(new SpinnerNumberModel(initialYear, 2020, 2040, 1));

        mjesecBox = new JComboBox<>();
        sedmicaBox = new JComboBox<>();
        usmjerenjeBox = new JComboBox<>();
        semestarBox = new JComboBox<>();

        for (Month month : Month.values()) {
            mjesecBox.addItem(month.getDisplayName(TextStyle.FULL, new Locale("bs", "BA")));
        }

        service.getSvaUsmjerenja().forEach(usmjerenjeBox::addItem);

        service.getSviSemestri().stream()
                .sorted(Comparator.comparing(Semestar::getBroj))
                .forEach(semestarBox::addItem);

        godinaSpinner.addChangeListener(e -> {
            if (isInitializing) return;
            this.odabranaGodina = (Integer) godinaSpinner.getValue();
            azurirajSedmice();
        });
        mjesecBox.addActionListener(e -> {
            if (isInitializing) return;
            azurirajSedmice();
        });
        sedmicaBox.addActionListener(e -> {
            if (isInitializing) return;
            obavijestiOPromjeniDatuma();
        });
        usmjerenjeBox.addActionListener(e -> {
            if (isInitializing) return;
            obavijestiOPromjeniDatuma();
        });
        semestarBox.addActionListener(e -> {
            if (isInitializing) return;
            obavijestiOPromjeniDatuma();
        });

        add(new JLabel("Godina:"));
        add(godinaSpinner);
        add(new JLabel("Mjesec:"));
        add(mjesecBox);
        add(new JLabel("Sedmica:"));
        add(sedmicaBox);
        add(new JLabel("Usmjerenje:")); add(usmjerenjeBox);
        add(new JLabel("Semestar:")); add(semestarBox);

        mjesecBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        usmjerenjeBox.setSelectedIndex(0);
        semestarBox.setSelectedIndex(0);
        this.isInitializing = false;
    }

    public Integer getSelectedUsmjerenjeId() {
        Usmjerenje u = (Usmjerenje) usmjerenjeBox.getSelectedItem();
        return (u != null) ? u.getId() : null;
    }

    public Integer getSelectedSemestarBroj() {
        Semestar s = (Semestar) semestarBox.getSelectedItem();
        return (s != null) ? s.getBroj() : null;
    }

    private void azurirajSedmice() {
        int mjesec = mjesecBox.getSelectedIndex() + 1;
        if (mjesec == 0) return;

        Object trenutnaSedmica = sedmicaBox.getSelectedItem();

        sedmicaBox.removeAllItems();
        LocalDate prviDan = LocalDate.of(odabranaGodina, mjesec, 1);
        LocalDate zadnjiDan = prviDan.withDayOfMonth(prviDan.lengthOfMonth());

        WeekFields weekFields = WeekFields.of(new Locale("bs", "BA"));
        int prvaSedmica = prviDan.get(weekFields.weekOfMonth());
        int zadnjaSedmica = zadnjiDan.get(weekFields.weekOfMonth());

        if(zadnjaSedmica < prvaSedmica) {
            zadnjaSedmica = Math.toIntExact(prviDan.range(weekFields.weekOfMonth()).getMaximum());
        }

        for (int i = prvaSedmica; i <= zadnjaSedmica; i++) {
            sedmicaBox.addItem("Sedmica " + i);
        }

        if (sedmicaBox.getItemCount() > 0) {
            sedmicaBox.setSelectedIndex(0);
        }

        sedmicaBox.setSelectedItem(trenutnaSedmica);
    }

    private void obavijestiOPromjeniDatuma() {
        if (sedmicaBox.getSelectedItem() == null || onDateChange == null) return;

        int mjesec = mjesecBox.getSelectedIndex() + 1;
        int sedmicaIndex = sedmicaBox.getSelectedIndex();

        LocalDate prviDanMjeseca = LocalDate.of(odabranaGodina, mjesec, 1);
        LocalDate prviDanPrveSedmice = prviDanMjeseca.with(WeekFields.of(new Locale("bs", "BA")).dayOfWeek(), 1);

        LocalDate pocetakOdabraneSedmice = prviDanPrveSedmice.plusWeeks(sedmicaIndex);

        onDateChange.accept(pocetakOdabraneSedmice);
    }

    public void setGodina(int godina) {
        this.odabranaGodina = godina;
        this.godinaSpinner.setValue(godina);
        azurirajSedmice();
    }
}