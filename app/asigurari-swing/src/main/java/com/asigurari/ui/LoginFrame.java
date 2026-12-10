package com.asigurari.ui;

import com.asigurari.dao.UtilizatorDao;
import com.asigurari.model.Utilizator;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.Optional;

public class LoginFrame extends JFrame {

    private static final String USER_PLACEHOLDER = "ex. admin1, agent1, client1";

    private final UtilizatorDao utilizatorDao = new UtilizatorDao();
    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtParola = new JPasswordField();

    public LoginFrame() {
        setTitle("Autentificare - Sistem Asigurări");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 480);
        setMinimumSize(new Dimension(380, 420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(ModernTheme.BG_APP);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(ModernTheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(28, 28, 28, 28)
        ));
        card.setMaximumSize(new Dimension(380, 400));

        JLabel lblBadge = new JLabel("PORTAL ASIGURĂRI");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(ModernTheme.ACCENT);
        lblBadge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitlu = new JLabel("Autentificare");
        lblTitlu.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitlu.setForeground(ModernTheme.TEXT_PRIMARY);
        lblTitlu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitlu = new JLabel("Introdu datele contului tău pentru a continua");
        lblSubtitlu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitlu.setForeground(ModernTheme.TEXT_SECONDARY);
        lblSubtitlu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Utilizator");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(ModernTheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername.setPreferredSize(new Dimension(300, 36));
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        ModernTheme.styleSearchField(txtUsername, USER_PLACEHOLDER);

        JLabel lblPass = new JLabel("Parolă");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(ModernTheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtParola.setPreferredSize(new Dimension(300, 36));
        txtParola.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtParola.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtParola.putClientProperty("JTextField.placeholderText", "Introdu parola");

        JButton btnLogin = new JButton("Intră în cont");
        btnLogin.setPreferredSize(new Dimension(300, 40));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        ModernTheme.stylePrimaryButton(btnLogin);
        btnLogin.addActionListener(e -> incearcaLogin());
        getRootPane().setDefaultButton(btnLogin);

        card.add(lblBadge);
        card.add(Box.createVerticalStrut(4));
        card.add(lblTitlu);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSubtitlu);
        card.add(Box.createVerticalStrut(20));

        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(14));

        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtParola);
        card.add(Box.createVerticalStrut(22));

        card.add(btnLogin);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        root.add(card, gbc);

        add(root, BorderLayout.CENTER);
    }

    private void incearcaLogin() {
        String user = ModernTheme.TEXT_MUTED.equals(txtUsername.getForeground())
                ? ""
                : txtUsername.getText().trim();
        char[] passChars = txtParola.getPassword();
        String pass = new String(passChars);

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Completează atât numele de utilizator, cât și parola.",
                    "Câmpuri incomplete",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Optional<Utilizator> opt = utilizatorDao.autentifica(user, pass);
            txtParola.setText("");

            if (opt.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Utilizator, parolă incorectă sau cont inactiv.",
                        "Autentificare eșuată",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (deschideFereastraPentruRol(opt.get())) {
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Eroare la conectarea la baza de date: " + ex.getMessage(),
                    "Eroare bază de date",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean deschideFereastraPentruRol(Utilizator u) {
        String rol = u.getRol() == null ? "" : u.getRol().trim().toUpperCase();

        JFrame fereastra;
        switch (rol) {
            case "ADMIN" -> fereastra = new AdminFrame(u);
            case "AGENT" -> fereastra = new AgentFrame(u);
            case "CLIENT" -> fereastra = new ClientPortalFrame(u);
            case "EXPERT" -> fereastra = new ExpertFrame(u);
            default -> {
                JOptionPane.showMessageDialog(this, "Rol necunoscut: " + u.getRol());
                return false;
            }
        }
        fereastra.setVisible(true);
        return true;
    }
}