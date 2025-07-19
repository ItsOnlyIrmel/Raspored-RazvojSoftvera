package view;

import controller.RezervacijaController;
import dto.RezervacijaDTO;
import jakarta.persistence.EntityManager;
import model.*;
import org.jdatepicker.impl.DateComponentFormatter;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;
import service.IzvjestajGenerator;
import service.IzvjestajService;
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
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;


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
    private IzvjestajService izvjestajService;
    private JDatePickerImpl datePicker;
    private JComboBox<String> timeComboBox;


    private final DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public NastavnikPanel(Nastavnik nastavnik, NastavnikService nastavnikService) {
        this.nastavnik = nastavnik;
        this.nastavnikService = nastavnikService;
        this.izvjestajService = new IzvjestajService(nastavnikService);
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

    //datum za Termin
    private JDatePickerImpl createDatePicker() {
        UtilDateModel model = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Danas");
        p.put("text.month", "Mjesec");
        p.put("text.year", "Godina");

        JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
        return new JDatePickerImpl(datePanel, new DateComponentFormatter());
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

        JPanel gridPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        roomComboBox = new JComboBox<>();
        // Kreiraj DatePicker i ComboBox za vrijeme
        datePicker = createDatePicker();

        String[] sati = {
                "08:00", "09:00", "10:00", "11:00", "12:00",
                "13:00", "14:00", "15:00", "16:00", "17:00"
        };
        timeComboBox = new JComboBox<>(sati);

        typeComboBox = new JComboBox<>(new String[]{"Nadoknada", "Simpozij", "Seminar", "Odbrana rada", "Drugo"});
        professorField = new JTextField(nastavnik.getUsername());
        professorField.setEditable(false);

        gridPanel.add(new JLabel("Sala:"));
        gridPanel.add(roomComboBox);
        gridPanel.add(new JLabel("Datum:"));
        gridPanel.add(datePicker);
        gridPanel.add(new JLabel("Vrijeme početka:"));
        gridPanel.add(timeComboBox);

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
        Date selectedDate = (Date) datePicker.getModel().getValue();
        String selectedTime = (String) timeComboBox.getSelectedItem();
        String svrha = (String) typeComboBox.getSelectedItem();

        if (sala == null) {
            JOptionPane.showMessageDialog(this, "Odaberite salu.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (selectedDate == null || selectedTime == null) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite datum i vrijeme.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Konverzija u LocalDate i LocalTime
        LocalDate datum = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime pocetak = LocalTime.parse(selectedTime);
        LocalTime kraj = pocetak.plusHours(1); // ili koristi drugo pravilo ako želiš

        RezervacijaDTO dto = new RezervacijaDTO();
        dto.setDatum(datum);
        dto.setVrijemePocetka(pocetak);
        dto.setVrijemeKraja(kraj);
        dto.setSvrha(svrha);
        dto.setSalaId(sala.getId());
        dto.setNastavnikId(nastavnik.getId());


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
            Predmet predmet = r.getPredmet();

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

        // Postavi datum u datePicker
        LocalDate datum = rez.getDatum();
        Calendar cal = Calendar.getInstance();
        cal.set(datum.getYear(), datum.getMonthValue() - 1, datum.getDayOfMonth());
        datePicker.getModel().setDate(datum.getYear(), datum.getMonthValue() - 1, datum.getDayOfMonth());
        datePicker.getModel().setSelected(true);

        // Postavi vrijeme u timeComboBox (format HH:mm)
        String vrijemePocetkaStr = rez.getVrijemePocetka().toString().substring(0, 5);
        timeComboBox.setSelectedItem(vrijemePocetkaStr);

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
        Date selectedDate = (Date) datePicker.getModel().getValue();
        String selectedTime = (String) timeComboBox.getSelectedItem();
        String svrha = (String) typeComboBox.getSelectedItem();

        if (sala == null) {
            JOptionPane.showMessageDialog(this, "Odaberite salu.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (selectedDate == null || selectedTime == null) {
            JOptionPane.showMessageDialog(this, "Molimo odaberite datum i vrijeme.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Konverzija u LocalDate i LocalTime
        LocalDate datum = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime pocetak;
        try {
            pocetak = LocalTime.parse(selectedTime);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Neispravan format vremena.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalTime kraj = pocetak.plusHours(1); // ili drugačije prema pravilu

        RezervacijaDTO dto = new RezervacijaDTO();
        dto.setId(editingReservationId);
        dto.setDatum(datum);
        dto.setVrijemePocetka(pocetak);
        dto.setVrijemeKraja(kraj);
        dto.setSvrha(svrha);
        dto.setSalaId(sala.getId());
        dto.setNastavnikId(nastavnik.getId());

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
        datePicker.getModel().setValue(null); // resetuje datum
        if (roomComboBox.getItemCount() > 0) {
            roomComboBox.setSelectedIndex(0);
        }
        if (timeComboBox.getItemCount() > 0) {
            timeComboBox.setSelectedIndex(0);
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

    private int[] prikaziDijalogZaMjesecIGodinu() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Izbor mjeseca i godine", true);
        dialog.setLayout(new GridLayout(3, 2, 10, 10));

        JLabel mjesecLabel = new JLabel("Mjesec:");
        JLabel godinaLabel = new JLabel("Godina:");

        JComboBox<String> mjesecCombo = new JComboBox<>(new String[]{
                "1 - Januar", "2 - Februar", "3 - Mart", "4 - April", "5 - Maj", "6 - Juni",
                "7 - Juli", "8 - August", "9 - Septembar", "10 - Oktobar", "11 - Novembar", "12 - Decembar"
        });

        int trenutnaGodina = java.time.LocalDate.now().getYear();
        JComboBox<Integer> godinaCombo = new JComboBox<>();
        for (int i = trenutnaGodina - 2; i <= trenutnaGodina + 1; i++) {
            godinaCombo.addItem(i);
        }
        godinaCombo.setSelectedItem(trenutnaGodina);

        JButton potvrdiBtn = new JButton("Generiši");
        JButton odustaniBtn = new JButton("Otkaži");

        final int[] rezultat = new int[]{-1, -1}; // mjesec, godina

        potvrdiBtn.addActionListener(e -> {
            rezultat[0] = mjesecCombo.getSelectedIndex() + 1;
            rezultat[1] = (int) godinaCombo.getSelectedItem();
            dialog.dispose();
        });

        odustaniBtn.addActionListener(e -> {
            dialog.dispose();
        });

        dialog.add(mjesecLabel);
        dialog.add(mjesecCombo);
        dialog.add(godinaLabel);
        dialog.add(godinaCombo);
        dialog.add(potvrdiBtn);
        dialog.add(odustaniBtn);

        dialog.setSize(350, 150);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return rezultat;
    }


    private void generateMonthlyReport() {
        int[] rezultat = prikaziDijalogZaMjesecIGodinu();
        int mjesec = rezultat[0];
        int godina = rezultat[1];

        if (mjesec == -1 || godina == -1) {
            return; // korisnik je otkazao
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Izaberite lokaciju za čuvanje PDF izvještaja");

        int choice = chooser.showSaveDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            return; // korisnik je otkazao izbor
        }

        String odabranaPutanja = chooser.getSelectedFile().getAbsolutePath();
        if (!odabranaPutanja.endsWith(".pdf")) {
            odabranaPutanja += ".pdf";
        }

        boolean uspjeh = izvjestajService.generisiMjesečniIzvjestaj(nastavnik, mjesec, godina, odabranaPutanja);

        if (uspjeh) {
            JOptionPane.showMessageDialog(rezervacijeView, "Izvještaj je uspješno generisan:\n" + odabranaPutanja, "Izvještaj", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(rezervacijeView, "Desila se greška pri generisanju izvještaja.", "Greška", JOptionPane.ERROR_MESSAGE);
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
