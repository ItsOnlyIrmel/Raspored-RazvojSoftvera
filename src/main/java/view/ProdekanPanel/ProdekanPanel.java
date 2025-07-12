package view;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import main.java.view.ZgradeISalePanel;
import main.java.view.PredmetiPanel;
import main.java.view.TerminiIGrupePanel;
import main.java.view.TerminiPanel;
import main.java.view.AkademskeGodineSemestriPanel;
import model.Raspored;
import service.ProdekanService;

public class ProdekanPanel extends JPanel {
    private final ProdekanService service;

    // Reference na panele (da možemo pozivati refresh)
    private ZgradeISalePanel zgradePanel;
    private PredmetiPanel predmetiPanel;
    private TerminiIGrupePanel grupePanel;
    private AkademskeGodineSemestriPanel akademskePanel;
    private TerminiPanel terminiPanel;
    private SchedulePanel schedulePanel;

    public ProdekanPanel(ProdekanService service) {
        this.service = service;
        setLayout(new BorderLayout());

        // 1️⃣ SchedulePanel koji se može refreshati
        schedulePanel = new SchedulePanel();
        schedulePanel.setBorder(BorderFactory.createTitledBorder("📅 Trenutni raspored"));

        // Panel za dugmad ispod rasporeda
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton isprazniBtn = new JButton("🗑️ Isprazni raspored");
        buttonPanel.add(isprazniBtn);

        // Akcija na klik dugmeta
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

        // Glavni gornji panel sa rasporedom i dugmetom
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(schedulePanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // 2️⃣ Kreiraj instance panela i dodaj ih u tabove
        zgradePanel = new ZgradeISalePanel(service);
        predmetiPanel = new PredmetiPanel(service);
        grupePanel = new TerminiIGrupePanel(service);
        akademskePanel = new AkademskeGodineSemestriPanel(service);
        terminiPanel = new TerminiPanel(service, () -> schedulePanel.refreshSchedule(service));

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("📦 Zgrade i sale", zgradePanel);
        tabbedPane.addTab("📚 Predmeti i usmjerenja", new JScrollPane(predmetiPanel));
        tabbedPane.addTab("🗓️ Akademske godine i semestri", new JScrollPane(akademskePanel)); // sad je ovde
        tabbedPane.addTab("👥 Grupe", new JScrollPane(grupePanel)); // promenjen naziv
        tabbedPane.addTab("➕ Unos termina", new JScrollPane(terminiPanel));


        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            String selectedTitle = tabbedPane.getTitleAt(selectedIndex);
        
            switch (selectedTitle) {
                case "📦 Zgrade i sale" -> zgradePanel.refresh();
                case "📚 Predmeti i usmjerenja" -> predmetiPanel.refresh();
                case "🗓️ Akademske godine i semestri" -> akademskePanel.refresh();
                case "👥 Grupe" -> grupePanel.refresh();
                case "➕ Unos termina" -> terminiPanel.refreshComboBoxes();
            }
        });
        
        // 4️⃣ Dodaj tabove u glavni panel (centar)
        add(tabbedPane, BorderLayout.CENTER);

        // 5️⃣ Prvi refresh rasporeda iz baze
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
    
            // Gornja lijeva prazna ćelija
            gbc.gridx = 0;
            gbc.gridy = 0;
            add(new JLabel(""), gbc);
    
            // Dani (naslovi kolona)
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
    
            // Satnice i prazne ćelije
            for (int i = 0; i < vremenskiSlotovi.length; i++) {
                gbc.gridy = i + 1;
    
                // Satnica (lijeva kolona)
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
    
                // Prazne ćelije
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
                        cell.setBackground(new Color(198, 232, 255));
    
                        JPanel terminPanel = new JPanel(new GridLayout(4, 1));
                        terminPanel.setOpaque(false);
                        terminPanel.add(new JLabel(r.getPredmet().getNaziv(), SwingConstants.CENTER));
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
    
