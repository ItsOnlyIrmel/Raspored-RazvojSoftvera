package view;

import controller.PredmetController;
import model.Prodekan;
import model.Rezervacija;
import model.TipGrupe;
import service.ProdekanService;
import util.JPAUtil;

import jakarta.persistence.EntityManager;
import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;

public class ProdekanPanel extends JFrame {

    private final Prodekan prodekan;
    private final ProdekanService service;
    private final PredmetController predmetController;

    private JComboBox<model.Predmet> cmbPredmeti;
    private JComboBox<model.Nastavnik> cmbNastavnici;
    private JComboBox<model.Semestar> cmbSemestri;

    //-----
    public ProdekanPanel(Prodekan prodekan) {
        this.prodekan = prodekan;
        EntityManager em = JPAUtil.getEntityManager();
        this.service = new ProdekanService(em);
        this.predmetController = new PredmetController(service); // Pass service, ne EntityManager!

        setTitle("Prodekan panel - " + prodekan.getUsername());
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);;
        //refreshLista();
        initComponents();
        setVisible(true);
    }

    private void initComponents() {
        //ja dodo
// Napuni ComboBox za Predmete
        cmbPredmeti = new JComboBox<>();
        for (model.Predmet p : service.getAllPredmeti()) {
            cmbPredmeti.addItem(p);
        }


// Napuni ComboBox za Nastavnike
        cmbNastavnici = new JComboBox<>();
        for (model.Nastavnik n : service.getAllNastavnici()) {
            cmbNastavnici.addItem(n);
        }

// Napuni ComboBox za Semestre
        cmbSemestri = new JComboBox<>();
        for (model.Semestar s : service.getAllSemestri()) {
            cmbSemestri.addItem(s);
        }
        //ja--------------------------------------
        setLayout(new GridLayout(0, 1, 5, 5));

        // ✔ Zgrada i sala
        JTextField txtZgrada = new JTextField();
        JTextField txtSala = new JTextField();
        JButton btnZgradaSala = new JButton("Dodaj zgradu i salu");
        btnZgradaSala.addActionListener(e -> {
            service.dodajZgraduISalu(txtZgrada.getText(), txtSala.getText());
            JOptionPane.showMessageDialog(this, "Zgrada i sala dodani.");
        });

        add(new JLabel("Naziv zgrade:")); add(txtZgrada);
        add(new JLabel("Naziv sale:")); add(txtSala);
        add(btnZgradaSala);

        // ✔ Predmet
        JTextField txtPredmet = new JTextField();
        JTextField txtSemestar = new JTextField();
        JTextField txtUsmjerenjeZaPredmet = new JTextField(); // novo polje
        JButton btnPredmet = new JButton("Dodaj predmet");

        btnPredmet.addActionListener(e -> {
            try {
                String naziv = txtPredmet.getText();
                int semestar = Integer.parseInt(txtSemestar.getText());
                String usmjerenjeNaziv = txtUsmjerenjeZaPredmet.getText();

                dto.PredmetDTO dto = new dto.PredmetDTO();
                dto.setNaziv(naziv);
                dto.setSemestar(semestar);

                predmetController.dodajPredmet(dto, usmjerenjeNaziv);
                JOptionPane.showMessageDialog(this, "Predmet dodat.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
            }

            model.Predmet p = new model.Predmet();
            p.setNaziv(txtPredmet.getText());
            p.setSemestar(Integer.parseInt(txtSemestar.getText()));
            //service.dodajPredmet(p.getNaziv());
            JOptionPane.showMessageDialog(this, "Predmet dodat.");
        });

        add(new JLabel("Naziv predmeta:")); add(txtPredmet);
        add(new JLabel("Semestar (broj):")); add(txtSemestar);
        add(new JLabel("Usmjerenje za predmet:")); add(txtUsmjerenjeZaPredmet);
        add(btnPredmet);
        // ✔ Usmjerenje
        JTextField txtUsmjerenje = new JTextField();
        JButton btnUsmjerenje = new JButton("Dodaj usmjerenje");
        btnUsmjerenje.addActionListener(e -> {
            model.Usmjerenje u = new model.Usmjerenje();
            u.setNaziv(txtUsmjerenje.getText());
            service.dodajUsmjerenje(u.getNaziv());
            JOptionPane.showMessageDialog(this, "Usmjerenje dodano.");
        });

        add(new JLabel("Naziv usmjerenja:")); add(txtUsmjerenje);
        add(btnUsmjerenje);

        // ✔ Povezivanje
        JTextField txtPredmetId = new JTextField();
        JTextField txtUsmjerenjeId = new JTextField();
        JButton btnPovezi = new JButton("Poveži predmet i usmjerenje");
        btnPovezi.addActionListener(e -> {
            service.poveziPredmetIUsmjerenje(
                    Integer.parseInt(txtPredmetId.getText()),
                    Integer.parseInt(txtUsmjerenjeId.getText()));
            JOptionPane.showMessageDialog(this, "Povezano.");
        });

        add(new JLabel("ID predmeta:")); add(txtPredmetId);
        add(new JLabel("ID usmjerenja:")); add(txtUsmjerenjeId);
        add(btnPovezi);

        // ✔ Semestar
        JTextField txtNazivSemestra = new JTextField();
        JTextField txtGodina = new JTextField();
        JButton btnSemestar = new JButton("Dodaj semestar");
        btnSemestar.addActionListener(e -> {
            model.Semestar s = new model.Semestar();
            s.setNaziv(txtNazivSemestra.getText());
            s.setAkademskaGodina(txtGodina.getText());
            service.dodajSemestar(s);
            JOptionPane.showMessageDialog(this, "Semestar dodat.");
        });

        add(new JLabel("Naziv semestra:")); add(txtNazivSemestra);
        add(new JLabel("Akademska godina:")); add(txtGodina);
        add(btnSemestar);

        // ✔ Nastavnik
        JTextField txtImeNastavnika = new JTextField();
        JTextField txtSifraNastavnika = new JTextField();
        JTextField txtOdsjekNastavnika = new JTextField();
        JTextField txtZvanjeNastavnika = new JTextField();
        JButton btnNastavnik = new JButton("Dodaj nastavnika");
        btnNastavnik.addActionListener(e -> {
            model.Nastavnik n = new model.Nastavnik();
            n.setUsername(txtImeNastavnika.getText());
            n.setPassword(txtSifraNastavnika.getText());
            n.setOdsjek(txtOdsjekNastavnika.getText());
            n.setZvanje(txtZvanjeNastavnika.getText());
            service.dodajNastavnika(n);
            JOptionPane.showMessageDialog(this, "Nastavnik dodat.");
        });
        add(new JLabel("Ime nastavnika:")); add(txtImeNastavnika);
        add(new JLabel("Sifra:")); add(txtSifraNastavnika);
        add(new JLabel("Odsjek:")); add(txtOdsjekNastavnika);
        add(new JLabel("Zvanje:")); add(txtZvanjeNastavnika);
        add(btnNastavnik);
        /*
        // ✔ Grupa
        JTextField txtGrupaOznaka = new JTextField();
        JComboBox<TipGrupe> cmbTip = new JComboBox<>(TipGrupe.values());
        JTextField txtPredmetG = new JTextField();
        JTextField txtSemestarG = new JTextField();
        JTextField txtNastavnikG = new JTextField();
        JButton btnGrupa = new JButton("Kreiraj grupu");

        btnGrupa.addActionListener(e -> {
            service.kreirajGrupu(
                    txtGrupaOznaka.getText(),
                    (TipGrupe) cmbTip.getSelectedItem(),
                    Long.parseLong(txtPredmetG.getText()),
                    Long.parseLong(txtSemestarG.getText()),
                    Long.parseLong(txtNastavnikG.getText())
            );
            JOptionPane.showMessageDialog(this, "Grupa kreirana.");
        });

        add(new JLabel("Oznaka grupe:")); add(txtGrupaOznaka);
        add(new JLabel("Tip grupe:")); add(cmbTip);
        add(new JLabel("ID predmeta:")); add(txtPredmetG);
        add(new JLabel("ID semestra:")); add(txtSemestarG);
        add(new JLabel("ID nastavnika:")); add(txtNastavnikG);
        add(btnGrupa);
        */

        JTextField txtGrupaOznaka = new JTextField();
        JComboBox<TipGrupe> cmbTip = new JComboBox<>(TipGrupe.values());
        JButton btnGrupa = new JButton("Kreiraj grupu");

        btnGrupa.addActionListener(e -> {
            model.Predmet odabraniPredmet = (model.Predmet) cmbPredmeti.getSelectedItem();
            model.Semestar odabraniSemestar = (model.Semestar) cmbSemestri.getSelectedItem();
            model.Nastavnik odabraniNastavnik = (model.Nastavnik) cmbNastavnici.getSelectedItem();

            if (odabraniPredmet == null || odabraniSemestar == null || odabraniNastavnik == null) {
                JOptionPane.showMessageDialog(this, "Molim izaberite predmet, semestar i nastavnika.");
                return;
            }

            service.kreirajGrupu(
                    txtGrupaOznaka.getText(),
                    (TipGrupe) cmbTip.getSelectedItem(),
                    odabraniPredmet.getId(),
                    odabraniSemestar.getId(),
                    odabraniNastavnik.getId()
            );

            JOptionPane.showMessageDialog(this, "Grupa kreirana.");
        });

        add(new JLabel("Oznaka grupe:")); add(txtGrupaOznaka);
        add(new JLabel("Tip grupe:")); add(cmbTip);
        add(new JLabel("Predmet:")); add(cmbPredmeti);
        add(new JLabel("Semestar:")); add(cmbSemestri);
        add(new JLabel("Nastavnik:")); add(cmbNastavnici);
        add(btnGrupa);

        // ✔ Čas u raspored
        JTextField txtPredmetR = new JTextField();
        JTextField txtSalaR = new JTextField();
        JTextField txtGrupaR = new JTextField();
        JTextField txtNastavnikR = new JTextField();
        JTextField txtDan = new JTextField();
        JTextField txtPocetak = new JTextField();
        JTextField txtKraj = new JTextField();
        JTextField txtTipCasa = new JTextField();
        JButton btnRaspored = new JButton("Dodaj čas");

        btnRaspored.addActionListener(e -> {
            service.dodajTerminURaspored(
                    Integer.parseInt(txtPredmetR.getText()),
                    Integer.parseInt(txtSalaR.getText()),
                    Integer.parseInt(txtGrupaR.getText()),
                    Integer.parseInt(txtNastavnikR.getText()),
                    txtDan.getText(),
                    LocalTime.parse(txtPocetak.getText()),
                    LocalTime.parse(txtKraj.getText()),
                    TipGrupe.valueOf(txtTipCasa.getText().toUpperCase())
            );
            JOptionPane.showMessageDialog(this, "Čas dodat.");
        });

        add(new JLabel("ID predmeta:")); add(txtPredmetR);
        add(new JLabel("ID sale:")); add(txtSalaR);
        add(new JLabel("ID grupe:")); add(txtGrupaR);
        add(new JLabel("ID nastavnika:")); add(txtNastavnikR);
        add(new JLabel("Dan (Ponedjeljak):")); add(txtDan);
        add(new JLabel("Vrijeme početka (HH:mm):")); add(txtPocetak);
        add(new JLabel("Vrijeme kraja (HH:mm):")); add(txtKraj);
        add(new JLabel("Tip grupe: ")); add(txtTipCasa);
        add(btnRaspored);
        setVisible(true);
    }
    private void refreshLista() {
        // to do
    }
}
