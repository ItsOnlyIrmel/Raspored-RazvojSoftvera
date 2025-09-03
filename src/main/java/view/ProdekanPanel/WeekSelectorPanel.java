package view.ProdekanPanel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.Locale;
import java.util.function.Consumer;

public class WeekSelectorPanel extends JPanel {
    private final JComboBox<String> mjesecBox;
    private final JComboBox<String> sedmicaBox;
    private final JSpinner godinaSpinner;
    private final Consumer<LocalDate> onDateChange;
    private int odabranaGodina;

    public WeekSelectorPanel(int initialYear, Consumer<LocalDate> onDateChange) {
        this.odabranaGodina = initialYear;
        this.onDateChange = onDateChange;
        setLayout(new FlowLayout(FlowLayout.LEFT));

        godinaSpinner = new JSpinner(new SpinnerNumberModel(initialYear, 2020, 2040, 1));
        godinaSpinner.addChangeListener(e -> {
            this.odabranaGodina = (Integer) godinaSpinner.getValue();
            azurirajSedmice();
        });

        mjesecBox = new JComboBox<>();
        sedmicaBox = new JComboBox<>();

        for (Month month : Month.values()) {
            mjesecBox.addItem(month.getDisplayName(TextStyle.FULL, new Locale("bs", "BA")));
        }

        mjesecBox.addActionListener(e -> azurirajSedmice());
        sedmicaBox.addActionListener(e -> obavijestiOPromjeniDatuma());

        add(new JLabel("Godina:"));
        add(godinaSpinner);
        add(new JLabel("Mjesec:"));
        add(mjesecBox);
        add(new JLabel("Sedmica:"));
        add(sedmicaBox);

        mjesecBox.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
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