package com.asigurari.ui;

import com.asigurari.model.Utilizator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;

public class AdminFrame extends JFrame {

    public AdminFrame(Utilizator utilizator) {
        Objects.requireNonNull(utilizator, "Utilizatorul nu poate fi null.");

        String username = utilizator.getUsername() == null ? "" : utilizator.getUsername().trim();
        String rol = utilizator.getRol() == null ? "" : utilizator.getRol().trim();

        setTitle("Portal Admin - " + username);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 660);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ModernTheme.BG_APP);
        setLayout(new BorderLayout(8, 8));

        add(construiesteHeader(username, rol), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabs.setBackground(ModernTheme.BG_CARD);
        tabs.setForeground(ModernTheme.TEXT_PRIMARY);
        tabs.addTab("Clienți", new ClientPanel());
        tabs.addTab("Polițe", new PolitaPanel());
        tabs.addTab("Daune & Plăți", new DaunePlatiPanel());
        tabs.addTab("Utilizatori", new UtilizatorPanel());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel construiesteHeader(String username, String rol) {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(ModernTheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTheme.ACCENT_SOFT),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblInfo = new JLabel("Admin: " + username + "  |  Rol: " + rol);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfo.setForeground(ModernTheme.TEXT_PRIMARY);

        JButton btnLogout = new JButton("Deconectare");
        ModernTheme.styleSecondaryButton(btnLogout);
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightBar.setOpaque(false);
        rightBar.add(btnLogout);

        topBar.add(lblInfo, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        return topBar;
    }
}