package org.example;

import model.Prodekan;
import view.LoginFrame;
import view.ProdekanPanel;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        /*
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Prodekan GUI");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new ProdekanPanel(new Prodekan("demo", "pass")));
            frame.pack();
            frame.setVisible(true);
        });

         */

        new LoginFrame();
    }
}
