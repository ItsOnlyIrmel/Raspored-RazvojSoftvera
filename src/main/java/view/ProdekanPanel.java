package view;

import model.Prodekan;
import javax.swing.*;
import java.awt.*;

public class ProdekanPanel extends JFrame {
    private Prodekan prodekan;

    public ProdekanPanel(Prodekan prodekan) {
        this.prodekan = prodekan;
        setTitle("Prodekan - Interaktivni raspored");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JLabel welcomeLabel = new JLabel("Dobrodošli, prodekane " + prodekan.getUsername(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        add(welcomeLabel);

        setVisible(true);
    }
}
