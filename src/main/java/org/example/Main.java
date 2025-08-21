package org.example;
import com.formdev.flatlaf.FlatLightLaf;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        new LoginFrame();
    }
}
