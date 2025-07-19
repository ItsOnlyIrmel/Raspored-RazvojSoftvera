package view;

import controller.RezervacijaController;
import dto.RezervacijaDTO;
import jakarta.persistence.EntityManager;
import model.*;
import service.IzvjestajGenerator;
import service.NastavnikService;
import util.JPAUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.html.parser.Entity;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class NastavnikPanel extends JPanel {
    private Nastavnik nastavnik;  // The logged-in nastavnik
    private NastavnikService nastavnikService;
    private RezervacijaController rezervacijaController;
    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private JPanel rasporedView;
    private JPanel startView;
    private JPanel rezervacijeView;
    private JPanel reservationTableOnlyPanel;
    private JTable rasporedTable;
    private DefaultTableModel rasporedModel;

    private JComboBox<Sala> roomComboBox;
    private JTextField timeField;
    private JComboBox<String> typeComboBox;
    private JTextField professorField;
    private JTable scheduleTable;
    private DefaultTableModel scheduleModel;

    private JButton createOrUpdateButton;
    private boolean editMode = false;
    private int editingRow = -1;
    private Integer editingReservationId = null;

    private final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public NastavnikPanel(Nastavnik nastavnik, NastavnikService nastavnikService) {
        this.nastavnik = nastavnik;
        this.nastavnikService = nastavnikService;
        this.rezervacijaController = new RezervacijaController(nastavnikService);
        setLayout(new BorderLayout());

        // ==== Top Buttons ====
        //JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        //JButton rasporedButton = new JButton("Raspored");
        //JButton rezervacijeButton = new JButton("Rezervacije");

        //topButtonPanel.add(rasporedButton);
        //topButtonPanel.add(rezervacijeButton);

        // ==== Card Layout Panel ====
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);

        createRasporedView();
        createRezervacijeView();
        createStartview();
        cardsPanel.add(startView, "start");
        cardsPanel.add(rezervacijeView, "rezervacije");
        cardsPanel.add(rasporedView, "raspored");

        //rasporedButton.addActionListener(e -> {
        //  loadRasporedForNastavnik();  // load schedule on demand
        //   cardLayout.show(cardsPanel, "raspored");
        //});

        //rezervacijeButton.addActionListener(e -> {
        //    loadFullSchedule();
        //    cardLayout.show(cardsPanel, "rezervacije");
        //});

        //add(topButtonPanel, BorderLayout.NORTH);
        //add(cardsPanel, BorderLayout.CENTER);

        // Set professorField to logged-in nastavnik username (or name)
        professorField.setText(nastavnik.getUsername());
        professorField.setEditable(false); // prevent editing if desired

        // Load rooms from DB into comboBox
        loadRoomsFromDB();
        loadFullSchedule();
        add(cardsPanel, BorderLayout.CENTER);
        cardLayout.show(cardsPanel, "start");
    }

    private void createStartview() {
        startView = new JPanel();
        startView.setLayout(new BoxLayout(startView, BoxLayout.Y_AXIS));
        startView.setBorder(BorderFactory.createEmptyBorder(100, 200, 100, 200));

        JButton rasporedBtn = new JButton("Raspored");
        JButton rezervacijeBtn = new JButton("Rezervacije");
        JButton sviRasporediBtn = new JButton("Svi rasporedi");

        // Uniform button size
        Dimension buttonSize = new Dimension(200, 50);
        rasporedBtn.setMaximumSize(buttonSize);
        rezervacijeBtn.setMaximumSize(buttonSize);
        sviRasporediBtn.setMaximumSize(buttonSize);

        // Add spacing and alignment
        rasporedBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        rezervacijeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sviRasporediBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        startView.add(rasporedBtn);
        startView.add(Box.createRigidArea(new Dimension(0, 20)));
        startView.add(rezervacijeBtn);
        startView.add(Box.createRigidArea(new Dimension(0, 20)));
        startView.add(sviRasporediBtn);

        // Actions
        rasporedBtn.addActionListener(e -> {
            loadRasporedForNastavnik();
            cardLayout.show(cardsPanel, "raspored");
        });

        rezervacijeBtn.addActionListener(e -> {
            loadFullSchedule();
            cardLayout.show(cardsPanel, "rezervacije");
        });

        // sviRasporediBtn has no action yet
    }



    private void createRasporedView() {
        rasporedView = new JPanel(new BorderLayout(20, 20));
        rasporedView.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // ==== Top Buttons Centered ====
        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton rasporedButton = new JButton("Raspored");
        JButton rezervacijeButton = new JButton("Rezervacije");

        // Style buttons (optional color customization)
        Color accentColor = new Color(70, 130, 180); // SteelBlue
        rasporedButton.setBackground(accentColor);
        rasporedButton.setForeground(Color.WHITE);
        rasporedButton.setFocusPainted(false);
        rasporedButton.setFont(new Font("SansSerif", Font.BOLD, 13));

        rezervacijeButton.setBackground(accentColor);
        rezervacijeButton.setForeground(Color.WHITE);
        rezervacijeButton.setFocusPainted(false);
        rezervacijeButton.setFont(new Font("SansSerif", Font.BOLD, 13));

        rasporedButton.addActionListener(e -> {
            loadRasporedForNastavnik();
            cardLayout.show(cardsPanel, "raspored");
        });

        rezervacijeButton.addActionListener(e -> {
            loadFullSchedule();
            cardLayout.show(cardsPanel, "rezervacije");
        });

        topButtonPanel.add(rasporedButton);
        topButtonPanel.add(rezervacijeButton);
        rasporedView.add(topButtonPanel, BorderLayout.NORTH);

        // === Table Data ===
        String[] days = {"Ponedjeljak", "Utorak", "Srijeda", "Četvrtak", "Petak"};
        String[] hours = {"08:00", "09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00"};
        String[][] data = new String[hours.length][days.length];

        rasporedModel = new DefaultTableModel(data, days) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rasporedTable = new JTable(rasporedModel);
        rasporedTable.setRowHeight(40);
        rasporedTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        rasporedTable.getTableHeader().setBackground(new Color(220, 230, 240));
        rasporedTable.getTableHeader().setOpaque(true);
        rasporedTable.setGridColor(new Color(180, 180, 180));
        rasporedTable.setDefaultRenderer(Object.class, new ColoredCellRenderer());
        rasporedTable.setShowGrid(true);

        // === Row Header (for hours) ===
        JList<String> rowHeader = new JList<>(hours);
        rowHeader.setFixedCellWidth(60);
        rowHeader.setFixedCellHeight(rasporedTable.getRowHeight());
        rowHeader.setCellRenderer(new RowHeaderRenderer(rasporedTable));
        rowHeader.setBackground(new Color(240, 240, 240));
        rowHeader.setFont(new Font("SansSerif", Font.PLAIN, 12));

        // === Scroll Pane with Table ===
        JScrollPane scrollPane = new JScrollPane(rasporedTable);
        scrollPane.setRowHeaderView(rowHeader);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Raspored časova"));

        rasporedView.add(scrollPane, BorderLayout.CENTER);

    }

    private static class ColoredCellRenderer extends DefaultTableCellRenderer {
        private final Map<String, Color> colorMap = new HashMap<>();
        private final Random random = new Random();

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (value != null && !value.toString().trim().isEmpty()) {
                String stringValue = value.toString();

                // If we haven't assigned a color for this value, generate and store one
                colorMap.computeIfAbsent(stringValue, k -> new Color(
                        150 + random.nextInt(100),
                        150 + random.nextInt(100),
                        150 + random.nextInt(100)
                ));

                c.setBackground(colorMap.get(stringValue));
                c.setForeground(Color.BLACK);
            } else {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }

            return c;
        }
    }


    private void createRezervacijeView() {
        rezervacijeView = new JPanel(new BorderLayout(20, 20));
        rezervacijeView.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30)); // Padding

        // === Top Navigation Buttons ===
        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton rasporedButton = new JButton("Raspored");
        JButton rezervacijeButton = new JButton("Rezervacije");

        topButtonPanel.add(rasporedButton);
        topButtonPanel.add(rezervacijeButton);

        rasporedButton.addActionListener(e -> {
            loadRasporedForNastavnik();
            cardLayout.show(cardsPanel, "raspored");
        });

        rezervacijeButton.addActionListener(e -> {
            loadFullSchedule();
            cardLayout.show(cardsPanel, "rezervacije");
        });

        // === Form Panel ===
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createTitledBorder("Nova rezervacija"));

        JPanel gridPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        roomComboBox = new JComboBox<>();
        timeField = new JTextField("YYYY-MM-DD HH:MM");
        typeComboBox = new JComboBox<>(new String[]{"Nadoknada", "Simpozij", "Seminar", "Odbrana rada", "Drugo"});
        professorField = new JTextField(nastavnik.getUsername());
        professorField.setEditable(false);

        gridPanel.add(new JLabel("Sala:"));
        gridPanel.add(roomComboBox);
        gridPanel.add(new JLabel("Termin:"));
        gridPanel.add(timeField);
        gridPanel.add(new JLabel("Svrha:"));
        gridPanel.add(typeComboBox);
        gridPanel.add(new JLabel("Odgovorna osoba:"));
        gridPanel.add(professorField);

        gridPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.add(gridPanel);

        // Form Buttons
        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        createOrUpdateButton = new JButton("Kreiraj rezervaciju");
        createOrUpdateButton.addActionListener(e -> {
            if (editMode) {
                saveEditedReservation();
            } else {
                createReservation();
            }
        });

        JButton editButton = new JButton("Izmijeni rezervaciju");
        editButton.addActionListener(e -> prepareReservationEdit());

        formButtons.add(createOrUpdateButton);
        formButtons.add(editButton);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(formButtons);

        // === Table Panel ===
        scheduleModel = new DefaultTableModel(new Object[]{"ID", "Sala", "Termin", "Nastavnik", "Svrha"}, 0);
        scheduleTable = new JTable(scheduleModel);
        scheduleTable.setRowHeight(24);
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.removeColumn(scheduleTable.getColumnModel().getColumn(0)); // Hide ID column

        JScrollPane tableScrollPane = new JScrollPane(scheduleTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Rezervisani termini"));

        // === Bottom Action Buttons ===
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        JButton refreshButton = new JButton("Osvježi");
        JButton deleteButton = new JButton("Obriši rezervaciju");
        JButton reportButton = new JButton("Mjesečni izvještaj");
        JButton allReservationsButton = new JButton("Sve rezervacije");

        refreshButton.addActionListener(e -> loadFullSchedule());
        deleteButton.addActionListener(e -> deleteOwnReservation());
        reportButton.addActionListener(e -> generateMonthlyReport());
        allReservationsButton.addActionListener(e -> loadAllReservations());

        bottomButtons.add(refreshButton);
        bottomButtons.add(deleteButton);
        bottomButtons.add(reportButton);
        bottomButtons.add(allReservationsButton);

        // === Layout Assembly ===
        rezervacijeView.add(topButtonPanel, BorderLayout.NORTH);
        rezervacijeView.add(formPanel, BorderLayout.WEST);
        rezervacijeView.add(tableScrollPane, BorderLayout.CENTER);
        rezervacijeView.add(bottomButtons, BorderLayout.SOUTH);
    }

    private void loadRoomsFromDB() {
        roomComboBox.removeAllItems();
        List<Sala> sale = nastavnikService.getSveSale();
        for (Sala s : sale) {
            roomComboBox.addItem(s);
        }
    }

    private void createReservation() {
        Sala sala = (Sala) roomComboBox.getSelectedItem();
        String terminText = timeField.getText().trim();
        String svrha = (String) typeComboBox.getSelectedItem();

        if (sala == null) {
            JOptionPane.showMessageDialog(this, "Odaberite salu.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (terminText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Unesite termin.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalDateTime termin;
        try {
            termin = LocalDateTime.parse(terminText, dtFormatter);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Neispravan format termina. Koristite yyyy-MM-dd HH:mm", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate datum = termin.toLocalDate();
        LocalTime pocetak = termin.toLocalTime();
        LocalTime kraj = pocetak.plusHours(1); // assuming 1-hour reservation; adjust if you want user to input end time separately

        RezervacijaDTO dto = new RezervacijaDTO();
        dto.setDatum(datum);
        dto.setVrijemePocetka(pocetak);
        dto.setVrijemeKraja(kraj);
        dto.setSvrha(svrha);
        dto.setSalaId(sala.getId());
        boolean success = rezervacijaController.dodajRezervaciju(dto);
        if (success) {
            JOptionPane.showMessageDialog(this, "Rezervacija uspješno kreirana.");
            clearFormFields();
            loadFullSchedule();
        } else {
            JOptionPane.showMessageDialog(this, "Termin je zauzet ili nevažeći.", "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }




    private void loadRasporedForNastavnik() {
        List<Raspored> rasporedi = nastavnikService.getRasporedZaNastavnika(nastavnik.getId());

        String[] days = {"Ponedjeljak", "Utorak", "Srijeda", "Četvrtak", "Petak"};
        String[] hours = {
                "08:00", "09:00", "10:00", "11:00", "12:00",
                "13:00", "14:00", "15:00", "16:00", "17:00"
        };

        for (int i = 0; i < hours.length; i++) {
            for (int j = 0; j < days.length; j++) {
                rasporedModel.setValueAt("", i, j);
            }
        }

        Map<String, Integer> dayToCol = new HashMap<>();
        for (int i = 0; i < days.length; i++) {
            dayToCol.put(days[i].toLowerCase(), i);
        }

        Map<String, Integer> hourToRow = new HashMap<>();
        for (int i = 0; i < hours.length; i++) {
            hourToRow.put(hours[i], i);
        }

        for (Raspored r : rasporedi) {
            String dan = r.getDan().toLowerCase();
            LocalTime start = r.getVrijemePocetka();
            LocalTime end = r.getVrijemeKraja();
            Predmet predmet = r.getGrupa().getPredmet();

            Integer col = dayToCol.get(dan);
            if (col == null) {
                System.err.println("Nepoznat dan: " + dan);
                continue;
            }

            // Fill all relevant rows based on time span
            for (LocalTime time = start; time.isBefore(end); time = time.plusHours(1)) {
                String hourStr = time.toString().substring(0, 5);
                Integer row = hourToRow.get(hourStr);
                if (row == null) {
                    System.err.println("Nepoznato vrijeme: " + hourStr);
                    continue;
                }
                rasporedModel.setValueAt(predmet != null ? predmet.getNaziv() : "", row, col);
            }
        }

        rasporedModel.fireTableDataChanged();
    }



    private void prepareReservationEdit() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo izaberite rezervaciju iz tabele za izmjenu.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer reservationId = (Integer) scheduleModel.getValueAt(selectedRow, 0);
        Rezervacija rez = nastavnikService.findRezervacijaById(reservationId);
        if (rez == null) {
            JOptionPane.showMessageDialog(this, "Rezervacija nije pronađena u bazi.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        roomComboBox.setSelectedItem(rez.getSala());
        LocalDateTime termin = LocalDateTime.of(rez.getDatum(), rez.getVrijemePocetka());
        timeField.setText(termin.format(dtFormatter));
        professorField.setText(nastavnik.getUsername());
        typeComboBox.setSelectedItem(rez.getSvrha());

        editMode = true;
        editingRow = selectedRow;
        editingReservationId = reservationId;
        createOrUpdateButton.setText("Sačuvaj izmjene");
    }

    private void saveEditedReservation() {
        if (editingRow == -1 || editingReservationId == null) return;

        Sala sala = (Sala) roomComboBox.getSelectedItem();
        String terminText = timeField.getText().trim();
        String svrha = (String) typeComboBox.getSelectedItem();

        if (sala == null) {
            JOptionPane.showMessageDialog(this, "Odaberite salu.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (terminText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Unesite termin.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalDateTime termin;
        try {
            termin = LocalDateTime.parse(terminText, dtFormatter);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Neispravan format termina. Koristite yyyy-MM-dd HH:mm", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate datum = termin.toLocalDate();
        LocalTime pocetak = termin.toLocalTime();
        LocalTime kraj = pocetak.plusHours(1); // or handle separately

        RezervacijaDTO dto = new RezervacijaDTO();
        dto.setId(editingReservationId);
        dto.setDatum(datum);
        dto.setVrijemePocetka(pocetak);
        dto.setVrijemeKraja(kraj);
        dto.setSvrha(svrha);
        boolean success = rezervacijaController.izmijeniRezervaciju(dto);
        if (success) {
            JOptionPane.showMessageDialog(this, "Rezervacija uspješno izmijenjena.");
            clearFormFields();
            loadFullSchedule();

            editMode = false;
            editingRow = -1;
            editingReservationId = null;
            createOrUpdateButton.setText("Kreiraj rezervaciju");
        } else {
            JOptionPane.showMessageDialog(this, "Nije moguće sačuvati izmjene.", "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFormFields() {
        timeField.setText("YYYY-MM-DD HH:MM");
        if (roomComboBox.getItemCount() > 0) {
            roomComboBox.setSelectedIndex(0);
        }
        typeComboBox.setSelectedIndex(0);
    }

    private void deleteOwnReservation() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Molimo izaberite rezervaciju za brisanje.", "Upozorenje", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = scheduleTable.convertRowIndexToModel(selectedRow);
        Integer reservationId = (Integer) scheduleModel.getValueAt(modelRow, 0);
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
                loadFullSchedule();
            } else {
                JOptionPane.showMessageDialog(this, "Greška pri brisanju rezervacije.", "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadAllReservations() {
        scheduleModel.setRowCount(0); // clear current rows
        List<Rezervacija> rezervacije = nastavnikService.getSveRezervacije();
        for (Rezervacija rez : rezervacije) {
            scheduleModel.addRow(new Object[]{
                    rez.getId(),
                    rez.getSala(),
                    rez.getDatum() + " " + rez.getVrijemePocetka(),
                    rez.getNastavnik().getUsername(),
                    rez.getSvrha()
            });
        }
    }

    private void loadFullSchedule() {
        scheduleModel.setRowCount(0); // clear current rows
        List<Rezervacija> rezervacije = nastavnikService.getMojeRezervacije();
        for (Rezervacija rez : rezervacije) {
            scheduleModel.addRow(new Object[]{
                    rez.getId(),
                    rez.getSala(),
                    rez.getDatum() + " " + rez.getVrijemePocetka(),
                    rez.getNastavnik().getUsername(),
                    rez.getSvrha()
            });
        }
    }

    private void generateMonthlyReport() {
        try {
            // 1. Ask user for month and year (simple input dialogs)
            String mjesecStr = JOptionPane.showInputDialog(rezervacijeView, "Unesite broj mjeseca (1-12):", "Mjesečni izvještaj", JOptionPane.QUESTION_MESSAGE);
            if (mjesecStr == null) return; // user canceled
            int mjesec = Integer.parseInt(mjesecStr);
            if (mjesec < 1 || mjesec > 12) {
                JOptionPane.showMessageDialog(rezervacijeView, "Neispravan mjesec!", "Greška", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String godinaStr = JOptionPane.showInputDialog(rezervacijeView, "Unesite godinu (npr. 2025):", "Mjesečni izvještaj", JOptionPane.QUESTION_MESSAGE);
            if (godinaStr == null) return;
            int godina = Integer.parseInt(godinaStr);

            // 2. Get raspored and rezervacije for the month from service
            List<Raspored> rasporedi = nastavnikService.getRasporedZaMjesec(nastavnik.getId(), mjesec, godina);
            List<Rezervacija> rezervacije = nastavnikService.getRezervacijeZaMjesec(nastavnik.getId(), mjesec, godina);

            // 3. Define path to save PDF (for example, user's home directory + fixed filename)
            String userHome = System.getProperty("user.home");
            String putanja = userHome + "/izvjestaj_" + mjesec + "_" + godina + ".pdf";

            // 4. Call IzvjestajGenerator to create PDF
            service.IzvjestajGenerator.generisiIzvjestajPDF(rasporedi, rezervacije, putanja, String.valueOf(mjesec), godina);

            // 5. Notify user
            JOptionPane.showMessageDialog(rezervacijeView, "Izvještaj je uspješno generisan:\n" + putanja, "Izvještaj", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(rezervacijeView, "Unesite validne numeričke vrijednosti za mjesec i godinu.", "Greška", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(rezervacijeView, "Greška pri generisanju izvještaja:\n" + ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }


    private void showOnlyReservations() {
        // This can filter or display all reservations.
        // Here we just reload all from DB
        loadFullSchedule();
    }

    // Renderer for the row header in raspored view
    static class RowHeaderRenderer extends JLabel implements ListCellRenderer<String> {
        RowHeaderRenderer(JTable table) {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setForeground(table.getTableHeader().getForeground());
            setBackground(table.getTableHeader().getBackground());
            setFont(table.getTableHeader().getFont());
        }

        public Component getListCellRendererComponent(JList<? extends String> list, String value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            setText(value);
            return this;
        }
    }
}
