package com.asigurari.ui;

import com.asigurari.dao.ClientDao;
import com.asigurari.dao.ComisionDao;
import com.asigurari.dao.PolitaDao;
import com.asigurari.dao.TipAsigurareDao;
import com.asigurari.model.Comision;
import com.asigurari.model.Polita;
import com.asigurari.model.Utilizator;
import com.asigurari.ui.UiHelper.ComboItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class AgentFrame extends JFrame {

    private static final String[] STARI_POLITA = {"ACTIVA", "IN_ASTEPTARE", "EXPIRATA", "ANULATA", "REZILIATA"};

    private final Utilizator utilizator;
    private final PolitaDao politaDao = new PolitaDao();
    private final ClientDao clientDao = new ClientDao();
    private final TipAsigurareDao tipDao = new TipAsigurareDao();
    private final ComisionDao comisionDao = new ComisionDao();

    private final Map<Integer, String> mapClienti = new HashMap<>();
    private final Map<Integer, String> mapTipuri = new HashMap<>();
    private List<Polita> politeMele = new ArrayList<>();

    private DefaultTableModel politeModel;
    private JTable tblPolite;
    private DefaultTableModel comisioaneModel;

    public AgentFrame(Utilizator utilizator) {
        this.utilizator = Objects.requireNonNull(utilizator, "Utilizatorul nu poate fi null.");

        setTitle("Portal Agent - " + safeText(utilizator.getUsername()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        add(construiesteHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Polițele mele", construiesteTabPolite());
        tabs.addTab("Clienți", new ClientPanel());
        tabs.addTab("Comisioane", construiesteTabComisioane());

        add(tabs, BorderLayout.CENTER);
        incarcaDateAgent();
    }

    private JPanel construiesteHeader() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        Integer idAgent = utilizator.getIdAgent();
        String agentLabel = (idAgent != null && idAgent > 0) ? String.valueOf(idAgent) : "neasociat";

        JLabel lblInfo = new JLabel("Agent: " + safeText(utilizator.getUsername()) + " | ID Agent: " + agentLabel);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnDeconectare = new JButton("Deconectare");
        btnDeconectare.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightBar.add(btnDeconectare);

        topBar.add(lblInfo, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        return topBar;
    }

    private JPanel construiesteTabPolite() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdauga = new JButton("Emite poliță");
        JButton btnEditeaza = new JButton("Editează");
        JButton btnRefresh = new JButton("Reîncarcă");

        btnAdauga.addActionListener(e -> deschideFormularPolita(null));
        btnEditeaza.addActionListener(e -> editeazaPolita());
        btnRefresh.addActionListener(e -> incarcaDateAgent());

        bar.add(btnAdauga);
        bar.add(btnEditeaza);
        bar.add(btnRefresh);
        panel.add(bar, BorderLayout.NORTH);

        politeModel = new DefaultTableModel(
                new String[]{"ID", "Nr. Poliță", "Client", "Tip", "Început", "Expirare", "Sumă", "Primă", "Stare"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblPolite = new JTable(politeModel);
        tblPolite.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPolite.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tblPolite);

        panel.add(new JScrollPane(tblPolite), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construiesteTabComisioane() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Reîncarcă comisioane");
        btnRefresh.addActionListener(e -> incarcaDateAgent());
        bar.add(btnRefresh);
        panel.add(bar, BorderLayout.NORTH);

        comisioaneModel = new DefaultTableModel(
                new String[]{"ID", "ID Poliță", "Sumă comision", "Dată / Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblComisioane = new JTable(comisioaneModel);
        tblComisioane.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblComisioane.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tblComisioane);

        panel.add(new JScrollPane(tblComisioane), BorderLayout.CENTER);
        return panel;
    }

    private void incarcaDateAgent() {
        Integer idAgent = utilizator.getIdAgent();
        UiHelper.runAsync(this, () -> {
            mapClienti.clear();
            mapTipuri.clear();

            clientDao.findAll().forEach(c -> {
                if (c != null && c.getIdClient() > 0) {
                    String numeComplet = (safeText(c.getNume()) + " " + safeText(c.getPrenumeFirma())).trim();
                    mapClienti.put(c.getIdClient(), numeComplet.isEmpty() ? "Client #" + c.getIdClient() : numeComplet);
                }
            });

            tipDao.findAll().forEach(t -> {
                if (t != null && t.getIdTip() > 0) {
                    String den = safeText(t.getDenumire());
                    mapTipuri.put(t.getIdTip(), den.isEmpty() ? "Tip #" + t.getIdTip() : den);
                }
            });

            List<Polita> toatePolitele = politaDao.findAll();
            if (idAgent != null && idAgent > 0) {
                politeMele = toatePolitele.stream()
                        .filter(p -> p != null && p.getIdAgent() == idAgent)
                        .toList();
            } else {
                politeMele = List.of();
            }

            return comisionDao.findAll();
        }, comisioane -> {
            politeModel.setRowCount(0);
            for (Polita p : politeMele) {
                if (p == null) continue;
                politeModel.addRow(new Object[]{
                        p.getIdPolita(),
                        safeText(p.getNrPolita()),
                        p.getIdClient() <= 0 ? "-" : mapClienti.getOrDefault(p.getIdClient(), "Client #" + p.getIdClient()),
                        p.getIdTip() <= 0 ? "-" : mapTipuri.getOrDefault(p.getIdTip(), "Tip #" + p.getIdTip()),
                        p.getDataInceput(),
                        p.getDataExpirarii(),
                        p.getSumaAsigurata(),
                        p.getPrimaAsigurare(),
                        safeText(p.getStare())
                });
            }

            comisioaneModel.setRowCount(0);
            if (comisioane != null) {
                for (Comision cm : comisioane) {
                    if (cm == null) continue;
                    comisioaneModel.addRow(new Object[]{
                            cm.getIdComision(),
                            cm.getIdPolita(),
                            cm.getSumaComision(),
                            cm.getDataCalcul()
                    });
                }
            }
        }, null);
    }

    private void editeazaPolita() {
        int row = tblPolite.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selectează o poliță din tabel.");
            return;
        }
        Object val = politeModel.getValueAt(tblPolite.convertRowIndexToModel(row), 0);
        if (!(val instanceof Integer id)) return;

        Polita sel = politeMele.stream().filter(p -> p.getIdPolita() == id).findFirst().orElse(null);
        if (sel != null) {
            deschideFormularPolita(sel);
        }
    }

    private void deschideFormularPolita(Polita existenta) {
        if (mapClienti.isEmpty() || mapTipuri.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ai nevoie de cel puțin un client și un tip de asigurare în baza de date.");
            return;
        }

        LocalDate azi = LocalDate.now();
        JTextField txtNr = new JTextField(existenta != null ? safeText(existenta.getNrPolita()) : "");
        JComboBox<ComboItem> cmbClient = new JComboBox<>();
        JComboBox<ComboItem> cmbTip = new JComboBox<>();
        JTextField txtEmitere = new JTextField(dateOrDefault(existenta != null ? existenta.getDataEmiterii() : null, azi));
        JTextField txtInceput = new JTextField(dateOrDefault(existenta != null ? existenta.getDataInceput() : null, azi));
        JTextField txtExpirare = new JTextField(dateOrDefault(existenta != null ? existenta.getDataExpirarii() : null, azi.plusYears(1)));
        JTextField txtSuma = new JTextField(decimalOrEmpty(existenta != null ? existenta.getSumaAsigurata() : null));
        JTextField txtPrima = new JTextField(decimalOrEmpty(existenta != null ? existenta.getPrimaAsigurare() : null));
        JComboBox<String> cmbStare = new JComboBox<>(STARI_POLITA);

        mapClienti.forEach((id, nume) -> cmbClient.addItem(new ComboItem(id, nume)));
        mapTipuri.forEach((id, den) -> cmbTip.addItem(new ComboItem(id, den)));

        if (existenta != null) {
            UiHelper.selectComboById(cmbClient, existenta.getIdClient());
            UiHelper.selectComboById(cmbTip, existenta.getIdTip());
            if (existenta.getStare() != null) {
                cmbStare.setSelectedItem(existenta.getStare());
            }
        }

        boolean ok = UiHelper.showFormDialog(this,
                existenta == null ? "Emite poliță nouă" : "Editează poliță",
                "Nr. Poliță*:", txtNr,
                "Client*:", cmbClient,
                "Tip Asigurare*:", cmbTip,
                "Data Emiterii*:", txtEmitere,
                "Data Început*:", txtInceput,
                "Data Expirării*:", txtExpirare,
                "Sumă Asigurată*:", txtSuma,
                "Primă Asigurare*:", txtPrima,
                "Stare*:", cmbStare
        );
        if (!ok) return;

        ComboItem selClient = (ComboItem) cmbClient.getSelectedItem();
        ComboItem selTip = (ComboItem) cmbTip.getSelectedItem();
        if (selClient == null || selTip == null || selClient.id() == null || selTip.id() == null) {
            JOptionPane.showMessageDialog(this, "Selectează clientul și tipul de asigurare.");
            return;
        }

        try {
            Polita p = existenta != null ? existenta : new Polita();
            p.setNrPolita(txtNr.getText().trim());
            p.setIdClient(selClient.id());

            int agentFinal = (existenta != null && existenta.getIdAgent() > 0)
                    ? existenta.getIdAgent()
                    : (utilizator.getIdAgent() != null ? utilizator.getIdAgent() : 0);
            p.setIdAgent(agentFinal);

            p.setIdTip(selTip.id());
            p.setDataEmiterii(LocalDate.parse(txtEmitere.getText().trim()));
            p.setDataInceput(LocalDate.parse(txtInceput.getText().trim()));
            p.setDataExpirarii(LocalDate.parse(txtExpirare.getText().trim()));
            p.setSumaAsigurata(new BigDecimal(txtSuma.getText().trim().replace(',', '.')));
            p.setPrimaAsigurare(new BigDecimal(txtPrima.getText().trim().replace(',', '.')));
            p.setStare((String) cmbStare.getSelectedItem());

            if (p.getNrPolita().isEmpty()
                    || p.getDataExpirarii().isBefore(p.getDataInceput())
                    || p.getSumaAsigurata().compareTo(BigDecimal.ZERO) <= 0
                    || p.getPrimaAsigurare().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Verifică numărul poliței, perioada și sumele (> 0).");
                return;
            }

            UiHelper.runAsync(this, () -> {
                if (existenta == null) politaDao.insert(p);
                else politaDao.update(p);
                return null;
            }, v -> incarcaDateAgent(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date sau sume invalide (format dată: AAAA-LL-ZZ).");
        }
    }

    private String safeText(String s) {
        return s == null ? "" : s.trim();
    }

    private String dateOrDefault(LocalDate d, LocalDate fallback) {
        return (d != null ? d : fallback).toString();
    }

    private String decimalOrEmpty(BigDecimal val) {
        return val != null ? val.toPlainString() : "";
    }
}