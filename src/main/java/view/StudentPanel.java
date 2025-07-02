package view;

import model.Prodekan;
import model.Student;

import javax.swing.*;
import java.awt.*;

public class StudentPanel extends JFrame {
    private Student student;

    public StudentPanel(Student student) {
        this.student = student;
        setTitle("Student - Interaktivni raspored");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JLabel welcomeLabel = new JLabel("Dobrodošli, studentu " + student.getUsername(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        add(welcomeLabel);

        setVisible(true);
    }
}
