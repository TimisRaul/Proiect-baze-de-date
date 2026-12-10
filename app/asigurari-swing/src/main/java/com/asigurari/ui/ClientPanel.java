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
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

public class ClientPanel extends JPanel {

    private static final String SEARCH_HINT = "Nume, CNP/CUI sau Email";

    private final ClientDao clientDao = new ClientDao();
    private final DefaultTableModel model;
    private final JTable table;
    private List<Client> clienti = new ArrayList<>();

    private final JTextField txtCauta = new JTextField();

    public ClientPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ModernTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setOpaque(false);

        JLabel lblCauta = new JLabel("Caută:");
        lblCauta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCauta.setForeground(ModernTheme.TEXT_PRIMARY);
        ModernTheme.styleSearchField(txtCauta, SEARCH_HINT);

        JButton btnCauta = new JButton("Caută");
        JButton btnAdd = new JButton("Adaugă client");
        JButton btnEdit = new JButton("Editează");
        JButton btnDel = new JButton("Șterge");
        JButton btnRefresh = new JButton("Reîncarcă");

        ModernTheme.styleSecondaryButton(btnCauta);
        ModernTheme.stylePrimaryButton(btnAdd);
        ModernTheme.styleSecondaryButton(btnEdit);
        ModernTheme.styleSecondaryButton(btnDel);
        ModernTheme.styleSecondaryButton(btnRefresh);

        btnCauta.addActionListener(e -> filtreaza());
        txtCauta.addActionListener(e -> filtreaza());
        btnAdd.addActionListener(e -> deschideFormular(null));
        btnEdit.addActionListener(e -> editeazaSelectia());
        btnDel.addActionListener(e -> stergeSelectia());
        btnRefresh.addActionListener(e -> incarcaTot());

        top.add(lblCauta);
        top.add(txtCauta);
        top.add(btnCauta);
        top.add(btnAdd);
        top.add(btnEdit);
        top.add(btnDel);
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"ID", "Nume", "Prenume / Firmă", "CNP / CUI", "Adresă", "Telefon", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(table);

        add(new JScrollPane(table), BorderLayout.CENTER);
        incarcaTot();
    }

    private void incarcaTot() {
        UiHelper.runAsync(this, clientDao::findAll, lista -> {
            clienti = lista;
            filtreaza();
        }, null);
    }

    private String getSearchText() {
        if (ModernTheme.TEXT_MUTED.equals(txtCauta.getForeground())) {
            return "";
        }
        return txtCauta.getText().trim().toLowerCase();
    }

    private void filtreaza() {
        String q = getSearchText();
        model.setRowCount(0);
        for (Client c : clienti) {
            String linie = (nullToEmpty(c.getNume()) + " " + nullToEmpty(c.getPrenumeFirma()) + " "
                    + nullToEmpty(c.getCnpCui()) + " " + nullToEmpty(c.getEmail())).toLowerCase();
            if (q.isEmpty() || linie.contains(q)) {
                model.addRow(new Object[]{
                        c.getIdClient(), c.getNume(), c.getPrenumeFirma(),
                        c.getCnpCui(), c.getAdresa(), c.getTelefon(), c.getEmail()
                });
            }
        }
    }

    private Client getClientSelectat() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        Object val = model.getValueAt(table.convertRowIndexToModel(row), 0);
        if (!(val instanceof Integer id)) return null;
        for (Client c : clienti) {
            if (c.getIdClient() == id) return c;
        }
        return null;
    }

    private void editeazaSelectia() {
        Client sel = getClientSelectat();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un client din tabel.");
            return;
        }
        deschideFormular(sel);
    }

    private void deschideFormular(Client existent) {
        JTextField txtNume = new JTextField(existent != null ? nullToEmpty(existent.getNume()) : "");
        JTextField txtPrenumeFirma = new JTextField(existent != null ? nullToEmpty(existent.getPrenumeFirma()) : "");
        JTextField txtCnpCui = new JTextField(existent != null ? nullToEmpty(existent.getCnpCui()) : "");
        JTextField txtAdresa = new JTextField(existent != null ? nullToEmpty(existent.getAdresa()) : "");
        JTextField txtTel = new JTextField(existent != null ? nullToEmpty(existent.getTelefon()) : "");
        JTextField txtEmail = new JTextField(existent != null ? nullToEmpty(existent.getEmail()) : "");

        boolean ok = UiHelper.showFormDialog(this,
                existent == null ? "Adaugă client" : "Editează client",
                "Nume*:", txtNume,
                "Prenume / Firmă:", txtPrenumeFirma,
                "CNP / CUI*:", txtCnpCui,
                "Adresă:", txtAdresa,
                "Telefon:", txtTel,
                "Email:", txtEmail
        );
        if (!ok) return;

        Client c = existent != null ? existent : new Client();
        c.setNume(txtNume.getText().trim());
        c.setPrenumeFirma(txtPrenumeFirma.getText().trim());
        c.setCnpCui(txtCnpCui.getText().trim());
        c.setAdresa(txtAdresa.getText().trim());
        c.setTelefon(txtTel.getText().trim());
        c.setEmail(txtEmail.getText().trim());

        if (c.getNume().isEmpty() || c.getCnpCui().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completează Nume și CNP / CUI.");
            return;
        }

        UiHelper.runAsync(this, () -> {
            if (existent == null) clientDao.insert(c);
            else clientDao.update(c);
            return null;
        }, v -> incarcaTot(), null);
    }

    private void stergeSelectia() {
        Client sel = getClientSelectat();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un client din tabel.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Ștergi clientul " + sel.getNume() + "?",
                "Confirmare", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        UiHelper.runAsync(this, () -> clientDao.deleteById(sel.getIdClient()), v -> incarcaTot(), null);
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}