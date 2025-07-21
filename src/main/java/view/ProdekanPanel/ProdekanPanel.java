package view.ProdekanPanel;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import controller.*;
import dto.GrupaDTO;
import jakarta.persistence.EntityManager;
import mapper.GrupaMapper;
import model.Prodekan;
import util.JPAUtil;
import view.ProdekanPanel.ZgradeISalePanel;
import view.ProdekanPanel.PredmetiPanel;
import view.ProdekanPanel.TerminiIGrupePanel;
import view.ProdekanPanel.TerminiPanel;
import view.LoginFrame;
import view.ProdekanPanel.AkademskeGodineSemestriPanel;
import model.Raspored;
import service.ProdekanService;

public class ProdekanPanel extends JPanel {
    private final Prodekan prodekan;
    private final ProdekanService service;

    // Reference na panele (da možemo pozivati refresh)
    private ZgradeISalePanel zgradePanel;
    private PredmetiPanel predmetiPanel;
    private TerminiIGrupePanel grupePanel;
    private AkademskeGodineSemestriPanel akademskePanel;
    private TerminiPanel terminiPanel;
    private SchedulePanel schedulePanel;

    private final PredmetController predmetController;
    private final SemestarController semestarController;
    private final GrupaController grupaController;
    private final RasporedController rasporedController;
    private final ZgradaController zgradaController;
    private final SalaController salaController;

