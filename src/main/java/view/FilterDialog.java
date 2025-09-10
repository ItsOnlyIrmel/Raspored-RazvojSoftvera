package view;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class FilterDialog extends JDialog {
    private JCheckBox mineReservationsCheckBox;
    private JCheckBox allReservationsCheckBox;
    private JCheckBox showAllCheckBox;
    private JCheckBox mySubjectsCheckBox;

    public FilterDialog(JFrame parent, Runnable refreshCallback, Consumer<JCheckBox[]> checkboxesConsumer) {
        super(parent, "Filteri rasporeda", true);
        setLayout(new BorderLayout());

        JPanel checkPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        mineReservationsCheckBox = new JCheckBox("Moje rezervacije");
        allReservationsCheckBox = new JCheckBox("Sve rezervacije");
        showAllCheckBox = new JCheckBox("Prikaži raspored", true);
        mySubjectsCheckBox = new JCheckBox("Moji predmeti");

        ButtonGroup group = new ButtonGroup();
        group.add(mineReservationsCheckBox);
        group.add(allReservationsCheckBox);
        group.add(showAllCheckBox);
        group.add(mySubjectsCheckBox);

        checkPanel.add(mineReservationsCheckBox);
        checkPanel.add(allReservationsCheckBox);
        checkPanel.add(showAllCheckBox);
        checkPanel.add(mySubjectsCheckBox);

        JButton applyBtn = new JButton("Primijeni");
        applyBtn.addActionListener(e -> {
            refreshCallback.run();
            dispose();
        });

        add(checkPanel, BorderLayout.CENTER);
        add(applyBtn, BorderLayout.SOUTH);
        setSize(250, 200);
        setLocationRelativeTo(parent);

        // Pošalji referencu nazad NastavnikPanelu da može provjeriti koji je aktivan
        checkboxesConsumer.accept(new JCheckBox[]{mineReservationsCheckBox, allReservationsCheckBox, showAllCheckBox, mySubjectsCheckBox});
    }
}
