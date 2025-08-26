package view.ProdekanPanel;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import model.TipGrupe;
import service.ProdekanService;
import model.Raspored;
import model.Rezervacija;

public class SchedulePanel extends JPanel {

    private final String[] dani = { "PON", "UTO", "SRI", "CET", "PET", "SUB" };
    private final int HEADER_HEIGHT = 30;
    private final int HEADER_WIDTH = 80;
    private final int CELL_HEIGHT_PER_SLOT = 45;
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

    private final ProdekanService prodekanService;
    private LocalDate pocetniDatumPrikaza;

    public SchedulePanel(ProdekanService service) {
        this.prodekanService = service;
        setLayout(null);
        setBackground(pozadinaRasporeda);
        this.pocetniDatumPrikaza = LocalDate.now().with(DayOfWeek.MONDAY);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                SwingUtilities.invokeLater(() -> {
                    refreshScheduleByDates(pocetniDatumPrikaza);
                });
            }
        });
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
        this.tamnaTemaAktivna = tamnaTema;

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
        refreshScheduleByDates(pocetniDatumPrikaza);
    }

    private double getPixelsPerMinute() {
        long totalMinutes = ChronoUnit.MINUTES.between(pocetakRasporeda, krajRasporeda);
        int totalPixelHeight = (int) ChronoUnit.HOURS.between(pocetakRasporeda, krajRasporeda) * CELL_HEIGHT_PER_SLOT;
        return (double) totalPixelHeight / totalMinutes;
    }

    private void nacrtajPrazanRaspored() {
        int panelWidth = getWidth() > 0 ? getWidth() : 800;
        int colWidth = (panelWidth - HEADER_WIDTH) / dani.length;
        int panelHeight = HEADER_HEIGHT + (int) ChronoUnit.HOURS.between(pocetakRasporeda, krajRasporeda) * CELL_HEIGHT_PER_SLOT;

        setPreferredSize(new Dimension(panelWidth, panelHeight));

        for (int i = 0; i < 12; i++) {
            int y = HEADER_HEIGHT + i * CELL_HEIGHT_PER_SLOT;
            JLabel slotLabel = new JLabel(LocalTime.of(8 + i, 0).toString() + "-" + LocalTime.of(9 + i, 0).toString(), SwingConstants.CENTER);
            slotLabel.setOpaque(true);
            slotLabel.setBackground(bojaSlotPozadine);
            slotLabel.setForeground(bojaTeksta);
            slotLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
            slotLabel.setBounds(0, y, HEADER_WIDTH, CELL_HEIGHT_PER_SLOT);
            add(slotLabel);
        }

        for (int i = 0; i < dani.length; i++) {
            int x = HEADER_WIDTH + i * colWidth;
            JLabel danLabel = new JLabel("<html><center>" + dani[i] + "<br>" + pocetniDatumPrikaza.plusDays(i) + "</center></html>", SwingConstants.CENTER);
            danLabel.setOpaque(true);
            danLabel.setBackground(bojaDanaPozadine);
            danLabel.setForeground(bojaTeksta);
            danLabel.setBorder(BorderFactory.createLineBorder(bojaGridLinija));
            danLabel.setBounds(x, 0, colWidth, HEADER_HEIGHT);
            add(danLabel);
        }
    }

    public void refreshSchedule() {
        refreshScheduleByDates(LocalDate.now().with(DayOfWeek.MONDAY));
    }

    public void refreshScheduleByDates(LocalDate startDate) {
        this.pocetniDatumPrikaza = startDate;

        removeAll();
        nacrtajPrazanRaspored();

        List<Raspored> sviTermini = prodekanService.getSviTerminiRasporeda();
        List<Rezervacija> sveRezervacije = prodekanService.getSveRezervacije();

        List<Object> sviTerminiZaPrikaz = new ArrayList<>();
        sviTerminiZaPrikaz.addAll(sviTermini);
        sviTerminiZaPrikaz.addAll(sveRezervacije);

        LocalDate pocetakSedmice = startDate.with(DayOfWeek.MONDAY);
        LocalDate krajSedmice = pocetakSedmice.plusDays(5);

        List<Object> filtriraniTermini = sviTerminiZaPrikaz.stream()
                .filter(termin -> {
                    if (termin instanceof Rezervacija) {
                        LocalDate datum = ((Rezervacija) termin).getDatum();
                        return !datum.isBefore(pocetakSedmice) && !datum.isAfter(krajSedmice);
                    } else if (termin instanceof Raspored) {
                        Raspored r = (Raspored) termin;
                        if (r.getDatum() != null) {
                            return !r.getDatum().isBefore(pocetakSedmice) && !r.getDatum().isAfter(krajSedmice);
                        }
                        return isTerminInWeek(r.getDan(), pocetakSedmice, krajSedmice);
                    }
                    return false;
                })
                .collect(Collectors.toList());

        renderRaspored(filtriraniTermini);

        revalidate();
        repaint();
    }

    private boolean isTerminInWeek(String dan, LocalDate pocetakSedmice, LocalDate krajSedmice) {
        DayOfWeek dayOfWeek = null;
        try {
            switch (dan.toUpperCase()) {
                case "PON": dayOfWeek = DayOfWeek.MONDAY; break;
                case "UTO": dayOfWeek = DayOfWeek.TUESDAY; break;
                case "SRI": dayOfWeek = DayOfWeek.WEDNESDAY; break;
                case "ČET":
                case "CET": dayOfWeek = DayOfWeek.THURSDAY; break;
                case "PET": dayOfWeek = DayOfWeek.FRIDAY; break;
                case "SUB": dayOfWeek = DayOfWeek.SATURDAY; break;
                default: return false;
            }
        } catch (IllegalArgumentException e) {
            return false;
        }
        return !pocetakSedmice.plusDays(dayOfWeek.getValue() - pocetakSedmice.getDayOfWeek().getValue()).isAfter(krajSedmice);
    }

    private void renderRaspored(List<Object> terminiZaPrikaz) {
        double pixelsPerMinute = getPixelsPerMinute();

        Map<Integer, List<Object>> danToTermini = new HashMap<>();
        for (int i = 0; i < dani.length; i++) {
            danToTermini.put(i, new ArrayList<>());
        }

        for (Object r : terminiZaPrikaz) {
            int idx = -1;
            if(r instanceof Raspored) {
                idx = danIndex(((Raspored) r).getDan());
            } else if (r instanceof Rezervacija) {
                idx = ((Rezervacija) r).getDatum().getDayOfWeek().getValue() - 1;
            }

            if (idx != -1) {
                danToTermini.get(idx).add(r);
            }
        }

        for (int danIdx = 0; danIdx < dani.length; danIdx++) {
            List<Object> termini = danToTermini.get(danIdx);
            termini.sort(Comparator.comparing(t -> {
                if (t instanceof Raspored) return ((Raspored) t).getVrijemePocetka();
                if (t instanceof Rezervacija) return ((Rezervacija) t).getVrijemePocetka();
                return LocalTime.of(0, 0);
            }));

            int panelWidth = getWidth();
            int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;

            List<List<Object>> kolone = new ArrayList<>();

            for (Object novi : termini) {
                boolean smjesten = false;
                LocalTime noviPocetak = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemePocetka() : ((Rezervacija) novi).getVrijemePocetka();
                LocalTime noviKraj = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemeKraja() : ((Rezervacija) novi).getVrijemeKraja();

                for (List<Object> kolona : kolone) {
                    boolean konflikt = false;
                    for (Object postojeci : kolona) {
                        LocalTime postojeciPocetak = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemePocetka() : ((Rezervacija) postojeci).getVrijemePocetka();
                        LocalTime postojeciKraj = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemeKraja() : ((Rezervacija) postojeci).getVrijemeKraja();

                        boolean sePreklapaju =
                                !(noviPocetak.equals(postojeciKraj) || noviKraj.equals(postojeciPocetak)) &&
                                        noviPocetak.isBefore(postojeciKraj) &&
                                        noviKraj.isAfter(postojeciPocetak);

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
                    List<Object> novaKolona = new ArrayList<>();
                    novaKolona.add(novi);
                    kolone.add(novaKolona);
                }
            }

            int totalKolona = kolone.size();
            for (int colIdx = 0; colIdx < totalKolona; colIdx++) {
                for (Object terminObj : kolone.get(colIdx)) {
                    LocalTime pocetak, kraj;
                    String naslov, red2, red3, red4, tooltipText;
                    boolean isReservation = terminObj instanceof Rezervacija;
                    Color background;

                    if (isReservation) {
                        Rezervacija rez = (Rezervacija) terminObj;
                        pocetak = rez.getVrijemePocetka();
                        kraj = rez.getVrijemeKraja();
                        naslov = "Rezervacija";
                        red2 = rez.getSvrha();
                        red3 = rez.getNastavnik().getUsername();
                        red4 = rez.getSala().getNaziv() + " (" + pocetak + "-" + kraj + ")";
                        tooltipText = String.format("<html><b>Svrha:</b> %s<br><b>Odgovorni:</b> %s<br><b>Lokacija:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                red2, red3, rez.getSala().getNaziv(), pocetak, kraj);
                        background = tamnaTemaAktivna ? new Color(255, 165, 0) : new Color(255, 140, 0);
                    } else {
                        Raspored termin = (Raspored) terminObj;
                        pocetak = termin.getVrijemePocetka();
                        kraj = termin.getVrijemeKraja();
                        naslov = termin.getPredmet().getNaziv();
                        red2 = termin.getNastavnik().getUsername();
                        red3 = termin.getGrupa().getOznaka() + " / " + termin.getSala().getNaziv();
                        red4 = pocetak + "-" + kraj;
                        tooltipText = String.format("<html><b>Predmet:</b> %s<br><b>Nastavnik:</b> %s<br><b>Grupa:</b> %s<br><b>Sala:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                naslov, red2, termin.getGrupa().getOznaka(), termin.getSala().getNaziv(), pocetak, kraj);
                        if(termin.getGrupa().getTip() == TipGrupe.PREDAVANJA)
                            background = tamnaTemaAktivna ? new Color(255, 100, 100) : new Color(255, 125, 125);
                        else if(termin.getGrupa().getTip() == TipGrupe.AUDITORNE)
                            background = tamnaTemaAktivna ? new Color(100, 150, 255) : new Color(120, 150, 255);
                        else
                            background = tamnaTemaAktivna ? new Color(100, 220, 100) : new Color(125, 255, 125);

                    }

                    long startMin = ChronoUnit.MINUTES.between(pocetakRasporeda, pocetak.truncatedTo(ChronoUnit.MINUTES));
                    long durMin = ChronoUnit.MINUTES.between(pocetak.truncatedTo(ChronoUnit.MINUTES), kraj.truncatedTo(ChronoUnit.MINUTES));
                    int x = HEADER_WIDTH + danIdx * colWidth + colIdx * (colWidth / totalKolona);
                    int y = HEADER_HEIGHT + (int) (startMin * pixelsPerMinute);
                    int w = colWidth / totalKolona;
                    int h = (int) (durMin * pixelsPerMinute);

                    String displayText;
                    if (h >= 65) {
                        displayText = String.format("<html><center><b>%s</b><br>%s<br>%s<br>%s</center></html>", naslov, red2, red3, red4);
                    } else if (h >= 45) {
                        displayText = String.format("<html><center><b>%s</b><br>%s</center></html>", naslov, red2);
                    } else {
                        displayText = String.format("<html><center><b>%s</b></center></html>", naslov);
                    }

                    JPanel terminPanel = new JPanel(new BorderLayout());
                    terminPanel.setBackground(background);
                    terminPanel.setOpaque(true);
                    terminPanel.setToolTipText(tooltipText);
                    JLabel label = new JLabel(displayText, SwingConstants.CENTER);
                    label.setFont(new Font("SansSerif", Font.PLAIN, 10));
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
                            if (!isReservation) {
                                otvoriDijalogZaUredjivanje((Raspored) terminObj);
                            } else {
                                JOptionPane.showMessageDialog(SchedulePanel.this, "Ovo je rezervacija i ne može se uređivati.");
                            }
                        }
                    });
                }
            }
        }
    }

    private int danIndex(String dan) {
        switch (dan.toUpperCase()) {
            case "PON": return 0;
            case "UTO": return 1;
            case "SRI": return 2;
            case "ČET":
            case "CET": return 3;
            case "PET": return 4;
            case "SUB": return 5;
            default: return -1;
        }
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

                DayOfWeek dayOfWeek;
                switch (noviDan.toUpperCase()) {
                    case "PON":
                        dayOfWeek = DayOfWeek.MONDAY;
                        break;
                    case "UTO":
                        dayOfWeek = DayOfWeek.TUESDAY;
                        break;
                    case "SRI":
                        dayOfWeek = DayOfWeek.WEDNESDAY;
                        break;
                    case "ČET":
                    case "CET": // Pokriva oba slučaja
                        dayOfWeek = DayOfWeek.THURSDAY;
                        break;
                    case "PET":
                        dayOfWeek = DayOfWeek.FRIDAY;
                        break;
                    case "SUB":
                        dayOfWeek = DayOfWeek.SATURDAY;
                        break;
                    default:
                        throw new IllegalArgumentException("Nepoznat dan u sedmici: " + noviDan);
                }
                termin.setDatum(pocetniDatumPrikaza.with(dayOfWeek));

                prodekanService.azurirajTermin(termin);
                refreshScheduleByDates(pocetniDatumPrikaza);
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
                refreshScheduleByDates(pocetniDatumPrikaza);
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