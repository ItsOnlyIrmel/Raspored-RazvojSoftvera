package view;


import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Header panel za nastavnika, po uzoru na ProdekanHeaderPanel.
 * Prima akcije (Runnable) koje će se izvršiti na klik dugmeta.
 */
public class NastavnikHeaderPanel extends JPanel {

    // Konstruktor prima akcije koje treba izvršiti. Na ovaj način je panel
    // potpuno odvojen od logike glavnog prozora.
    public NastavnikHeaderPanel(Runnable showMainMenuAction, Runnable showScheduleAction) {
        setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        setBackground(new Color(60, 63, 65));

        Map<String, Runnable> buttonActions = new LinkedHashMap<>();
        buttonActions.put("Glavni Meni", showMainMenuAction);
        buttonActions.put("Moj Raspored", showScheduleAction);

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