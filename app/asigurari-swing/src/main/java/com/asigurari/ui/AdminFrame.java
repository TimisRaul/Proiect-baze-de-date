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

public class AdminFrame extends JFrame {

    public AdminFrame(Utilizator utilizator) {
        setTitle("Administrare Asigurări - " + utilizator.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(8, 8));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(new JLabel("  Utilizator autentificat: " + utilizator.getUsername() + " | Rol: ADMIN"),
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
        tabs.addTab("Clienți", new ClientPanel());
        tabs.addTab("Polițe", placeholderTab("Gestionare POLITA, BUN_ASIGURAT, BENEFICIAR, COMISION"));
        tabs.addTab("Daune & Plăți", placeholderTab("Gestionare DOSAR_DAUNA, DOCUMENT_DAUNA, PLATA"));
        tabs.addTab("Nomenclatoare & Conturi", placeholderTab("AGENT, EXPERT, TIP_ASIGURARE, METODA_PLATA, UTILIZATOR"));

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel placeholderTab(String text) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(text, SwingConstants.CENTER), BorderLayout.CENTER);
        return p;
    }
}