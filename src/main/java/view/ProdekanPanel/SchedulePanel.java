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
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import dto.RasporedDTO;
import dto.RezervacijaDTO;
import model.*;
import net.miginfocom.swing.MigLayout;
import service.ProdekanService;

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

        List<Raspored> svaPravila = prodekanService.getSvaPravilaRasporeda();
        List<Rezervacija> sveRezervacije = prodekanService.getSveRezervacije();

        LocalDate pocetakSedmice = startDate.with(DayOfWeek.MONDAY);
        LocalDate krajSedmice = pocetakSedmice.plusDays(6);

        List<Object> terminiZaPrikaz = new ArrayList<>();

        sveRezervacije.stream()
                .filter(rez -> !rez.getDatum().isBefore(pocetakSedmice) && !rez.getDatum().isAfter(krajSedmice))
                .forEach(terminiZaPrikaz::add);

        for (Raspored pravilo : svaPravila) {

            LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());
            LocalDate pocetakSemestra = graniceSemestra[0];
            LocalDate krajSemestra = graniceSemestra[1];

            if (pocetakSedmice.isAfter(krajSemestra) || krajSedmice.isBefore(pocetakSemestra)) {
                continue;
            }

            DayOfWeek danPravila = konvertujDan(pravilo.getDan());
            LocalDate datumTermina = pocetakSedmice.with(danPravila);
            if (datumTermina.isBefore(pocetakSedmice)) {
                datumTermina = datumTermina.plusWeeks(1);
            }

            if (!datumTermina.isAfter(krajSedmice) && !datumTermina.isBefore(pocetakSemestra) && !datumTermina.isAfter(krajSemestra)) {
                Raspored virtuelniTermin = new Raspored();
                virtuelniTermin.setId(pravilo.getId());
                virtuelniTermin.setDan(pravilo.getDan());
                virtuelniTermin.setVrijemePocetka(pravilo.getVrijemePocetka());
                virtuelniTermin.setVrijemeKraja(pravilo.getVrijemeKraja());
                virtuelniTermin.setTipCasa(pravilo.getTipCasa());
                virtuelniTermin.setGrupa(pravilo.getGrupa());
                virtuelniTermin.setSala(pravilo.getSala());
                virtuelniTermin.setNastavnik(pravilo.getNastavnik());
                virtuelniTermin.setPredmet(pravilo.getPredmet());
                virtuelniTermin.setAkademskaGodina(pravilo.getAkademskaGodina());

                virtuelniTermin.setDatum(datumTermina);

                terminiZaPrikaz.add(virtuelniTermin);
            }
        }

        renderRaspored(terminiZaPrikaz);
        revalidate();
        repaint();
    }

    public void refreshScheduleByDates(LocalDate startDate, Integer usmjerenjeId, Integer semestarBroj) {
        if (startDate == null) {
            removeAll();
            revalidate();
            repaint();
            return;
        }

        this.pocetniDatumPrikaza = startDate;
        removeAll();
        nacrtajPrazanRaspored();

        LocalDate pocetakSedmice = startDate.with(DayOfWeek.MONDAY);
        LocalDate krajSedmice = pocetakSedmice.plusDays(6);

        List<Object> terminiIzBaze = prodekanService.findTerminiForPreview(pocetakSedmice, krajSedmice, usmjerenjeId, semestarBroj);

        List<Object> terminiZaPrikaz = new ArrayList<>();

        terminiIzBaze.stream()
                .filter(t -> t instanceof Rezervacija)
                .forEach(terminiZaPrikaz::add);

        // Kreiramo virtuelne termine iz pravila
        terminiIzBaze.stream()
                .filter(t -> t instanceof Raspored)
                .map(t -> (Raspored) t)
                .forEach(pravilo -> {
                    LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());
                    if (pocetakSedmice.isAfter(graniceSemestra[1]) || krajSedmice.isBefore(graniceSemestra[0])) {
                        return; // Preskačemo pravilo ako nije u semestru
                    }

                    DayOfWeek danPravila = konvertujDan(pravilo.getDan());
                    LocalDate datumTermina = pocetakSedmice.with(danPravila);

                    if (!datumTermina.isAfter(krajSedmice) && !datumTermina.isBefore(graniceSemestra[0]) && !datumTermina.isAfter(graniceSemestra[1])) {
                        Raspored virtuelniTermin = new Raspored();
                        virtuelniTermin.setId(pravilo.getId());
                        virtuelniTermin.setDan(pravilo.getDan());
                        virtuelniTermin.setVrijemePocetka(pravilo.getVrijemePocetka());
                        virtuelniTermin.setVrijemeKraja(pravilo.getVrijemeKraja());
                        virtuelniTermin.setTipCasa(pravilo.getTipCasa());
                        virtuelniTermin.setGrupa(pravilo.getGrupa());
                        virtuelniTermin.setSala(pravilo.getSala());
                        virtuelniTermin.setNastavnik(pravilo.getNastavnik());
                        virtuelniTermin.setPredmet(pravilo.getPredmet());
                        virtuelniTermin.setAkademskaGodina(pravilo.getAkademskaGodina());

                        virtuelniTermin.setDatum(datumTermina);
                        terminiZaPrikaz.add(virtuelniTermin);
                    }
                });

        renderRaspored(terminiZaPrikaz);
        revalidate();
        repaint();
    }

    private LocalDate[] getGraniceSemestra(int akademskaGodina, Semestar semestar) {
        LocalDate pocetak, kraj;
        if (semestar.getBroj() % 2 != 0) { // Zimski
            pocetak = LocalDate.of(akademskaGodina, 10, 1);
            kraj = LocalDate.of(akademskaGodina + 1, 2, 1).with(TemporalAdjusters.lastDayOfMonth());
        } else { // Ljetni
            pocetak = LocalDate.of(akademskaGodina + 1, 3, 1);
            kraj = LocalDate.of(akademskaGodina + 1, 9, 30);
        }
        return new LocalDate[]{pocetak, kraj};
    }

    private DayOfWeek konvertujDan(String danString) {
        switch (danString.toUpperCase()) {
            case "PONEDJELJAK": return DayOfWeek.MONDAY;
            case "UTORAK": return DayOfWeek.TUESDAY;
            case "SRIJEDA": return DayOfWeek.WEDNESDAY;
            case "ČETVRTAK": return DayOfWeek.THURSDAY;
            case "PETAK": return DayOfWeek.FRIDAY;
            case "SUBOTA": return DayOfWeek.SATURDAY;
            default: throw new IllegalArgumentException("Nepoznat dan.");
        }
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
        removeAll();
        nacrtajPrazanRaspored();

        double pixelsPerMinute = getPixelsPerMinute();
        int panelWidth = getWidth();
        int colWidth = panelWidth > HEADER_WIDTH ? (panelWidth - HEADER_WIDTH) / dani.length : 100;

        // Sortiranje svih termina po danima
        Map<Integer, List<Object>> danToTermini = new HashMap<>();
        for (int i = 0; i < dani.length; i++) {
            danToTermini.put(i, new ArrayList<>());
        }
        for (Object r : terminiZaPrikaz) {
            LocalDate datumTermina;
            if (r instanceof Raspored) {
                datumTermina = ((Raspored) r).getDatum();
            } else {
                datumTermina = ((Rezervacija) r).getDatum();
            }
            int idx = datumTermina.getDayOfWeek().getValue() - 1;
            if (idx >= 0 && idx < 6) {
                danToTermini.get(idx).add(r);
            }
        }

        for (int danIdx = 0; danIdx < dani.length; danIdx++) {
            List<Object> terminiDana = danToTermini.get(danIdx);
            if (terminiDana.isEmpty()) {
                continue;
            }

            terminiDana.sort(Comparator.comparing(t -> {
                if (t instanceof Raspored) return ((Raspored) t).getVrijemePocetka();
                if (t instanceof Rezervacija) return ((Rezervacija) t).getVrijemePocetka();
                return LocalTime.MIN;
            }));

            // Grupisanje termina u koji su u konfliktu
            List<List<Object>> grupeKonflikata = new ArrayList<>();
            if (!terminiDana.isEmpty()) {
                List<Object> prvaGrupa = new ArrayList<>();
                prvaGrupa.add(terminiDana.get(0));
                grupeKonflikata.add(prvaGrupa);

                for (int i = 1; i < terminiDana.size(); i++) {
                    Object trenutniTermin = terminiDana.get(i);
                    LocalTime pocetakTrenutnog = (trenutniTermin instanceof Raspored) ? ((Raspored) trenutniTermin).getVrijemePocetka() : ((Rezervacija) trenutniTermin).getVrijemePocetka();

                    List<Object> zadnjaGrupa = grupeKonflikata.get(grupeKonflikata.size() - 1);

                    LocalTime maxKrajZadnjeGrupe = LocalTime.MIN;
                    for (Object t : zadnjaGrupa) {
                        LocalTime krajT = (t instanceof Raspored) ? ((Raspored) t).getVrijemeKraja() : ((Rezervacija) t).getVrijemeKraja();
                        if (krajT.isAfter(maxKrajZadnjeGrupe)) {
                            maxKrajZadnjeGrupe = krajT;
                        }
                    }

                    if (pocetakTrenutnog.isBefore(maxKrajZadnjeGrupe)) {
                        zadnjaGrupa.add(trenutniTermin);
                    } else {
                        List<Object> novaGrupa = new ArrayList<>();
                        novaGrupa.add(trenutniTermin);
                        grupeKonflikata.add(novaGrupa);
                    }
                }
            }

            for (List<Object> grupa : grupeKonflikata) {

                List<List<Object>> kolone = new ArrayList<>();
                for (Object novi : grupa) {
                    boolean smjesten = false;
                    LocalTime noviPocetak = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemePocetka() : ((Rezervacija) novi).getVrijemePocetka();
                    LocalTime noviKraj = (novi instanceof Raspored) ? ((Raspored) novi).getVrijemeKraja() : ((Rezervacija) novi).getVrijemeKraja();
                    for (List<Object> kolona : kolone) {
                        boolean konflikt = false;
                        for (Object postojeci : kolona) {
                            LocalTime postojeciPocetak = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemePocetka() : ((Rezervacija) postojeci).getVrijemePocetka();
                            LocalTime postojeciKraj = (postojeci instanceof Raspored) ? ((Raspored) postojeci).getVrijemeKraja() : ((Rezervacija) postojeci).getVrijemeKraja();
                            if (noviPocetak.isBefore(postojeciKraj) && noviKraj.isAfter(postojeciPocetak)) {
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

                int totalKolonaUnutarGrupe = kolone.size();
                for (int colIdx = 0; colIdx < totalKolonaUnutarGrupe; colIdx++) {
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
                            red3 = rez.getNastavnik().toString();
                            red4 = rez.getSala().getNaziv() + " (" + pocetak + "-" + kraj + ")";
                            tooltipText = String.format("<html><b>Svrha:</b> %s<br><b>Odgovorni:</b> %s<br><b>Lokacija:</b> %s<br><b>Vrijeme:</b> %s - %s</html>",
                                    red2, red3, rez.getSala().getNaziv(), pocetak, kraj);
                            background = tamnaTemaAktivna ? new Color(255, 165, 0) : new Color(255, 140, 0);
                        } else {
                            Raspored termin = (Raspored) terminObj;
                            pocetak = termin.getVrijemePocetka();
                            kraj = termin.getVrijemeKraja();
                            naslov = termin.getPredmet().getNaziv();
                            red2 = termin.getNastavnik().toString();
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

                        int w = colWidth / totalKolonaUnutarGrupe;
                        int x = HEADER_WIDTH + danIdx * colWidth + colIdx * w;
                        int y = HEADER_HEIGHT + (int) (startMin * pixelsPerMinute);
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
                                    otvoriDijalogZaUredjivanjeRezervacije((Rezervacija) terminObj);
                                }
                            }
                        });
                    }
                }
            }
        }

        revalidate();
        repaint();
    }

    private void otvoriDijalogZaUredjivanjeRezervacije(Rezervacija rez) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Uredi Rezervaciju", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(450, 350);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField svrhaField = new JTextField(rez.getSvrha());
        JComboBox<Sala> salaBox = new JComboBox<>();
        prodekanService.getSveSale().forEach(salaBox::addItem);
        salaBox.setSelectedItem(rez.getSala());

        JComboBox<Nastavnik> nastavnikBox = new JComboBox<>();
        prodekanService.findNastavnici(null, null).forEach(nastavnikBox::addItem);
        nastavnikBox.setSelectedItem(rez.getNastavnik());

        JSpinner datumSpinner = new JSpinner(new SpinnerDateModel(java.sql.Date.valueOf(rez.getDatum()), null, null, java.util.Calendar.DAY_OF_MONTH));
        datumSpinner.setEditor(new JSpinner.DateEditor(datumSpinner, "dd.MM.yyyy"));

        JSpinner pocetakSpinner = new JSpinner(new SpinnerDateModel(java.sql.Time.valueOf(rez.getVrijemePocetka()), null, null, java.util.Calendar.MINUTE));
        pocetakSpinner.setEditor(new JSpinner.DateEditor(pocetakSpinner, "HH:mm"));

        JSpinner krajSpinner = new JSpinner(new SpinnerDateModel(java.sql.Time.valueOf(rez.getVrijemeKraja()), null, null, java.util.Calendar.MINUTE));
        krajSpinner.setEditor(new JSpinner.DateEditor(krajSpinner, "HH:mm"));

        panel.add(new JLabel("Svrha:"));
        panel.add(svrhaField);
        panel.add(new JLabel("Nastavnik:"));
        panel.add(nastavnikBox);
        panel.add(new JLabel("Sala:"));
        panel.add(salaBox);
        panel.add(new JLabel("Datum:"));
        panel.add(datumSpinner);
        panel.add(new JLabel("Vrijeme početka:"));
        panel.add(pocetakSpinner);
        panel.add(new JLabel("Vrijeme kraja:"));
        panel.add(krajSpinner);

        JButton sacuvajBtn = new JButton("✔ Sačuvaj Izmjene");
        sacuvajBtn.addActionListener(e -> {
            try {
                String novaSvrha = svrhaField.getText();
                Sala novaSala = (Sala) salaBox.getSelectedItem();
                Nastavnik noviNastavnik = (Nastavnik) nastavnikBox.getSelectedItem();
                Date noviDatumUtil = (Date) datumSpinner.getValue();
                LocalDate noviDatum = new java.sql.Date(noviDatumUtil.getTime()).toLocalDate();

                Date pocetakDate = (Date) pocetakSpinner.getValue();
                LocalTime pocetak = pocetakDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
                Date krajDate = (Date) krajSpinner.getValue();
                LocalTime kraj = krajDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();

                if (novaSala == null || novaSvrha.trim().isEmpty() || noviNastavnik == null) {
                    throw new RuntimeException("Sva polja moraju biti popunjena.");
                }
                if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) {
                    throw new RuntimeException("Vrijeme početka mora biti prije vremena kraja.");
                }

                RezervacijaDTO dto = new RezervacijaDTO();
                dto.setId(rez.getId());
                dto.setSvrha(novaSvrha);
                dto.setDatum(noviDatum);
                dto.setVrijemePocetka(pocetak);
                dto.setVrijemeKraja(kraj);
                dto.setSalaId(novaSala.getId());
                dto.setNastavnikId(noviNastavnik.getId());

                prodekanService.izmijeniRezervaciju(dto);
                JOptionPane.showMessageDialog(dialog, "Rezervacija je uspješno izmijenjena.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);

                refreshSchedule();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton obrisiBtn = new JButton("🗑 Obriši Rezervaciju");
        obrisiBtn.setForeground(Color.RED);
        obrisiBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(dialog, "Da li ste sigurni da želite obrisati ovu rezervaciju?", "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    prodekanService.obrisiRezervaciju(rez.getId());
                    JOptionPane.showMessageDialog(dialog, "Rezervacija obrisana.");

                    refreshSchedule();
                    dialog.dispose();
                } catch(Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(obrisiBtn);
        bottomPanel.add(sacuvajBtn);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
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
        Integer praviloId = termin.getId();
        final int stariKapacitet = termin.getSala().getKapacitet();
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Uredi Pravilo Termina", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(450, 400);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel(new MigLayout("wrap 2", "[][grow,fill]"));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField predmetField = new JTextField(termin.getPredmet().getNaziv());
        predmetField.setEditable(false);
        JTextField grupaField = new JTextField(termin.getGrupa().getOznaka());
        grupaField.setEditable(false);
        JTextField nastavnikField = new JTextField(termin.getNastavnik().toString());
        nastavnikField.setEditable(false);

        JComboBox<Grupa> grupaBox = new JComboBox<>();
        List<Grupa> grupeZaPredmet = prodekanService.getGrupeZaPredmet(termin.getPredmet().getId());
        grupeZaPredmet.forEach(grupaBox::addItem);
        grupaBox.setSelectedItem(termin.getGrupa());
        grupaBox.addActionListener(e -> {
            Grupa odabranaGrupa = (Grupa) grupaBox.getSelectedItem();
            if (odabranaGrupa != null) {
                nastavnikField.setText(odabranaGrupa.getNastavnik().toString());
            }
        });

        JComboBox<Sala> salaBox = new JComboBox<>();
        prodekanService.getSveSale().forEach(salaBox::addItem);
        salaBox.setSelectedItem(termin.getSala());

        JComboBox<String> danComboBox = new JComboBox<>(new String[]{"PONEDJELJAK", "UTORAK", "SRIJEDA", "ČETVRTAK", "PETAK", "SUBOTA"});
        danComboBox.setSelectedItem(termin.getDan());

        JSpinner pocetakSpinner = new JSpinner(new SpinnerDateModel());
        pocetakSpinner.setEditor(new JSpinner.DateEditor(pocetakSpinner, "HH:mm"));
        pocetakSpinner.setValue(java.sql.Time.valueOf(termin.getVrijemePocetka()));

        JSpinner krajSpinner = new JSpinner(new SpinnerDateModel());
        krajSpinner.setEditor(new JSpinner.DateEditor(krajSpinner, "HH:mm"));
        krajSpinner.setValue(java.sql.Time.valueOf(termin.getVrijemeKraja()));

        panel.add(new JLabel("Predmet:"));
        panel.add(predmetField);
        panel.add(new JLabel("Grupa:"));
        panel.add(grupaBox);
        panel.add(new JLabel("Nastavnik:"));
        panel.add(nastavnikField);
        panel.add(new JSeparator(), "span, growx");
        panel.add(new JLabel("Sala:"));
        panel.add(salaBox);
        panel.add(new JLabel("Dan:"));
        panel.add(danComboBox);
        panel.add(new JLabel("Vrijeme početka:"));
        panel.add(pocetakSpinner);
        panel.add(new JLabel("Vrijeme kraja:"));
        panel.add(krajSpinner);

        JButton sacuvajBtn = new JButton("✔ Sačuvaj Izmjene");
        sacuvajBtn.addActionListener(ev -> {
            try {
                Sala novaSala = (Sala) salaBox.getSelectedItem();
                Grupa novaGrupa = (Grupa) grupaBox.getSelectedItem();
                Date pocetakDate = (Date) pocetakSpinner.getValue();
                Date krajDate = (Date) krajSpinner.getValue();
                LocalTime pocetak = pocetakDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
                LocalTime kraj = krajDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
                String noviDan = (String) danComboBox.getSelectedItem();

                if (novaSala == null || novaGrupa == null) throw new RuntimeException("Morate odabrati salu i grupu.");
                if (pocetak.isAfter(kraj) || pocetak.equals(kraj)) throw new RuntimeException("Vrijeme početka mora biti prije vremena kraja.");

                RasporedDTO dto = new RasporedDTO();
                dto.setId(praviloId);
                dto.setDan(noviDan);
                dto.setVrijemePocetka(pocetak);
                dto.setVrijemeKraja(kraj);
                dto.setSalaId(novaSala.getId());
                dto.setGrupaId(novaGrupa.getId());

                prodekanService.azurirajPraviloRasporeda(dto, stariKapacitet);

                JOptionPane.showMessageDialog(dialog, "Pravilo termina je uspješno ažurirano.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                refreshScheduleByDates(pocetniDatumPrikaza);
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Greška: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton obrisiBtn = new JButton("🗑 Obriši Pravilo");
        obrisiBtn.setForeground(Color.RED);
        obrisiBtn.addActionListener(ev -> {
            int potvrda = JOptionPane.showConfirmDialog(dialog,
                    "Da li ste sigurni da želite obrisati ovo pravilo za cijeli semestar?",
                    "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (potvrda == JOptionPane.YES_OPTION) {
                try {
                    prodekanService.izbrisiPraviloRasporeda(praviloId);
                    JOptionPane.showMessageDialog(dialog, "Pravilo termina je obrisano.", "Uspjeh", JOptionPane.INFORMATION_MESSAGE);
                    refreshScheduleByDates(pocetniDatumPrikaza);
                    dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Greška pri brisanju: " + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(obrisiBtn);
        bottomPanel.add(sacuvajBtn);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(bottomPanel, BorderLayout.SOUTH);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}
