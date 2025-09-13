package view;


import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;


public class NastavnikHeaderPanel extends JPanel {


    public NastavnikHeaderPanel(Runnable showMainMenuAction, Runnable showScheduleAction) {
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        setBackground(new Color(60, 63, 65));

        Map<String, Runnable> buttonActions = new LinkedHashMap<>();
        buttonActions.put("GLAVNI MENI", showMainMenuAction);
        buttonActions.put("MOJ RASPORED", showScheduleAction);

        for (Map.Entry<String, Runnable> entry : buttonActions.entrySet()) {
            JButton button = createStyledButton(entry.getKey());
            // Kada se klikne dugme, izvrši se proslijeđena akcija
            button.addActionListener(e -> entry.getValue().run());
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