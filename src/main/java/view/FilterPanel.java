package view;

import javax.swing.*;
import java.awt.*;

public class FilterPanel extends JPanel {
    private JCheckBox mineReservationsCheckBox;
    private JCheckBox allReservationsCheckBox;
    private JCheckBox mySubjectsCheckBox; // showAllCheckBox je uklonjen

    public FilterPanel(Runnable refreshCallback) {
        setLayout(new GridLayout(1, 4, 10, 0));
        setBorder(BorderFactory.createTitledBorder("Filteri"));

        mineReservationsCheckBox = new JCheckBox("Moje rezervacije");
        allReservationsCheckBox = new JCheckBox("Sve rezervacije");
        mySubjectsCheckBox = new JCheckBox("Moji predmeti", true); // Postavljeno na 'true'

        ButtonGroup group = new ButtonGroup();
        group.add(mineReservationsCheckBox);
        group.add(allReservationsCheckBox);
        group.add(mySubjectsCheckBox);

        add(mineReservationsCheckBox);
        add(allReservationsCheckBox);
        add(mySubjectsCheckBox);

        
        mineReservationsCheckBox.addActionListener(e -> refreshCallback.run());
        allReservationsCheckBox.addActionListener(e -> refreshCallback.run());
        mySubjectsCheckBox.addActionListener(e -> refreshCallback.run());
    }


    public JCheckBox getMineReservationsCheckBox() {
        return mineReservationsCheckBox;
    }

    public JCheckBox getAllReservationsCheckBox() {
        return allReservationsCheckBox;
    }



    public JCheckBox getMySubjectsCheckBox() {
        return mySubjectsCheckBox;
    }
}