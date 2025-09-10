package view.ProdekanPanel;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class HeaderPanel extends JPanel {
    private final ProdekanPanel parentPanel;

    public HeaderPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        setBackground(new Color(60, 63, 65));

        Map<String, Class<? extends JPanel>> buttonMap = new LinkedHashMap<>();
        buttonMap.put("Glavni Meni", MainMenuPanel.class);
        buttonMap.put("Glavni raspored", ScheduleViewPanel.class);
        buttonMap.put("Upravljaj predmetima", PredmetiPanel.class);
        buttonMap.put("Upravljaj grupama", TerminiIGrupePanel.class);
        buttonMap.put("Upravljaj nastavnicima", UpravljanjeNastavnicimaPanel.class);
        buttonMap.put("Upravljaj semestrima", AkademskeGodineSemestriPanel.class);
        buttonMap.put("Upravljaj terminima", TerminiPanel.class);
        buttonMap.put("Upravljaj zgradama i salama", ZgradeISalePanel.class);

        for (Map.Entry<String, Class<? extends JPanel>> entry : buttonMap.entrySet()) {
            JButton button = createStyledButton(entry.getKey());
            button.addActionListener(e -> {
                try {
                    parentPanel.showPanel(entry.getValue().getConstructor(ProdekanPanel.class).newInstance(parentPanel));
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(parentPanel, "Greška pri prebacivanju panela.", "Greška", JOptionPane.ERROR_MESSAGE);
                }
            });
            add(button);
        }
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(75, 75, 75));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        return button;
    }
}