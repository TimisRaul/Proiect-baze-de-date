package com.asigurari.ui;

import com.asigurari.model.Utilizator;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;

public class ClientPortalFrame extends JFrame {

    public ClientPortalFrame(Utilizator utilizator) {
        setTitle("Portal Client - " + utilizator.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));
        add(new JLabel("Bine ai venit, " + utilizator.getUsername() + " (ID Client: " + utilizator.getIdClient() + ")",
                SwingConstants.CENTER), BorderLayout.NORTH);

        // Aici poți pune un JTabbedPane cu Polițele mele, Plățile mele, Notificări
        add(new JPanel(), BorderLayout.CENTER);

        JButton btnDeconectare = new JButton("Deconectare");
        btnDeconectare.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        add(btnDeconectare, BorderLayout.SOUTH);
    }
}