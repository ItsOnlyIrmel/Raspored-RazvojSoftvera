package view;

import model.Nastavnik;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ReportDialog extends JDialog {
    private JComboBox<String> mjesecCombo;
    private JTextField godinaField;
    private final NastavnikPanel nastavnikPanel;

    public ReportDialog(JFrame parent, NastavnikPanel nastavnikPanel) {
        super(parent, "Generiši Izvještaj", true);
        this.nastavnikPanel = nastavnikPanel;

        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel();
        mjesecCombo = new JComboBox<>(new String[]{
                "Januar","Februar","Mart","April","Maj","Juni",
                "Juli","August","Septembar","Oktobar","Novembar","Decembar"
        });
        godinaField = new JTextField(String.valueOf(LocalDate.now().getYear()), 6);

        inputPanel.add(new JLabel("Mjesec:"));
        inputPanel.add(mjesecCombo);
        inputPanel.add(new JLabel("Godina:"));
        inputPanel.add(godinaField);

        JButton generateBtn = new JButton("Generiraj");
        generateBtn.addActionListener(e -> {
            try {
                String mjesecString = (String) mjesecCombo.getSelectedItem();
                int mjesec = mjesecUBroj(mjesecString);
                int godina = Integer.parseInt(godinaField.getText().trim());
                nastavnikPanel.generateMonthlyReport(mjesec, godina);
                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Unesite ispravnu godinu.",
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(inputPanel, BorderLayout.CENTER);
        add(generateBtn, BorderLayout.SOUTH);
        setSize(350, 150);
        setLocationRelativeTo(parent);
    }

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
}
