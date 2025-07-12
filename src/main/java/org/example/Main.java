package org.example;

import view.LoginFrame;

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
