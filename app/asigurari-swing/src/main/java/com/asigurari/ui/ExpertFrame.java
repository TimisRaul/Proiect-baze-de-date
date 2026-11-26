package com.asigurari.ui;

import com.asigurari.model.Utilizator;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class ExpertFrame extends JFrame {

    private final Utilizator utilizator;

    public ExpertFrame(Utilizator utilizator) {
        this.utilizator = utilizator;

        setTitle("Portal Expert - " + utilizator.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(new JLabel("  Expert: " + utilizator.getUsername() + " (ID Expert: " + utilizator.getIdExpert() + ")"),
                BorderLayout.WEST);

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDeconectare = new JButton("Deconectare");
        btnDeconectare.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        rightBar.add(btnDeconectare);
        topBar.add(rightBar, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dosare daună alocate",
                placeholderTab("Dosare de daună evaluate de ID_Expert = " + utilizator.getIdExpert()));
        tabs.addTab("Documente daună", placeholderTab("Documente atașate dosarelor de daună"));

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel placeholderTab(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(text, SwingConstants.CENTER), BorderLayout.CENTER);
        return p;
    }
}