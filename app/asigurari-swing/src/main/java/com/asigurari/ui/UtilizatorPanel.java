package com.asigurari.ui;

import com.asigurari.dao.AgentDao;
import com.asigurari.dao.ClientDao;
import com.asigurari.dao.ExpertDao;
import com.asigurari.dao.UtilizatorDao;
import com.asigurari.model.Agent;
import com.asigurari.model.Client;
import com.asigurari.model.Expert;
import com.asigurari.model.Utilizator;
import com.asigurari.ui.UiHelper.ComboItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UtilizatorPanel extends JPanel {

    private static final String[] ROLURI = {"ADMIN", "AGENT", "EXPERT", "CLIENT"};
    private static final String SEARCH_HINT = "Username sau Rol";

    private final UtilizatorDao utilizatorDao = new UtilizatorDao();
    private final ClientDao clientDao = new ClientDao();
    private final AgentDao agentDao = new AgentDao();
    private final ExpertDao expertDao = new ExpertDao();

    private final DefaultTableModel model;
    private final JTable table;
    private List<Utilizator> utilizatori = new ArrayList<>();

    private final Map<Integer, String> mapClienti = new HashMap<>();
    private final Map<Integer, String> mapAgenti = new HashMap<>();
    private final Map<Integer, String> mapExperti = new HashMap<>();

    private final JTextField txtCauta = new JTextField();

    public UtilizatorPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ModernTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setOpaque(false);

        JLabel lblCauta = new JLabel("Filtrează:");
        lblCauta.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblCauta.setForeground(ModernTheme.TEXT_PRIMARY);
        ModernTheme.styleSearchField(txtCauta, SEARCH_HINT);
        txtCauta.setPreferredSize(new Dimension(180, 32));

        JButton btnCauta = new JButton("Filtrează");
        JButton btnAdd = new JButton("Adaugă utilizator");
        JButton btnEdit = new JButton("Editează");
        JButton btnParola = new JButton("Resetează parola");
        JButton btnDel = new JButton("Șterge");
        JButton btnRefresh = new JButton("Reîncarcă");

        ModernTheme.styleSecondaryButton(btnCauta);
        ModernTheme.stylePrimaryButton(btnAdd);
        ModernTheme.styleSecondaryButton(btnEdit);
        ModernTheme.styleSecondaryButton(btnParola);
        ModernTheme.styleSecondaryButton(btnDel);
        ModernTheme.styleSecondaryButton(btnRefresh);

        btnCauta.addActionListener(e -> filtreaza());
        txtCauta.addActionListener(e -> filtreaza());
        btnAdd.addActionListener(e -> deschideFormular(null));
        btnEdit.addActionListener(e -> editeazaSelectia());
        btnParola.addActionListener(e -> reseteazaParola());
        btnDel.addActionListener(e -> stergeSelectia());
        btnRefresh.addActionListener(e -> incarcaTot());

        top.add(lblCauta);
        top.add(txtCauta);
        top.add(btnCauta);
        top.add(btnAdd);
        top.add(btnEdit);
        top.add(btnParola);
        top.add(btnDel);
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"ID", "Username", "Rol", "Client asociat", "Agent asociat", "Expert asociat", "Activ"}, 0) {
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
        UiHelper.runAsync(this, () -> {
            mapClienti.clear();
            mapAgenti.clear();
            mapExperti.clear();

            for (Client c : clientDao.findAll()) {
                String nume = (nullToEmpty(c.getNume()) + " " + nullToEmpty(c.getPrenumeFirma())).trim();
                mapClienti.put(c.getIdClient(), nume.isEmpty() ? "Client #" + c.getIdClient() : nume);
            }
            for (Agent a : agentDao.findAll()) {
                String nume = (nullToEmpty(a.getNume()) + " " + nullToEmpty(a.getPrenume())).trim();
                mapAgenti.put(a.getIdAgent(), nume.isEmpty() ? "Agent #" + a.getIdAgent() : nume);
            }
            for (Expert ex : expertDao.findAll()) {
                String nume = (nullToEmpty(ex.getNume()) + " " + nullToEmpty(ex.getPrenume())).trim();
                mapExperti.put(ex.getIdExpert(), nume.isEmpty() ? "Expert #" + ex.getIdExpert() : nume);
            }
            return utilizatorDao.findAll();
        }, lista -> {
            utilizatori = lista;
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
        for (Utilizator u : utilizatori) {
            String linie = (nullToEmpty(u.getUsername()) + " " + nullToEmpty(u.getRol())).toLowerCase();
            if (q.isEmpty() || linie.contains(q)) {
                model.addRow(new Object[]{
                        u.getIdUtilizator(),
                        nullToEmpty(u.getUsername()),
                        nullToEmpty(u.getRol()),
                        formatAsociere(u.getIdClient(), mapClienti),
                        formatAsociere(u.getIdAgent(), mapAgenti),
                        formatAsociere(u.getIdExpert(), mapExperti),
                        u.isActiv() ? "Da" : "Nu"
                });
            }
        }
    }

    private String formatAsociere(Integer id, Map<Integer, String> map) {
        if (id == null || id <= 0) return "-";
        return map.getOrDefault(id, "#" + id);
    }

    private Utilizator getUtilizatorSelectat() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        Object val = model.getValueAt(table.convertRowIndexToModel(row), 0);
        if (!(val instanceof Integer id)) return null;
        for (Utilizator u : utilizatori) {
            if (u.getIdUtilizator() == id) return u;
        }
        return null;
    }

    private void editeazaSelectia() {
        Utilizator sel = getUtilizatorSelectat();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un utilizator din tabel.");
            return;
        }
        deschideFormular(sel);
    }

    private void deschideFormular(Utilizator existent) {
        JTextField txtUser = new JTextField(existent != null ? nullToEmpty(existent.getUsername()) : "");
        JPasswordField txtPass = new JPasswordField();
        JComboBox<String> cmbRol = new JComboBox<>(ROLURI);
        JComboBox<ComboItem> cmbClient = new JComboBox<>();
        JComboBox<ComboItem> cmbAgent = new JComboBox<>();
        JComboBox<ComboItem> cmbExpert = new JComboBox<>();
        JCheckBox chkActiv = new JCheckBox("Cont activ", existent == null || existent.isActiv());

        cmbClient.addItem(new ComboItem(null, "-- Niciunul --"));
        cmbAgent.addItem(new ComboItem(null, "-- Niciunul --"));
        cmbExpert.addItem(new ComboItem(null, "-- Niciunul --"));

        mapClienti.forEach((id, nume) -> cmbClient.addItem(new ComboItem(id, nume)));
        mapAgenti.forEach((id, nume) -> cmbAgent.addItem(new ComboItem(id, nume)));
        mapExperti.forEach((id, nume) -> cmbExpert.addItem(new ComboItem(id, nume)));

        boolean ok;
        if (existent == null) {
            ok = UiHelper.showFormDialog(this, "Adaugă utilizator",
                    "Username*:", txtUser,
                    "Parolă*:", txtPass,
                    "Rol*:", cmbRol,
                    "Client asociat:", cmbClient,
                    "Agent asociat:", cmbAgent,
                    "Expert asociat:", cmbExpert,
                    "Stare:", chkActiv
            );
        } else {
            cmbRol.setSelectedItem(existent.getRol());
            UiHelper.selectComboById(cmbClient, existent.getIdClient());
            UiHelper.selectComboById(cmbAgent, existent.getIdAgent());
            UiHelper.selectComboById(cmbExpert, existent.getIdExpert());
            ok = UiHelper.showFormDialog(this, "Editează utilizator",
                    "Username*:", txtUser,
                    "Rol*:", cmbRol,
                    "Client asociat:", cmbClient,
                    "Agent asociat:", cmbAgent,
                    "Expert asociat:", cmbExpert,
                    "Stare:", chkActiv
            );
        }
        if (!ok) return;

        String username = txtUser.getText().trim();
        String parola = new String(txtPass.getPassword()).trim();
        if (username.isEmpty() || (existent == null && parola.isEmpty())) {
            JOptionPane.showMessageDialog(this, "Completează username-ul" + (existent == null ? " și parola." : "."));
            return;
        }

        ComboItem selClient = (ComboItem) cmbClient.getSelectedItem();
        ComboItem selAgent = (ComboItem) cmbAgent.getSelectedItem();
        ComboItem selExpert = (ComboItem) cmbExpert.getSelectedItem();

        Utilizator u = existent != null ? existent : new Utilizator();
        u.setUsername(username);
        u.setRol((String) cmbRol.getSelectedItem());
        u.setIdClient(selClient != null ? selClient.id() : null);
        u.setIdAgent(selAgent != null ? selAgent.id() : null);
        u.setIdExpert(selExpert != null ? selExpert.id() : null);
        u.setActiv(chkActiv.isSelected());

        UiHelper.runAsync(this, () -> {
            if (existent == null) utilizatorDao.insert(u, parola);
            else utilizatorDao.update(u);
            return null;
        }, v -> incarcaTot(), null);
    }

    private void reseteazaParola() {
        Utilizator sel = getUtilizatorSelectat();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un utilizator din tabel.");
            return;
        }
        JPasswordField txtParolaNoua = new JPasswordField();
        if (!UiHelper.showFormDialog(this, "Resetare parolă pentru " + sel.getUsername(),
                "Parolă nouă*:", txtParolaNoua)) return;

        String parola = new String(txtParolaNoua.getPassword()).trim();
        if (parola.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Parola nu poate fi goală.");
            return;
        }

        UiHelper.runAsync(this, () -> utilizatorDao.updateParola(sel.getIdUtilizator(), parola),
                v -> JOptionPane.showMessageDialog(this, "Parola a fost actualizată."), null);
    }

    private void stergeSelectia() {
        Utilizator sel = getUtilizatorSelectat();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un utilizator din tabel.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Ștergi utilizatorul " + sel.getUsername() + "?",
                "Confirmare", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        UiHelper.runAsync(this, () -> utilizatorDao.deleteById(sel.getIdUtilizator()), v -> incarcaTot(), null);
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}