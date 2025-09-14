package view;

import model.Nastavnik;
import service.NastavnikService;
import view.NastavnikPanel.ReservationPanel;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ReservationDialog extends JDialog {

    // IZMJENA: Konstruktor sada prima samo 3 argumenta, jer 'pocetniDatumProvider' više nije potreban.
    public ReservationDialog(JFrame parent, Nastavnik nastavnik, NastavnikService nastavnikService, Consumer<LocalDate> onReservationAdded) {
        super(parent, "Kreiraj Rezervaciju", true);
        setLayout(new BorderLayout());

        // IZMJENA: Pozivamo novi konstruktor ReservationPanel-a
        ReservationPanel reservationPanel = new ReservationPanel(nastavnik, nastavnikService, onReservationAdded);

        add(reservationPanel, BorderLayout.CENTER);
        pack(); // pack() je bolji od setSize() jer automatski postavlja veličinu
        setLocationRelativeTo(parent);
    }
}