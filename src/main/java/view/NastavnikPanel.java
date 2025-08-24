package view;

import controller.RasporedController;
import model.Nastavnik;
import model.Raspored;
import model.Rezervacija;
import service.NastavnikService;
import service.ProdekanService;
import view.ProdekanPanel.TerminiPanel;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class NastavnikPanel extends JPanel {
    private Nastavnik nastavnik;
    private NastavnikService nastavnikService;
    private ProdekanService prodekanService;

    private SchedulePanel schedulePanel;
    private TerminiPanel terminiPanel;

    private JCheckBox mineReservationsCheckBox;
    private JCheckBox allReservationsCheckBox;

    public NastavnikPanel(Nastavnik nastavnik, NastavnikService nastavnikService) {
        this.nastavnik = nastavnik;
        this.nastavnikService = nastavnikService;
        this.prodekanService = new ProdekanService();

        setLayout(new BorderLayout());

        createSchedulePanel();
        add(schedulePanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 12));
        createReservationTab(tabbedPane);
        createReportTab(tabbedPane);
        add(tabbedPane, BorderLayout.CENTER);

        SwingUtilities.invokeLater(() -> {
            loadMySchedule();
        });
    }

    private void createSchedulePanel() {
        schedulePanel = new SchedulePanel(this.nastavnik);
        schedulePanel.setBorder(BorderFactory.createTitledBorder("📅 Raspored časova"));
        boolean isDark = com.formdev.flatlaf.FlatLaf.isLafDark();
        schedulePanel.postaviBojeZaTemu(isDark);
        // Updated to a preferred height of 420
        schedulePanel.setPreferredSize(new Dimension(800, 420));
    }

    private void createReservationTab(JTabbedPane tabbedPane) {
        JPanel reservationTab = new JPanel(new BorderLayout(10, 10));

        // Panel for creating new reservations
        terminiPanel = new TerminiPanel(
                this.nastavnik,
                new RasporedController(nastavnikService),
                () -> {
                    // This callback refreshes the schedule.
                    if (mineReservationsCheckBox.isSelected()) {
                        loadMySchedule();
                    } else {
                        loadAllSchedule();
                    }
                    JOptionPane.showMessageDialog(this, "Rezervacija je uspješno dodana.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                }
        );
        JScrollPane terminiScrollPane = new JScrollPane(terminiPanel);
        terminiScrollPane.setBorder(BorderFactory.createTitledBorder("Kreiraj Rezervaciju"));

        // Panel for filters
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filteri"));
        filterPanel.setAlignmentY(Component.TOP_ALIGNMENT);

        mineReservationsCheckBox = new JCheckBox("Moje rezervacije");
        allReservationsCheckBox = new JCheckBox("Sve rezervacije");

        ButtonGroup group = new ButtonGroup();
        group.add(mineReservationsCheckBox);
        group.add(allReservationsCheckBox);
        mineReservationsCheckBox.setSelected(true);

        mineReservationsCheckBox.addActionListener(e -> {
            if (mineReservationsCheckBox.isSelected()) {
                loadMySchedule();
            }
        });

        allReservationsCheckBox.addActionListener(e -> {
            if (allReservationsCheckBox.isSelected()) {
                loadAllSchedule();
            }
        });

        filterPanel.add(mineReservationsCheckBox);
        filterPanel.add(allReservationsCheckBox);

        // Put terminiPanel and filterPanel in a single panel
        JPanel creationPanel = new JPanel(new BorderLayout());
        creationPanel.add(filterPanel, BorderLayout.NORTH);
        creationPanel.add(terminiScrollPane, BorderLayout.CENTER);

        tabbedPane.addTab("Kreiraj Rezervaciju", creationPanel);
    }

    private void createReportTab(JTabbedPane tabbedPane) {
        JPanel reportTab = new JPanel(new BorderLayout());
        reportTab.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        reportTab.add(new JLabel("Funkcionalnost izvještaja još nije implementirana.", SwingConstants.CENTER), BorderLayout.CENTER);

        JButton reportButton = new JButton("Generiraj Izvještaj");
        reportButton.setEnabled(false);
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(reportButton);
        reportTab.add(buttonPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Generiraj Izvještaj", reportTab);
    }

    private void loadMySchedule() {
        List<Raspored> rasporedi = nastavnikService.getRasporedZaNastavnika(nastavnik.getId());
        schedulePanel.refreshWithGivenSchedules(rasporedi);
    }

    private void loadAllSchedule() {
        List<Raspored> rasporedi = prodekanService.getSviTerminiRasporeda();
        schedulePanel.refreshWithGivenSchedules(rasporedi);
    }

    private void deleteOwnReservation(Integer reservationId) {
        Rezervacija rez = nastavnikService.findRezervacijaById(reservationId);

        if (rez == null || !rez.getNastavnik().equals(nastavnik)) {
            JOptionPane.showMessageDialog(this, "Ne možete obrisati rezervaciju koja nije vaša.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Da li ste sigurni da želite obrisati rezervaciju?", "Potvrda", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = nastavnikService.obrisiRezervaciju(reservationId);
            if (success) {
                JOptionPane.showMessageDialog(this, "Rezervacija obrisana.");
                if (mineReservationsCheckBox.isSelected()) {
                    loadMySchedule();
                } else {
                    loadAllSchedule();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju rezervacije.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class SchedulePanel extends JPanel {
        private final Nastavnik loggedInNastavnik;
        private final String[] dani = { "PON", "UTO", "SRI", "CET", "PET", "SUB" };
        private final String[][] vremenskiSlotovi = {
                { "08:00", "10:00" }, { "10:00", "12:00" }, { "12:00", "14:00" },
                { "14:00", "16:00" }, { "16:00", "18:00" }, { "18:00", "20:00" }
        };

        private final int HEADER_HEIGHT = 30;
        private final int HEADER_WIDTH = 80;
        // Adjusted the cell height to fit the new total height of 420
        private final int CELL_HEIGHT_PER_SLOT = 65;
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

        public SchedulePanel(Nastavnik nastavnik) {
            this.loggedInNastavnik = nastavnik;
            setLayout(null);
            setBackground(Color.WHITE);

            addComponentListener(new java.awt.event.ComponentAdapter() {
                @Override
                public void componentResized(java.awt.event.ComponentEvent e) {
                    SwingUtilities.invokeLater(() -> {
                        removeAll();
                        nacrtajPrazanRaspored();

                        if (NastavnikPanel.this.mineReservationsCheckBox != null && NastavnikPanel.this.mineReservationsCheckBox.isSelected()) {
                            loadMySchedule();
                        } else if (NastavnikPanel.this.allReservationsCheckBox != null && NastavnikPanel.this.allReservationsCheckBox.isSelected()){
                            loadAllSchedule();
                        } else {
                            refreshSchedule(NastavnikPanel.this.prodekanService);
                        }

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
                bojaHoverBorderaTermina = Color.WHITE;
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
            if (NastavnikPanel.this.mineReservationsCheckBox != null && NastavnikPanel.this.mineReservationsCheckBox.isSelected()) {
                loadMySchedule();
            } else if (NastavnikPanel.this.allReservationsCheckBox != null && NastavnikPanel.this.allReservationsCheckBox.isSelected()){
                loadAllSchedule();
            } else {
                refreshSchedule(prodekanService);
            }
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

            // Removed this line to respect the preferred size set in createSchedulePanel()
            // setPreferredSize(new Dimension(panelWidth, panelHeight));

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

        public void refreshWithGivenSchedules(List<Raspored> schedules) {
            removeAll();
            nacrtajPrazanRaspored();

            double pixelsPerMinute = getPixelsPerMinute();

            Map<Integer, List<Raspored>> danToTermini = new HashMap<>();
            for (int i = 0; i < dani.length; i++) danToTermini.put(i, new ArrayList<>());
            for (Raspored r : schedules) {
                int idx = danIndex(r.getDan());
                if (idx != -1) danToTermini.get(idx).add(r);
            }

            for (int danIdx = 0; danIdx < dani.length; danIdx++) {
                List<Raspored> termini = danToTermini.get(danIdx);
                termini.sort(Comparator.comparing(Raspored::getVrijemePocetka));

                int panelWidth = getWidth();
                int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;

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

                        terminPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
                                if (termin.getNastavnik() != null && Objects.equals(termin.getNastavnik().getId(), loggedInNastavnik.getId())) {
                                    otvoriDijalogZaUredjivanje(termin);
                                } else {
                                    JOptionPane.showMessageDialog(SchedulePanel.this,
                                            "Ne možete mijenjati rezervacije koje nisu vaše.",
                                            "Pristup odbijen",
                                            JOptionPane.ERROR_MESSAGE);
                                }
                            }
                        });
                    }
                }
            }
            revalidate();
            repaint();
        }

        public void refreshSchedule(ProdekanService service) {
            removeAll();
            nacrtajPrazanRaspored();
            List<Raspored> sviTermini = service.getSviTerminiRasporeda();
            refreshWithGivenSchedules(sviTermini);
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

                    prodekanService.azurirajTermin(termin);
                    refreshSchedule(prodekanService);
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
                    prodekanService.izbrisiTermin(termin);
                    refreshSchedule(prodekanService);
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