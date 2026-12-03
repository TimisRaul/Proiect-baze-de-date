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

public class AdminFrame extends JFrame {

    public AdminFrame(Utilizator utilizator) {
        setTitle("Administrare Asigurări - " + utilizator.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        JLabel lblInfo = new JLabel("Utilizator: " + utilizator.getUsername() + " | Rol: " + utilizator.getRol());
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnLogout = new JButton("Deconectare");
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.add(btnLogout);

        header.add(lblInfo, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clienți", new ClientPanel());
        tabs.addTab("Polițe", new PolitaPanel());
        tabs.addTab("Daune & Plăți", new DaunePlatiPanel());
        tabs.addTab("Utilizatori", new UtilizatorPanel());

        add(tabs, BorderLayout.CENTER);
    }
}