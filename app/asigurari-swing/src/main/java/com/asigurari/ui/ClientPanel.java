package com.asigurari.ui;

import com.asigurari.dao.ClientDao;
import com.asigurari.model.Client;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientPanel extends JPanel {

    private final ClientDao clientDao = new ClientDao();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Client> clientiCurente = new ArrayList<>();

    private final JTextField txtNume = new JTextField();
    private final JTextField txtPrenume = new JTextField();
    private final JTextField txtCnpOrCui = new JTextField();
    private final JTextField txtTelefon = new JTextField();
    private final JTextField txtEmail = new JTextField();

    public ClientPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] coloane = {"ID", "Nume", "Prenume / Firmă", "CNP / CUI", "Telefon", "Email"};
        tableModel = new DefaultTableModel(coloane, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Adaugă client nou"));

        formPanel.add(new JLabel("Nume*:"));
        formPanel.add(txtNume);
        formPanel.add(new JLabel("Prenume / Firmă*:"));
        formPanel.add(txtPrenume);

        formPanel.add(new JLabel("CNP / CUI*:"));
        formPanel.add(txtCnpOrCui);
        formPanel.add(new JLabel("Telefon:"));
        formPanel.add(txtTelefon);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSalveaza = new JButton("Salvează");
        JButton btnReincarca = new JButton("Reîncarcă");
        JButton btnSterge = new JButton("Șterge selectatul");

        btnSalveaza.addActionListener(e -> salveazaClient());
        btnReincarca.addActionListener(e -> incarcaClienti());
        btnSterge.addActionListener(e -> stergeClientSelectat());

        buttonsPanel.add(btnReincarca);
        buttonsPanel.add(btnSterge);
        buttonsPanel.add(btnSalveaza);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        incarcaClienti();
    }

    private void incarcaClienti() {
        try {
            clientiCurente = clientDao.findAll();
            tableModel.setRowCount(0);

            for (Client c : clientiCurente) {
                tableModel.addRow(new Object[]{
                        c.getIdClient(),
                        c.getNume(),
                        c.getPrenume(),
                        c.getCnpOrCui(),
                        c.getTelefon(),
                        c.getEmail()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Eroare la încărcarea clienților: " + ex.getMessage(),
                    "Eroare bază de date",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void salveazaClient() {
        String nume = txtNume.getText().trim();
        String prenume = txtPrenume.getText().trim();
        String cnpOrCui = txtCnpOrCui.getText().trim();
        String telefon = txtTelefon.getText().trim();
        String email = txtEmail.getText().trim();

        if (nume.isEmpty() || prenume.isEmpty() || cnpOrCui.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Completează câmpurile obligatorii: Nume, Prenume / Firmă și CNP / CUI.",
                    "Validare",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Client client = new Client();
        client.setNume(nume);
        client.setPrenume(prenume);
        client.setCnpOrCui(cnpOrCui);
        client.setTelefon(telefon.isEmpty() ? null : telefon);
        client.setEmail(email.isEmpty() ? null : email);

        try {
            clientDao.insert(client);
            golesteFormular();
            incarcaClienti();
            JOptionPane.showMessageDialog(this, "Clientul a fost salvat.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Eroare la salvare: " + ex.getMessage(),
                    "Eroare bază de date",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void stergeClientSelectat() {
        int randSelectat = table.getSelectedRow();
        if (randSelectat < 0 || randSelectat >= clientiCurente.size()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selectează un client din tabel.",
                    "Atenție",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        Client selectat = clientiCurente.get(randSelectat);
        int confirmare = JOptionPane.showConfirmDialog(
                this,
                "Ștergi clientul " + selectat.getNume() + " " + selectat.getPrenume() + "?",
                "Confirmare ștergere",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmare != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            clientDao.deleteById(selectat.getIdClient());
            incarcaClienti();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nu s-a putut șterge clientul: " + ex.getMessage(),
                    "Eroare la ștergere",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void golesteFormular() {
        txtNume.setText("");
        txtPrenume.setText("");
        txtCnpOrCui.setText("");
        txtTelefon.setText("");
        txtEmail.setText("");
    }
}