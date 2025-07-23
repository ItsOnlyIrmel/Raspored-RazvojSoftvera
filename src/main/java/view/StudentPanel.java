package view;

import controller.*;
import dto.GrupaDTO;
import dto.RasporedDTO;
import mapper.GrupaMapper;
import mapper.RasporedMapper;
import model.*;
import service.ProdekanService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemListener;
import java.time.LocalTime;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class StudentPanel extends JPanel {
    private final Student student;
    private final ProdekanService service;

    private SchedulePanel schedulePanel;

    // Kontroleri ako su potrebni (nisu direktno korišteni u filteru)
    private final PredmetController predmetController;
    private final Nastavnik nastavnikController;
    private final GrupaController grupaController;
    private final SemestarController semestarController;

    // Filter paneli za višestruki izbor
    private CheckBoxList predmetFilter;
    private CheckBoxList nastavnikFilter;
    private CheckBoxList grupaFilter;
    private CheckBoxList semestarFilter;
    private CheckBoxList tipCasaFilter;
    private CheckBoxList godinaFilter;
    private CheckBoxList usmjerenjeFilter;
    private CheckBoxList zgradaFilter;
    private CheckBoxList salaFilter;

    public StudentPanel(Student student) {
        this.service = new ProdekanService();
        this.student = student;
        this.predmetController = new PredmetController(service);
        this.nastavnikController = new Nastavnik();
        this.grupaController = new GrupaController(service);
        this.semestarController = new SemestarController(service);

        setLayout(new BorderLayout());

        schedulePanel = new SchedulePanel();
        schedulePanel.setBorder(BorderFactory.createTitledBorder("📅 Trenutni raspored"));

        // Panel za dugmad Logout, Resetuj filtere i Filtriraj
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton logoutBtn = new JButton("🔒 Odjavi se");
        buttonPanel.add(logoutBtn);
        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame());
            }
        });

        JButton resetujFiltereBtn = new JButton("↩️ Resetuj filtere");
        buttonPanel.add(resetujFiltereBtn);
        resetujFiltereBtn.addActionListener(e -> resetFilters());

        JButton filtrirajBtn = new JButton("🔍 Filtriraj");
        buttonPanel.add(filtrirajBtn);
        filtrirajBtn.addActionListener(e -> filtriraj());

        // Napravi filtere s checkbox listama
        JPanel filtersPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        filtersPanel.setBorder(BorderFactory.createTitledBorder("Filtriranje (više odabira moguće)"));

        predmetFilter = new CheckBoxList(service.getAllPredmeti().stream()
                .sorted(Comparator.comparing(p -> p.getNaziv()))
                .collect(Collectors.toList()));
        predmetFilter.setBorder(BorderFactory.createTitledBorder("Predmeti"));

