package view.ProdekanPanel;

import net.miginfocom.swing.MigLayout;
import view.LoginFrame;
import javax.swing.*;
import java.awt.*;

public class MainMenuPanel extends JPanel {

    private final ProdekanPanel parentPanel;
    private static final Color TAMNO_LJUBICASTA = new Color(139, 0, 139);
    private static final Color SVIJETLO_ROZA = new Color(255, 182, 193);

    public MainMenuPanel(ProdekanPanel parentPanel) {
        this.parentPanel = parentPanel;
        setBackground(new Color(240, 240, 240));
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(TAMNO_LJUBICASTA); // Nova boja za gornju traku
        headerPanel.setLayout(new BorderLayout());
        JLabel titleLabel = new JLabel("Dobrodošli, Prodekane", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton logoutBtn = new JButton("Odjavi se");
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setBackground(SVIJETLO_ROZA); // Stilizirano dugme za odjavu
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setBorder(BorderFactory.createLineBorder(TAMNO_LJUBICASTA, 2));
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            if (parentFrame != null) {
                parentFrame.dispose();
                SwingUtilities.invokeLater(LoginFrame::new);
            }
        });

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        logoutPanel.setOpaque(false);
        logoutPanel.add(logoutBtn);
        headerPanel.add(logoutPanel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        Dimension buttonSize = new Dimension(440, 140);

        JButton upravljanjeZgradamaiSalama = createStyledButton("Upravljaj zgradama i salama", new Color(144, 238, 144), buttonSize);
        JButton upravljanjePredmetimaBtn = createStyledButton("Upravljaj predmetima", new Color(255, 182, 193), buttonSize);
        JButton upravljanjeGrupamaBtn = createStyledButton("Upravljaj grupama", new Color(255, 228, 196), buttonSize);
        JButton upravljanjeNastavnicimaBtn = createStyledButton("Upravljaj nastavnicima", new Color(255, 255, 153), buttonSize);
        JButton upravljanjeSemestrimaBtn = createStyledButton("Upravljaj semestrima", new Color(216, 191, 216), buttonSize);
        JButton dodajTerminBtn = createStyledButton("Upravljaj terminima", new Color(240, 248, 255), buttonSize);
        JButton prikaziRasporedBtn = createStyledButton("Prikaži glavni raspored", new Color(110, 190, 250), buttonSize);

        gbc.gridx = 0; gbc.gridy = 0;
        buttonPanel.add(upravljanjeZgradamaiSalama, gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        buttonPanel.add(upravljanjePredmetimaBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        buttonPanel.add(upravljanjeGrupamaBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        buttonPanel.add(upravljanjeNastavnicimaBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        buttonPanel.add(upravljanjeSemestrimaBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        buttonPanel.add(dodajTerminBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        buttonPanel.add(prikaziRasporedBtn, gbc);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(240, 240, 240));
        centerPanel.add(buttonPanel);
        add(centerPanel, BorderLayout.CENTER);

        prikaziRasporedBtn.addActionListener(e -> {
            parentPanel.prikaziPanel(new StudentPanel(parentPanel));
        });
        upravljanjeZgradamaiSalama.addActionListener(e -> parentPanel.prikaziPanel(new ZgradeISalePanel(parentPanel)));
        upravljanjePredmetimaBtn.addActionListener(e -> parentPanel.prikaziPanel(new PredmetiPanel(parentPanel)));
        upravljanjeGrupamaBtn.addActionListener(e -> parentPanel.prikaziPanel(new TerminiIGrupePanel(parentPanel)));
        upravljanjeNastavnicimaBtn.addActionListener(e -> parentPanel.prikaziPanel(new UpravljanjeNastavnicimaPanel(parentPanel)));
        dodajTerminBtn.addActionListener(e -> parentPanel.prikaziPanel(new TerminiPanel(parentPanel)));
        upravljanjeSemestrimaBtn.addActionListener(e -> parentPanel.prikaziPanel(new AkademskeGodineSemestriPanel(parentPanel)));
    }

    private JButton createStyledButton(String text, Color color, Dimension size) {
        JButton button = new JButton(text);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 2),
                BorderFactory.createEmptyBorder(10, 25, 10, 25)
        ));
        return button;
    }
}