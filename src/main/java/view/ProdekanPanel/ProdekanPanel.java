package view.ProdekanPanel;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

import controller.*;
import jakarta.persistence.EntityManager;
import model.Prodekan;
import util.JPAUtil;
import view.LoginFrame;
import model.Raspored;
import service.ProdekanService;
import java.time.format.DateTimeParseException;

public class ProdekanPanel extends JPanel {
    private final Prodekan prodekan;
    private final ProdekanService service;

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
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);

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

        JToggleButton themeToggleBtn = new JToggleButton();
        boolean dark = com.formdev.flatlaf.FlatLaf.isLafDark();
        themeToggleBtn.setSelected(dark);
        themeToggleBtn.setText(dark ? "☀️ Svijetla Tema" : "🌙 Tamna Tema");

        themeToggleBtn.addActionListener(e -> {
            try {
                if (themeToggleBtn.isSelected()) {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatDarkLaf());
                    themeToggleBtn.setText("☀️ Svijetla Tema");
                } else {
                    UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
                    themeToggleBtn.setText("🌙 Tamna Tema");
                }

                JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
                SwingUtilities.updateComponentTreeUI(topFrame);
                schedulePanel.postaviBojeZaTemu(themeToggleBtn.isSelected());

            } catch (Exception ex) {
                System.err.println("Greška prilikom promjene teme: " + ex.getMessage());
            }
        });

        buttonPanel.add(themeToggleBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(schedulePanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);


        zgradePanel = new ZgradeISalePanel(zgradaController, salaController, () -> {schedulePanel.refreshSchedule(service);});
        predmetiPanel = new PredmetiPanel(predmetController, () -> {schedulePanel.refreshSchedule(service);});
        grupePanel = new TerminiIGrupePanel(grupaController);
        akademskePanel = new AkademskeGodineSemestriPanel(semestarController);
        terminiPanel = new TerminiPanel(rasporedController, () -> schedulePanel.refreshSchedule(service));

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Zgrade i sale", zgradePanel);
        tabbedPane.addTab("Predmeti i usmjerenja", new JScrollPane(predmetiPanel));
        tabbedPane.addTab("Akademske godine i semestri", new JScrollPane(akademskePanel));
        tabbedPane.addTab("Grupe", new JScrollPane(grupePanel));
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
        SwingUtilities.invokeLater(() -> {
            schedulePanel.refreshSchedule(service);
        });
    }

    private class SchedulePanel extends JPanel {
        private final String[] dani = { "PON", "UTO", "SRI", "CET", "PET", "SUB" };
        private final String[][] vremenskiSlotovi = {
                { "08:00", "10:00" }, { "10:00", "12:00" }, { "12:00", "14:00" },
                { "14:00", "16:00" }, { "16:00", "18:00" }, { "18:00", "20:00" }
        };

        private final int HEADER_HEIGHT = 30;
        private final int HEADER_WIDTH = 80;
        private final int CELL_HEIGHT_PER_SLOT = 80;
        private final LocalTime pocetakRasporeda = LocalTime.parse("08:00");
        private final LocalTime krajRasporeda = LocalTime.parse("20:00");

        private Color pozadinaRasporeda = Color.WHITE;
        private Color bojaGridLinija = Color.LIGHT_GRAY;
        private Color bojaTeksta = Color.BLACK;
        private Color bojaSlotPozadine = new Color(210, 210, 210);
        private Color bojaDanaPozadine = new Color(230, 230, 230);
        private boolean tamnaTemaAktivna = false;
        private Color bojaBorderaTermina = Color.DARK_GRAY;
        private Color bojaHoverBorderaTermina = Color.BLACK;

        public SchedulePanel() {
            setLayout(null);
            setBackground(Color.WHITE);

            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    SwingUtilities.invokeLater(() -> {
                        removeAll();
                        nacrtajPrazanRaspored();
                        refreshSchedule(service);

                        revalidate();
                        repaint();
                    });
                }
            });

            nacrtajPrazanRaspored();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(bojaGridLinija);

            int startHour = 8;
            int endHour = 20;
            int numHours = endHour - startHour;
            int hourHeight = CELL_HEIGHT_PER_SLOT;

            int panelWidth = getWidth();
            int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;

            for (int i = 0; i <= numHours; i++) {
                int y = HEADER_HEIGHT + i * hourHeight;
                g2.drawLine(HEADER_WIDTH, y, panelWidth, y);
            }

            for (int i = 0; i <= dani.length; i++) {
                int x = HEADER_WIDTH + i * colWidth;
                g2.drawLine(x, HEADER_HEIGHT, x, HEADER_HEIGHT + numHours * hourHeight);
            }
        }


        public void postaviBojeZaTemu(boolean tamnaTema) {
            tamnaTemaAktivna = tamnaTema;

            if (tamnaTema) {
                pozadinaRasporeda = Color.BLACK;
                bojaGridLinija = Color.WHITE;
                bojaTeksta = Color.WHITE;
                bojaSlotPozadine = new Color(50, 50, 50);
                bojaDanaPozadine = new Color(70, 70, 70);
                bojaBorderaTermina = Color.WHITE;
                bojaHoverBorderaTermina = new Color(255, 255, 255);
            } else {
                pozadinaRasporeda = Color.WHITE;
                bojaGridLinija = Color.LIGHT_GRAY;
                bojaTeksta = Color.BLACK;
                bojaSlotPozadine = new Color(210, 210, 210);
                bojaDanaPozadine = new Color(230, 230, 230);
                bojaBorderaTermina = Color.DARK_GRAY;
                bojaHoverBorderaTermina = Color.BLACK;
            }

            setBackground(pozadinaRasporeda);
            nacrtajPrazanRaspored();
            refreshSchedule(service);
        }

        private double getPixelsPerMinute() {
            long totalMinutes = ChronoUnit.MINUTES.between(pocetakRasporeda, krajRasporeda);
            int totalPixelHeight = vremenskiSlotovi.length * CELL_HEIGHT_PER_SLOT;
            return (double) totalPixelHeight / totalMinutes;
        }

        private void nacrtajPrazanRaspored() {
            removeAll();

            int panelWidth = getWidth() > 0 ? getWidth() : 800;
            int colWidth = (panelWidth - HEADER_WIDTH) / dani.length;
            int panelHeight = HEADER_HEIGHT + (vremenskiSlotovi.length * CELL_HEIGHT_PER_SLOT);

            setPreferredSize(new Dimension(panelWidth, panelHeight));

            for (int i = 0; i < vremenskiSlotovi.length; i++) {
                int y = HEADER_HEIGHT + i * CELL_HEIGHT_PER_SLOT;

                JLabel slotLabel = new JLabel("<html><div style='text-align:center;'>" + vremenskiSlotovi[i][0] +
                        "<br>" + vremenskiSlotovi[i][1] + "</div></html>", SwingConstants.CENTER);
                slotLabel.setOpaque(true);
                slotLabel.setBackground(bojaSlotPozadine);
                slotLabel.setForeground(bojaTeksta);
                slotLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
                slotLabel.setBounds(0, y, HEADER_WIDTH, CELL_HEIGHT_PER_SLOT);
                add(slotLabel);
            }

            for (int i = 0; i < dani.length; i++) {
                int x = HEADER_WIDTH + i * colWidth;
                JLabel danLabel = new JLabel("<html><center>" + dani[i] + "</center></html>", SwingConstants.CENTER);
                danLabel.setOpaque(true);
                danLabel.setBackground(bojaDanaPozadine);
                danLabel.setForeground(bojaTeksta);
                danLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
                danLabel.setBounds(x, 0, colWidth, HEADER_HEIGHT);
                add(danLabel);
            }
        }

        public void refreshSchedule(ProdekanService service) {
            removeAll();
            nacrtajPrazanRaspored();

            List<Raspored> sviTermini = service.getSviTerminiRasporeda();
            double pixelsPerMinute = getPixelsPerMinute();

            Map<Integer, List<Raspored>> danToTermini = new HashMap<>();
            for (int i = 0; i < dani.length; i++) danToTermini.put(i, new ArrayList<>());
            for (Raspored r : sviTermini) {
                int idx = danIndex(r.getDan());
                if (idx != -1) danToTermini.get(idx).add(r);
            }

            Set<Raspored> vecDodani = new HashSet<>();

            // Za svaki dan
            for (int danIdx = 0; danIdx < dani.length; danIdx++) {
                List<Raspored> termini = danToTermini.get(danIdx);
                termini.sort(Comparator.comparing(Raspored::getVrijemePocetka));

                int panelWidth = getWidth();
                int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;

                // Lista kolona (po danu), svaka kolona ima termine koji se NE preklapaju međusobno
                List<List<Raspored>> kolone = new ArrayList<>();

                for (Raspored novi : termini) {
                    boolean smjesten = false;

                    for (List<Raspored> kolona : kolone) {
                        boolean konflikt = false;
                        for (Raspored postojeci : kolona) {
                            boolean sePreklapaju =
                                    !(novi.getVrijemePocetka().equals(postojeci.getVrijemeKraja()) ||
                                            novi.getVrijemeKraja().equals(postojeci.getVrijemePocetka())) &&
                                            novi.getVrijemePocetka().isBefore(postojeci.getVrijemeKraja()) &&
                                            novi.getVrijemeKraja().isAfter(postojeci.getVrijemePocetka());

                            if (sePreklapaju) {
                                konflikt = true;
                                break;
                            }
                        }

                        if (!konflikt) {
                            kolona.add(novi);
                            smjesten = true;
                            break;
                        }
                    }

                    if (!smjesten) {
                        List<Raspored> novaKolona = new ArrayList<>();
                        novaKolona.add(novi);
                        kolone.add(novaKolona);
                    }
                }


                // Renderuj sve termine po kolonama
                int totalKolona = kolone.size();
                for (int colIdx = 0; colIdx < totalKolona; colIdx++) {
                    for (Raspored termin : kolone.get(colIdx)) {
                        long startMin = ChronoUnit.MINUTES.between(pocetakRasporeda, termin.getVrijemePocetka().truncatedTo(ChronoUnit.MINUTES));
                        long durMin = ChronoUnit.MINUTES.between(
                                termin.getVrijemePocetka().truncatedTo(ChronoUnit.MINUTES),
                                termin.getVrijemeKraja().truncatedTo(ChronoUnit.MINUTES)
                        );
                        int x = HEADER_WIDTH + danIdx * colWidth + colIdx * (colWidth / totalKolona);
                        int y = HEADER_HEIGHT + (int) (startMin * pixelsPerMinute);
                        int w = colWidth / totalKolona;
                        int h = (int) (durMin * pixelsPerMinute);

                        JPanel terminPanel = new JPanel(new BorderLayout());

                        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
                        Color background;
                        if (isDark) {
                            background = switch (termin.getTipCasa()) {
                                case PREDAVANJA -> new Color(255, 100, 100);
                                case AUDITORNE -> new Color(100, 150, 255);
                                case LABORATORIJSKE -> new Color(100, 220, 100);
                            };
                        } else {
                            background = switch (termin.getTipCasa()) {
                                case PREDAVANJA -> new Color(255, 125, 125);
                                case AUDITORNE -> new Color(120, 150, 255);
                                case LABORATORIJSKE -> new Color(125, 255, 125);
                            };
                        }
                        terminPanel.setBackground(background);
                        terminPanel.setOpaque(true);
                        String text = String.format("<html><center><b>%s</b><br>%s / %s<br>%s-%s</center></html>",
                                termin.getPredmet().getNaziv(),
                                termin.getGrupa().getOznaka(),
                                termin.getSala().getNaziv(),
                                termin.getVrijemePocetka(), termin.getVrijemeKraja());

                        JLabel label = new JLabel(text, SwingConstants.CENTER);
                        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
                        label.setForeground(bojaTeksta);
                        terminPanel.setBorder(new LineBorder(bojaBorderaTermina));
                        terminPanel.setBounds(x, y, w, h);
                        terminPanel.add(label, BorderLayout.CENTER);
                        add(terminPanel);

                        terminPanel.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseEntered(MouseEvent e) {
                                terminPanel.setBorder(BorderFactory.createLineBorder(bojaHoverBorderaTermina, 2));
                            }

                            @Override
                            public void mouseExited(MouseEvent e) {
                                terminPanel.setBorder(new LineBorder(bojaBorderaTermina));
                            }

                            @Override
                            public void mouseClicked(MouseEvent e) {
                                otvoriDijalogZaUredjivanje(termin);
                            }
                        });
                    }
                }
            }

            revalidate();
            repaint();
        }

        private int danIndex(String dan) {
            for (int i = 0; i < dani.length; i++) if (dani[i].equalsIgnoreCase(dan)) return i;
            return -1;
        }

        private void otvoriDijalogZaUredjivanje(Raspored termin) {
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Uredi termin", Dialog.ModalityType.APPLICATION_MODAL);
            dialog.setSize(400, 300);
            dialog.setLayout(new BorderLayout());

            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 5));

            JTextField predmetField = new JTextField(termin.getPredmet().getNaziv());
            predmetField.setEditable(false);
            JTextField grupaField = new JTextField(termin.getGrupa().getOznaka());
            grupaField.setEditable(false);
            JTextField salaField = new JTextField(termin.getSala().getNaziv());
            salaField.setEditable(false);

            String[] dani = {"PON", "UTO", "SRI", "ČET", "PET", "SUB"};
            JComboBox<String> danComboBox = new JComboBox<>(dani);
            danComboBox.setSelectedItem(termin.getDan());

            JTextField pocetakField = new JTextField(termin.getVrijemePocetka().toString());
            JTextField krajField = new JTextField(termin.getVrijemeKraja().toString());

            panel.add(new JLabel("Predmet:"));
            panel.add(predmetField);
            panel.add(new JLabel("Grupa:"));
            panel.add(grupaField);
            panel.add(new JLabel("Sala:"));
            panel.add(salaField);
            panel.add(new JLabel("Dan:"));
            panel.add(danComboBox);
            panel.add(new JLabel("Početak:"));
            panel.add(pocetakField);
            panel.add(new JLabel("Kraj:"));
            panel.add(krajField);

            JButton sacuvajBtn = new JButton("Sačuvaj izmjene");
            sacuvajBtn.addActionListener(ev -> {
                try {
                    LocalTime pocetak = LocalTime.parse(pocetakField.getText().trim());
                    LocalTime kraj = LocalTime.parse(krajField.getText().trim());

                    LocalTime minVrijeme = LocalTime.of(8, 0);
                    LocalTime maxVrijeme = LocalTime.of(20, 0);

                    if (pocetak.isBefore(minVrijeme) || kraj.isAfter(maxVrijeme)) {
                        JOptionPane.showMessageDialog(this, "Greška: Vrijeme mora biti između 08:00 i 20:00.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                        JOptionPane.showMessageDialog(this, "Greška: Pogresno uneseno vrijeme.", "Pogrešan unos", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String noviDan = (String) danComboBox.getSelectedItem();
                    termin.setDan(noviDan);
                    termin.setVrijemePocetka(pocetak);
                    termin.setVrijemeKraja(kraj);

                    service.azurirajTermin(termin);
                    refreshSchedule(service);
                    dialog.dispose();
                } catch (DateTimeParseException dtpe) {
                    JOptionPane.showMessageDialog(this, "Greška: Neispravan format vremena (očekivano: HH:mm).", "Pogrešan format", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            });

            JButton obrisiBtn = new JButton("Obriši termin");
            obrisiBtn.setForeground(Color.RED);
            obrisiBtn.addActionListener(ev -> {
                int potvrda = JOptionPane.showConfirmDialog(this,
                        "Da li ste sigurni da želite obrisati ovaj termin?",
                        "Potvrda brisanja",
                        JOptionPane.YES_NO_OPTION);
                if (potvrda == JOptionPane.YES_OPTION) {
                    service.izbrisiTermin(termin);
                    refreshSchedule(service);
                    dialog.dispose();
                }
            });

            JPanel bottom = new JPanel();
            bottom.add(sacuvajBtn);
            bottom.add(obrisiBtn);

            dialog.add(panel, BorderLayout.CENTER);
            dialog.add(bottom, BorderLayout.SOUTH);
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        }

    }
}

