package view;
import view.NastavnikPanel.ReservationPanel;
import model.Nastavnik;
import service.NastavnikService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ReservationDialog extends JDialog {
    public ReservationDialog(JFrame parent, Nastavnik nastavnik, NastavnikService nastavnikService, Consumer<LocalDate> onReservationAdded, Supplier<LocalDate> pocetniDatumProvider) {
        super(parent, "Kreiraj Rezervaciju", true);
        setLayout(new BorderLayout());
        view.NastavnikPanel.ReservationPanel reservationPanel =
                new view.NastavnikPanel.ReservationPanel(nastavnik, nastavnikService, onReservationAdded, pocetniDatumProvider);
        add(reservationPanel, BorderLayout.CENTER);
        setSize(400, 350);
        setLocationRelativeTo(parent);
    }
}