    public ProdekanPanel(Prodekan prodekan) {
        this.prodekan = prodekan;

        EntityManager em = JPAUtil.getEntityManager();
        this.service = new ProdekanService();
        this.predmetController = new PredmetController(service);
        this.semestarController = new SemestarController(service);
        this.grupaController = new GrupaController(service);
        this.rasporedController = new RasporedController(service);
        this.zgradaController = new ZgradaController(service);
        this.salaController = new SalaController(service);

        setLayout(new BorderLayout());

        schedulePanel = new SchedulePanel();
        schedulePanel.setBorder(BorderFactory.createTitledBorder("📅 Trenutni raspored"));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton isprazniBtn = new JButton("🗑️ Isprazni raspored");
        buttonPanel.add(isprazniBtn);

        isprazniBtn.addActionListener(e -> {
            int potvrda = JOptionPane.showConfirmDialog(
                    this,
                    "Da li ste sigurni da želite obrisati cijeli raspored?",
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION
            );

            if (potvrda == JOptionPane.YES_OPTION) {
                try {
                    service.obrisiSveTermine();
                    schedulePanel.refreshSchedule(service);
                    JOptionPane.showMessageDialog(this, "Raspored je uspješno obrisan.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Greška prilikom brisanja rasporeda: " + ex.getMessage());
                }
            }
        });

        JButton logoutBtn = new JButton("🔒 Odjavi se");
        buttonPanel.add(logoutBtn);

        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();

                SwingUtilities.invokeLater(() -> new LoginFrame());
            }
        });


        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(schedulePanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);


        zgradePanel = new ZgradeISalePanel(zgradaController, salaController);
        predmetiPanel = new PredmetiPanel(predmetController);
        grupePanel = new TerminiIGrupePanel(grupaController);
        akademskePanel = new AkademskeGodineSemestriPanel(semestarController);
        terminiPanel = new TerminiPanel(rasporedController, () -> schedulePanel.refreshSchedule(service));

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Zgrade i sale", zgradePanel);
        tabbedPane.addTab("Predmeti i usmjerenja", new JScrollPane(predmetiPanel));
        tabbedPane.addTab("Akademske godine i semestri", new JScrollPane(akademskePanel)); // sad je ovde
        tabbedPane.addTab("Grupe", new JScrollPane(grupePanel)); // promenjen naziv
        tabbedPane.addTab("Unos termina", new JScrollPane(terminiPanel));


        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            String selectedTitle = tabbedPane.getTitleAt(selectedIndex);

            switch (selectedTitle) {
                case "Zgrade i sale" -> zgradePanel.refresh();
                case "Predmeti i usmjerenja" -> predmetiPanel.refresh();
                case "Akademske godine i semestri" -> akademskePanel.refresh();
                case "Grupe" -> grupePanel.refresh();
                case "Unos termina" -> terminiPanel.refreshComboBoxes();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);
        schedulePanel.refreshSchedule(service);
    }

    private class SchedulePanel extends JPanel {

        private final String[] dani = { "PON", "UTO", "SRI", "CET", "PET", "SUB" };

        private final String[][] vremenskiSlotovi = {
                { "08:00", "09:30" },
                { "09:45", "11:15" },
                { "11:30", "13:00" },
                { "13:15", "14:45" },
                { "15:00", "16:30" },
                { "16:45", "18:15" },
                { "18:30", "20:00" }
        };

        private final Map<Point, JPanel> cellMap = new HashMap<>();

        public SchedulePanel() {
            setLayout(new GridBagLayout());
            nacrtajPrazanRaspored();
        }

        private void nacrtajPrazanRaspored() {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1;
            gbc.weighty = 1;

            removeAll();
            cellMap.clear();

            gbc.gridx = 0;
            gbc.gridy = 0;
            add(new JLabel(""), gbc);

            for (int i = 0; i < dani.length; i++) {
                gbc.gridx = i + 1;
                gbc.gridy = 0;
                JLabel danLabel = new JLabel("<html><center>" + dani[i] + "</center></html>", SwingConstants.CENTER);
                danLabel.setOpaque(true);
                danLabel.setBackground(new Color(230, 230, 230));
                danLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                danLabel.setPreferredSize(new Dimension(120, 30));
                add(danLabel, gbc);
            }

            for (int i = 0; i < vremenskiSlotovi.length; i++) {
                gbc.gridy = i + 1;
                gbc.gridx = 0;
                JLabel slotLabel = new JLabel(
                        "<html><div style='text-align:center;'>" +
                                vremenskiSlotovi[i][0] + "<br>" + vremenskiSlotovi[i][1] +
                                "</div></html>", SwingConstants.CENTER);
                slotLabel.setOpaque(true);
                slotLabel.setBackground(new Color(210, 210, 210));
                slotLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                slotLabel.setPreferredSize(new Dimension(80, 60));
                add(slotLabel, gbc);

                for (int j = 0; j < dani.length; j++) {
                    gbc.gridx = j + 1;

                    JPanel cell = new JPanel(new BorderLayout());
                    cell.setBackground(Color.WHITE);
                    cell.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                    cell.setPreferredSize(new Dimension(120, 60));

                    add(cell, gbc);
                    cellMap.put(new Point(j, i), cell);
                }
            }

            revalidate();
            repaint();
        }

        public void refreshSchedule(ProdekanService service) {
            for (JPanel cell : cellMap.values()) {
                cell.removeAll();
                cell.setBackground(Color.WHITE);
            }

            List<Raspored> termini = service.getSviTerminiRasporeda();
            for (Raspored r : termini) {
                int dan = danIndex(r.getDan());
                int red = vrijemeIndex(r.getVrijemePocetka());

                if (dan != -1 && red != -1) {
                    JPanel cell = cellMap.get(new Point(dan, red));
                    if (cell != null) {

                        GrupaDTO dto = GrupaMapper.toDTO(r.getGrupa());
                        Color boja = switch (dto.getTip()) {
                            case PREDAVANJA -> new Color(255, 200, 200);
                            case AUDITORNE -> new Color(198, 232, 255);
                            case LABORATORIJSKE -> new Color(200, 255, 200);
                        };
                        cell.setBackground(boja);
                        //cell.setBackground(new Color(198, 232, 255));

                        JPanel terminPanel = new JPanel(new GridLayout(4, 1));
                        terminPanel.setOpaque(false);
                        terminPanel.add(new JLabel(r.getGrupa().getPredmet().getNaziv(), SwingConstants.CENTER));
                        terminPanel.add(new JLabel(r.getSala().getZgrada().getNaziv() + " - " + r.getSala().getNaziv(), SwingConstants.CENTER));
                        terminPanel.add(new JLabel("Grupa: " + r.getGrupa().toString(), SwingConstants.CENTER));
                        terminPanel.add(new JLabel(r.getVrijemePocetka() + " - " + r.getVrijemeKraja(), SwingConstants.CENTER));

                        cell.add(terminPanel, BorderLayout.CENTER);
                    }
                }
            }

            revalidate();
            repaint();
        }

        private int danIndex(String dan) {
            for (int i = 0; i < dani.length; i++) {
                if (dani[i].equalsIgnoreCase(dan)) return i;
            }
            return -1;
        }

        private int vrijemeIndex(LocalTime vrijeme) {
            String vrijemeStr = vrijeme.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            for (int i = 0; i < vremenskiSlotovi.length; i++) {
                if (vremenskiSlotovi[i][0].equals(vrijemeStr)) return i;
            }
            return -1;
        }
    }
}

