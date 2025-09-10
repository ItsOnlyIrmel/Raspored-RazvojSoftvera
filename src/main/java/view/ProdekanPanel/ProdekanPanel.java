package view.ProdekanPanel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.DayOfWeek;
import controller.*;
import jakarta.persistence.EntityManager;
import model.Prodekan;
import util.JPAUtil;
import service.ProdekanService;

public class ProdekanPanel extends JPanel {
    private final Prodekan prodekan;
    private final ProdekanService service;

    private final PredmetController predmetController;
    private final SemestarController semestarController;
    private final GrupaController grupaController;
    private final RasporedController rasporedController;
    private final ZgradaController zgradaController;
    private final SalaController salaController;
    private final NastavnikController nastavnikController;
    // DODAJTE OVAJ KOD
    private final UsmjerenjeController usmjerenjeController;

    private LocalDate trenutniPocetniDatumSedmice;
    private JPanel currentPanel;

    public ProdekanPanel(Prodekan prodekan) {
        this.prodekan = prodekan;

        EntityManager em = JPAUtil.getEntityManager();
        this.service = new ProdekanService();
        this.predmetController = new PredmetController(service);
        this.semestarController = new SemestarController();
        this.grupaController = new GrupaController(service);
        this.rasporedController = new RasporedController(service);
        this.zgradaController = new ZgradaController(service);
        this.salaController = new SalaController(service);
        this.nastavnikController = new NastavnikController(service);
        this.usmjerenjeController = new UsmjerenjeController();

        setLayout(new BorderLayout());

        showPanel(new MainMenuPanel(this));
    }

    public void showPanel(JPanel newPanel) {
        if (currentPanel != null) {
            this.remove(currentPanel);
        }
        this.currentPanel = newPanel;
        this.add(newPanel, BorderLayout.CENTER);
        this.revalidate();
        this.repaint();
    }

    public ProdekanService getService() {
        return service;
    }

    // Metode koje su potrebne ostalim panelima
    public void osvjeziPrikazRasporeda() {
        // Logika za osvježavanje prikaza, morat će se prebaciti u SchedulePanel
    }

    public PredmetController getPredmetController() { return predmetController; }
    public SemestarController getSemestarController() { return semestarController; }
    public GrupaController getGrupaController() { return grupaController; }
    public RasporedController getRasporedController() { return rasporedController; }
    public ZgradaController getZgradaController() { return zgradaController; }
    public SalaController getSalaController() { return salaController; }
    public NastavnikController getNastavnikController() { return nastavnikController; }
    // DODAJTE OVAJ KOD
    public UsmjerenjeController getUsmjerenjeController() { return usmjerenjeController; }

    public Prodekan getProdekan() { return prodekan; }
    public LocalDate getTrenutniPocetniDatumSedmice() { return trenutniPocetniDatumSedmice; }

    public void refreshScheduleByDates(LocalDate startDate) {
        this.trenutniPocetniDatumSedmice = startDate;
        // SchedulePanel.refreshScheduleByDates(startDate); // Ovo moramo proslijediti u SchedulePanel
    }
}