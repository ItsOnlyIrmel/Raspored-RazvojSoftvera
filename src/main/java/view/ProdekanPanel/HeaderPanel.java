package view.ProdekanPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class HeaderPanel extends JPanel {
    private final ProdekanPanel parentPanel;

    private static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);


    private static final Color ZELENA = new Color(144, 238, 144);
    private static final Color SVJETLO_PLAVA = new Color(173, 216, 230);
    private static final Color ZUTA = new Color(255, 255, 153);
    private static final Color LJUBICASTA = new Color(221, 160, 221);
    private static final Color ROZA = new Color(255, 182, 193);
    private static final Color NARANDZASTA = new Color(255, 165, 0);
    private static final Color TAMNA_PLAVA = new Color(70, 130, 180);
    private static final Color SIVA = new Color(150, 150, 150);

    public HeaderPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;

        setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)));

        JButton glavniMeniBtn = createStyledButton("Glavni Meni", SIVA);
        JButton zgradeISaleBtn = createStyledButton("🏠 Zgrade i Sale", ZELENA);
        JButton nastavniciBtn = createStyledButton("👨‍🏫 Nastavnici", ZUTA);
        JButton semestriBtn = createStyledButton("📅 Semestri", LJUBICASTA);
        JButton predmetiBtn = createStyledButton("📚 Predmeti", ROZA);
        JButton grupeBtn = createStyledButton("👥 Grupe", NARANDZASTA);
        JButton terminiBtn = createStyledButton("📅 Termini", SVJETLO_PLAVA);
        JButton glavniRasporedBtn = createStyledButton("Glavni Raspored", TAMNA_PLAVA);

        glavniMeniBtn.addActionListener(e -> parentPanel.showPanel(new MainMenuPanel(parentPanel)));
        zgradeISaleBtn.addActionListener(e -> parentPanel.prikaziPanel(new ZgradeISalePanel(parentPanel)));
        nastavniciBtn.addActionListener(e -> parentPanel.prikaziPanel(new UpravljanjeNastavnicimaPanel(parentPanel)));
        semestriBtn.addActionListener(e -> parentPanel.prikaziPanel(new AkademskeGodineSemestriPanel(parentPanel)));
        predmetiBtn.addActionListener(e -> parentPanel.prikaziPanel(new PredmetiPanel(parentPanel)));
        grupeBtn.addActionListener(e -> parentPanel.prikaziPanel(new TerminiIGrupePanel(parentPanel)));
        terminiBtn.addActionListener(e -> parentPanel.prikaziPanel(new TerminiPanel(parentPanel)));
        glavniRasporedBtn.addActionListener(e -> parentPanel.prikaziPanel(new StudentPanel(parentPanel)));

        add(glavniMeniBtn);
        add(zgradeISaleBtn);
        add(nastavniciBtn);
        add(semestriBtn);
        add(predmetiBtn);
        add(grupeBtn);
        add(terminiBtn);
        add(glavniRasporedBtn);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        return button;
    }
}