//        predmetFilter.addItemListenerToCheckboxes(e -> {
//
//            List<Object> odabraniPredmeti = predmetFilter.getCheckedItems();
//
//            if (odabraniPredmeti.isEmpty()) {
//
//                grupaFilter.setItems(service.getSveGrupe());
//            } else {
//
//                List<Integer> predmetIds = odabraniPredmeti.stream()
//                        .map(p -> ((model.Predmet) p).getId())
//                        .collect(Collectors.toList());
//
//                List<model.Grupa> filtriraneGrupe = service.getGrupeZaPredmete(predmetIds);
//
//                grupaFilter.setItems(filtriraneGrupe);
//            }
//        });

        nastavnikFilter = new CheckBoxList(service.getSviNastavnici().stream()
                .sorted(Comparator.comparing(n -> n.getUsername()))
                .collect(Collectors.toList()));
        nastavnikFilter.setBorder(BorderFactory.createTitledBorder("Nastavnici"));

        grupaFilter = new CheckBoxList(service.getSveGrupe().stream()
                .sorted(Comparator.comparing(g -> g.getOznaka()))
                .collect(Collectors.toList()));
        grupaFilter.setBorder(BorderFactory.createTitledBorder("Grupe"));

        semestarFilter = new CheckBoxList(service.getSviSemestri().stream()
                .sorted(Comparator.comparing(s -> s.getNaziv()))
                .collect(Collectors.toList()));
        semestarFilter.setBorder(BorderFactory.createTitledBorder("Semestri"));

        tipCasaFilter = new CheckBoxList(Arrays.asList(TipGrupe.values()));
        tipCasaFilter.setBorder(BorderFactory.createTitledBorder("Tip časa"));

        godinaFilter = new CheckBoxList(service.getSveGodineStudija());
        godinaFilter.setBorder(BorderFactory.createTitledBorder("Godine studija"));

        usmjerenjeFilter = new CheckBoxList(service.getSvaUsmjerenja());
        usmjerenjeFilter.setBorder(BorderFactory.createTitledBorder("Usmjerenja"));

        zgradaFilter = new CheckBoxList(service.getSveZgrade());
        zgradaFilter.setBorder(BorderFactory.createTitledBorder("Zgrade"));

        salaFilter = new CheckBoxList(service.getSveSale());
        salaFilter.setBorder(BorderFactory.createTitledBorder("Sale"));

        filtersPanel.add(new JScrollPane(predmetFilter));
        filtersPanel.add(new JScrollPane(nastavnikFilter));
        filtersPanel.add(new JScrollPane(grupaFilter));
        filtersPanel.add(new JScrollPane(semestarFilter));
        filtersPanel.add(new JScrollPane(tipCasaFilter));

        filtersPanel.add(new JScrollPane(godinaFilter));
        filtersPanel.add(new JScrollPane(usmjerenjeFilter));
        filtersPanel.add(new JScrollPane(zgradaFilter));
        filtersPanel.add(new JScrollPane(salaFilter));

        // Složiti UI u tri glavna panela: raspored, dugmad, filteri
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(schedulePanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);  // dugmad između rasporeda i filtera
        centerPanel.add(filtersPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Na početku prikaži cijeli raspored
        refreshSchedule(service.getSviTerminiRasporedaDTO());
    }

    private void resetFilters() {
        predmetFilter.setAllSelected(false);
        nastavnikFilter.setAllSelected(false);
        grupaFilter.setAllSelected(false);
        semestarFilter.setAllSelected(false);
        tipCasaFilter.setAllSelected(false);
        godinaFilter.setAllSelected(false);
        usmjerenjeFilter.setAllSelected(false);
        zgradaFilter.setAllSelected(false);
        salaFilter.setAllSelected(false);

        // Prikaži cijeli raspored kad se resetuju filteri
        refreshSchedule(service.getSviTerminiRasporedaDTO());
    }

    private void filtriraj() {
        List<Integer> predmetIds = predmetFilter.getCheckedItems().stream()
                .map(p -> ((model.Predmet) p).getId())
                .collect(Collectors.toList());

        List<Integer> nastavnikIds = nastavnikFilter.getCheckedItems().stream()
                .map(n -> ((model.Nastavnik) n).getId())
                .collect(Collectors.toList());

        List<Integer> grupaIds = grupaFilter.getCheckedItems().stream()
                .map(g -> ((model.Grupa) g).getId())
                .collect(Collectors.toList());

        List<Integer> semestarIds = semestarFilter.getCheckedItems().stream()
                .map(s -> ((model.Semestar) s).getId())
                .collect(Collectors.toList());

        List<TipGrupe> tipoviCasa = tipCasaFilter.getCheckedItems().stream()
                .map(t -> (TipGrupe) t)
                .collect(Collectors.toList());

        List<Integer> godinaIds = godinaFilter.getCheckedItems().stream()
                .map(g -> (Integer) g)
                .collect(Collectors.toList());

        List<Integer> usmjerenjeIds = usmjerenjeFilter.getCheckedItems().stream()
                .map(u -> ((model.Usmjerenje) u).getId())
                .collect(Collectors.toList());

        List<Integer> zgradaIds = zgradaFilter.getCheckedItems().stream()
                .map(z -> ((model.Zgrada) z).getId())
                .collect(Collectors.toList());

        List<Integer> salaIds = salaFilter.getCheckedItems().stream()
                .map(s -> ((model.Sala) s).getId())
                .collect(Collectors.toList());

        List<RasporedDTO> filtrirani = service.filtrirajPoKombinaciji(
                predmetIds, nastavnikIds, grupaIds, semestarIds, tipoviCasa,
                godinaIds, usmjerenjeIds, zgradaIds, salaIds
        );

        refreshSchedule(filtrirani);
    }

    private void refreshSchedule(List<RasporedDTO> termini) {
        schedulePanel.refreshSchedule(termini);
    }

    private class SchedulePanel extends JPanel {
        private final String[] dani = {"PON", "UTO", "SRI", "CET", "PET", "SUB"};

        private final String[][] vremenskiSlotovi = {
                {"08:00", "09:30"},
                {"09:45", "11:15"},
                {"11:30", "13:00"},
                {"13:15", "14:45"},
                {"15:00", "16:30"},
                {"16:45", "18:15"},
                {"18:30", "20:00"}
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

        public void refreshSchedule(List<RasporedDTO> termini) {
            for (JPanel cell : cellMap.values()) {
                cell.removeAll();
                cell.setBackground(Color.WHITE);
            }

            for (RasporedDTO r : termini) {
                int dan = danIndex(r.getDan());
                int red = vrijemeIndex(r.getVrijemePocetka());

                if (dan != -1 && red != -1) {
                    JPanel cell = cellMap.get(new Point(dan, red));
                    if (cell != null) {
                        GrupaDTO dto = r.getGrupa();
                        Color boja = switch (r.getGrupa().getTip()) {
                            case PREDAVANJA -> new Color(255, 200, 200);
                            case AUDITORNE -> new Color(198, 232, 255);
                            case LABORATORIJSKE -> new Color(200, 255, 200);
                        };
                        cell.setBackground(boja);

                        JPanel terminPanel = new JPanel(new GridLayout(4, 1));
                        terminPanel.setOpaque(false);

                        String nazivPredmeta = r.getNazivPredmeta();
                        String nazivSale = r.getNazivSale();
                        String grupaOznaka = r.getOznakaGrupe();

                        terminPanel.add(new JLabel(nazivPredmeta, SwingConstants.CENTER));
                        terminPanel.add(new JLabel(nazivSale, SwingConstants.CENTER));
                        terminPanel.add(new JLabel("Grupa: " + grupaOznaka, SwingConstants.CENTER));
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

    // Pomoćna klasa za checkbox listu
    private static class CheckBoxList extends JPanel {
        private final Map<JCheckBox, Object> checkBoxes = new LinkedHashMap<>();

        public CheckBoxList(List<?> items) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            for (Object item : items) {
                JCheckBox cb = new JCheckBox(item.toString());
                checkBoxes.put(cb, item);
                add(cb);
            }
        }

        public List<Object> getCheckedItems() {
            List<Object> selected = new ArrayList<>();
            for (Map.Entry<JCheckBox, Object> entry : checkBoxes.entrySet()) {
                if (entry.getKey().isSelected()) {
                    selected.add(entry.getValue());
                }
            }
            return selected;
        }

        public void setAllSelected(boolean selected) {
            for (JCheckBox cb : checkBoxes.keySet()) {
                cb.setSelected(selected);
            }
        }

        public void addItemListenerToCheckboxes(ItemListener listener) {
            for (JCheckBox cb : checkBoxes.keySet()) {
                cb.addItemListener(listener);
            }
        }

        public void setItems(List<?> items) {
            removeAll();
            checkBoxes.clear();
            for (Object item : items) {
                JCheckBox cb = new JCheckBox(item.toString());
                checkBoxes.put(cb, item);
                add(cb);
            }
            revalidate();
            repaint();
        }
    }
}
