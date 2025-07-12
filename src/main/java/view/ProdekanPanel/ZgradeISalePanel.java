package view.ProdekanPanel;

import service.ProdekanService;
import model.Zgrada;
import model.Sala;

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

        // Učitaj zgrade
        refreshZgrade();

        // ➕ Dodaj zgradu
        JButton dodajZgraduBtn = new JButton("➕ Dodaj zgradu");
        dodajZgraduBtn.addActionListener(e -> {
            String naziv = JOptionPane.showInputDialog(this, "Unesite naziv nove zgrade:");
            if (naziv != null && !naziv.isBlank()) {
                service.dodajZgradu(naziv);
                refreshZgrade();
            }
        });

        // 🗑️ Obriši zgradu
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

        // ➕ Dodaj salu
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

        // 🗑️ Obriši salu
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

        // 👂 Promjena selekcije zgrade prikazuje sale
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

        // 📄 Layout
        JPanel zgradeBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        zgradeBtnPanel.add(dodajZgraduBtn);
        zgradeBtnPanel.add(obrisiZgraduBtn);

        JPanel zgradePanel = new JPanel(new BorderLayout(5, 5));
        zgradePanel.setBorder(new TitledBorder("Zgrade"));
        zgradePanel.add(new JScrollPane(zgradeList), BorderLayout.CENTER);
        zgradePanel.add(zgradeBtnPanel, BorderLayout.SOUTH);

        JPanel saleBtnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        saleBtnPanel.add(dodajSaluBtn);
        saleBtnPanel.add(obrisiSaluBtn);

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
        List<Zgrada> zgrade = service.getAllZgrade(); // Ovu metodu dodajemo
        for (Zgrada z : zgrade) {
            zgradeModel.addElement(z.getNaziv());
        }
    }

    private void refreshSale(String nazivZgrade) {
        saleModel.clear();
        List<Sala> sale = service.getSaleZaZgradu(nazivZgrade); // Ovu metodu dodajemo
        for (Sala s : sale) {
            saleModel.addElement(s.getNaziv());
        }
    }

    public void refresh() {
        // ponovo učitaj sve zgrade i sale
        zgradeModel.clear();
        for (Zgrada z : service.getAllZgrade()) {
            zgradeModel.addElement(z.getNaziv());
        }
    
        saleModel.clear();
        // možeš po defaultu odabrati prvu zgradu ako želiš automatski prikaz njenih sala
    }
    
}


