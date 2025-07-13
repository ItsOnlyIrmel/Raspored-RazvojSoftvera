package view.ProdekanPanel;

import dao.SalaDAO;
import dao.ZgradaDAO;
import jakarta.persistence.EntityManager;
import service.ProdekanService;
import model.Zgrada;
import model.Sala;
import util.JPAUtil;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class ZgradeISalePanel extends JPanel {

    private final DefaultListModel<String> zgradeModel = new DefaultListModel<>();
    private final JList<String> zgradeList = new JList<>(zgradeModel);

    private final DefaultListModel<String> saleModel = new DefaultListModel<>();
    private final JList<String> saleList = new JList<>(saleModel);

    private final ProdekanService service;

    public ZgradeISalePanel(ProdekanService service) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


        refreshZgrade();

        JButton dodajZgraduBtn = new JButton("➕ Dodaj zgradu");
        dodajZgraduBtn.addActionListener(e -> {
            String naziv = JOptionPane.showInputDialog(this, "Unesite naziv nove zgrade:");
            if (naziv != null && !naziv.isBlank()) {
                service.dodajZgradu(naziv);
                refreshZgrade();
            }
        });

        JButton obrisiZgraduBtn = new JButton("🗑️ Obriši zgradu");
        obrisiZgraduBtn.addActionListener(e -> {
            String selected = zgradeList.getSelectedValue();
            if (selected != null) {
                int potvrda = JOptionPane.showConfirmDialog(this, "Obrisati zgradu: " + selected + "?");
                if (potvrda == JOptionPane.YES_OPTION) {
                    service.izbrisiZgradu(selected);
                    refreshZgrade();
                    saleModel.clear();
                }
            }
        });

        JButton izmijeniZgraduBtn = new JButton("✏️ Izmijeni zgradu");
        izmijeniZgraduBtn.addActionListener(e -> {
            String selectedZgrada = zgradeList.getSelectedValue();
            if (selectedZgrada == null) {
                JOptionPane.showMessageDialog(this, "Molimo odaberite zgradu koju želite izmijeniti.");
                return;
            }

            String noviNaziv = JOptionPane.showInputDialog(this, "Unesite novi naziv za zgradu:", selectedZgrada);
            if (noviNaziv != null && !noviNaziv.isBlank() && !noviNaziv.equals(selectedZgrada)) {
                service.izmijeniZgradu(selectedZgrada, noviNaziv);
                refreshZgrade();
                saleModel.clear();
            }
        });


        JButton dodajSaluBtn = new JButton("➕ Dodaj salu");
        dodajSaluBtn.addActionListener(e -> {
            String selectedZgrada = zgradeList.getSelectedValue();
            if (selectedZgrada == null) {
                JOptionPane.showMessageDialog(this, "Prvo selektujte zgradu.");
                return;
            }
            String nazivSale = JOptionPane.showInputDialog(this, "Unesite naziv nove sale:");
            if (nazivSale != null && !nazivSale.isBlank()) {
                service.dodajZgraduISalu(selectedZgrada, nazivSale);
                refreshSale(selectedZgrada);
            }
        });

        JButton obrisiSaluBtn = new JButton("🗑️ Obriši salu");
        obrisiSaluBtn.addActionListener(e -> {
            String selectedSala = saleList.getSelectedValue();
            if (selectedSala != null) {
                service.izbrisiSalu(selectedSala);
                String selectedZgrada = zgradeList.getSelectedValue();
                if (selectedZgrada != null) {
                    refreshSale(selectedZgrada);
                }
            }
        });

        JButton izmijeniSaluBtn = new JButton("✏️ Izmijeni salu");
        izmijeniSaluBtn.addActionListener(e -> {
            String selectedSala = saleList.getSelectedValue();
            String selectedZgrada = zgradeList.getSelectedValue();

            if (selectedZgrada == null || selectedSala == null) {
                JOptionPane.showMessageDialog(this, "Odaberite salu i odgovarajuću zgradu.");
                return;
            }

            String noviNaziv = JOptionPane.showInputDialog(this, "Unesite novi naziv za salu:", selectedSala);
            if (noviNaziv != null && !noviNaziv.isBlank() && !noviNaziv.equals(selectedSala)) {
                service.izmijeniSalu(selectedSala, noviNaziv);
                refreshSale(selectedZgrada);
            }
        });


        zgradeList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = zgradeList.getSelectedValue();
                if (selected != null) {
                    refreshSale(selected);
                } else {
                    saleModel.clear();
                }
            }
        });

        JPanel zgradeBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        zgradeBtnPanel.add(dodajZgraduBtn);
        zgradeBtnPanel.add(obrisiZgraduBtn);
        zgradeBtnPanel.add(izmijeniZgraduBtn);

        JPanel zgradePanel = new JPanel(new BorderLayout(5, 5));
        zgradePanel.setBorder(new TitledBorder("Zgrade"));
        zgradePanel.add(new JScrollPane(zgradeList), BorderLayout.CENTER);
        zgradePanel.add(zgradeBtnPanel, BorderLayout.SOUTH);

        JPanel saleBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        saleBtnPanel.add(dodajSaluBtn);
        saleBtnPanel.add(obrisiSaluBtn);
        saleBtnPanel.add(izmijeniSaluBtn);

        JPanel salePanel = new JPanel(new BorderLayout(5, 5));
        salePanel.setBorder(new TitledBorder("Sale u zgradi"));
        salePanel.add(new JScrollPane(saleList), BorderLayout.CENTER);
        salePanel.add(saleBtnPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        centerPanel.add(zgradePanel);
        centerPanel.add(salePanel);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void refreshZgrade() {
        zgradeModel.clear();
        List<Zgrada> zgrade = service.getAllZgrade();
        for (Zgrada z : zgrade) {
            zgradeModel.addElement(z.getNaziv());
        }
    }

    private void refreshSale(String nazivZgrade) {
        saleModel.clear();
        List<Sala> sale = service.getSaleZaZgradu(nazivZgrade);
        for (Sala s : sale) {
            saleModel.addElement(s.getNaziv());
        }
    }

    public void refresh() {
        zgradeModel.clear();
        for (Zgrada z : service.getAllZgrade()) {
            zgradeModel.addElement(z.getNaziv());
        }

        saleModel.clear();
    }
}


