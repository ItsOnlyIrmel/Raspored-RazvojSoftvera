package view;

import javax.swing.*;
import java.awt.*;

public class FilterPanel extends JPanel {
    private JCheckBox mineReservationsCheckBox;
    private JCheckBox allReservationsCheckBox;
    private JCheckBox showAllCheckBox;
    private JCheckBox mySubjectsCheckBox;

    public FilterPanel(Runnable refreshCallback) {
        setLayout(new GridLayout(1, 4, 10, 0));
        setBorder(BorderFactory.createTitledBorder("Filteri"));

        mineReservationsCheckBox = new JCheckBox("Moje rezervacije");
        allReservationsCheckBox = new JCheckBox("Sve rezervacije");
        showAllCheckBox = new JCheckBox("Prikaži raspored", true);
        mySubjectsCheckBox = new JCheckBox("Moji predmeti");

        ButtonGroup group = new ButtonGroup();
        group.add(mineReservationsCheckBox);
        group.add(allReservationsCheckBox);
        group.add(showAllCheckBox);
        group.add(mySubjectsCheckBox);

        add(mineReservationsCheckBox);
        add(allReservationsCheckBox);
        //add(showAllCheckBox);
        add(mySubjectsCheckBox);

        // Slušamo svaku promjenu i odmah refresujemo raspored
        mineReservationsCheckBox.addActionListener(e -> refreshCallback.run());
        allReservationsCheckBox.addActionListener(e -> refreshCallback.run());
        showAllCheckBox.addActionListener(e -> refreshCallback.run());
        mySubjectsCheckBox.addActionListener(e -> refreshCallback.run());
    }

    // Dodajemo gettere za svaki checkbox
    public JCheckBox getMineReservationsCheckBox() {
        return mineReservationsCheckBox;
    }

    public JCheckBox getAllReservationsCheckBox() {
        return allReservationsCheckBox;
    }

    public JCheckBox getShowAllCheckBox() {
        return showAllCheckBox;
    }

    public JCheckBox getMySubjectsCheckBox() {
        return mySubjectsCheckBox;
    }
}