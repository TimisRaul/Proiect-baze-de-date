package com.asigurari.ui;

import com.asigurari.dao.AgentDao;
import com.asigurari.dao.ClientDao;
import com.asigurari.dao.PolitaDao;
import com.asigurari.dao.TipAsigurareDao;
import com.asigurari.model.Polita;
import com.asigurari.ui.UiHelper.ComboItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PolitaPanel extends JPanel {

    private static final String[] STARI = {"ACTIVA", "IN_ASTEPTARE", "EXPIRATA", "ANULATA", "REZILIATA"};

    private final PolitaDao politaDao = new PolitaDao();
    private final ClientDao clientDao = new ClientDao();
    private final AgentDao agentDao = new AgentDao();
    private final TipAsigurareDao tipDao = new TipAsigurareDao();

    private final DefaultTableModel model;
    private final JTable table;
    private List<Polita> polite = new ArrayList<>();

    private final Map<Integer, String> mapClienti = new HashMap<>();
    private final Map<Integer, String> mapAgenti = new HashMap<>();
    private final Map<Integer, String> mapTipuri = new HashMap<>();

    private final JTextField txtCauta = new JTextField(16);
    private final JComboBox<String> cmbFiltruStare = new JComboBox<>();

    public PolitaPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Bara de sus: căutare + acțiuni CRUD
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cmbFiltruStare.addItem("TOATE");
        for (String s : STARI) cmbFiltruStare.addItem(s);

        JButton btnCauta = new JButton("Filtrează");
        JButton btnAdauga = new JButton("Adaugă poliță");
        JButton btnEditeaza = new JButton("Editează");
        JButton btnSterge = new JButton("Șterge");
        JButton btnRefresh = new JButton("Reîncarcă");

        btnCauta.addActionListener(e -> filtreaza());
        btnAdauga.addActionListener(e -> deschideFormular(null));
        btnEditeaza.addActionListener(e -> editeazaSelectia());
        btnSterge.addActionListener(e -> stergeSelectia());
        btnRefresh.addActionListener(e -> incarcaTot());

        top.add(new JLabel("Nr. poliță / Client:"));
        top.add(txtCauta);
        top.add(new JLabel("Stare:"));
        top.add(cmbFiltruStare);
        top.add(btnCauta);
        top.add(btnAdauga);
        top.add(btnEditeaza);
        top.add(btnSterge);
        top.add(btnRefresh);
        add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Nr. Poliță", "Client", "Agent", "Tip", "Început", "Expirare", "Sumă", "Primă", "Stare"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        incarcaTot();
    }

    private void incarcaTot() {
        UiHelper.runAsync(this, () -> {
            mapClienti.clear();
            mapAgenti.clear();
            mapTipuri.clear();
            clientDao.findAll().forEach(c -> mapClienti.put(c.getIdClient(), c.getNume() + " " + c.getPrenume()));
            agentDao.findAll().forEach(a -> mapAgenti.put(a.getIdAgent(), a.getNume() + " " + a.getPrenume()));
            tipDao.findAll().forEach(t -> mapTipuri.put(t.getIdTip(), t.getDenumire()));
            return politaDao.findAll();
        }, lista -> {
            polite = lista;
            filtreaza();
        }, null);
    }

    private void filtreaza() {
        String text = txtCauta.getText().trim().toLowerCase();
        String stare = (String) cmbFiltruStare.getSelectedItem();

        model.setRowCount(0);
        for (Polita p : polite) {
            String numeClient = mapClienti.getOrDefault(p.getIdClient(), "Client #" + p.getIdClient());
            boolean okStare = "TOATE".equals(stare) || stare.equalsIgnoreCase(p.getStare());
            boolean okText = text.isEmpty()
                    || p.getNrPolita().toLowerCase().contains(text)
                    || numeClient.toLowerCase().contains(text);

            if (okStare && okText) {
                model.addRow(new Object[]{
                        p.getIdPolita(), p.getNrPolita(), numeClient,
                        mapAgenti.getOrDefault(p.getIdAgent(), "#" + p.getIdAgent()),
                        mapTipuri.getOrDefault(p.getIdTip(), "#" + p.getIdTip()),
                        p.getDataInceput(), p.getDataExpirarii(),
                        p.getSumaAsigurata(), p.getPrimaAsigurare(), p.getStare()
                });
            }
        }
    }

    private Polita getPolitaSelectata() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int id = (int) model.getValueAt(table.convertRowIndexToModel(viewRow), 0);
        return polite.stream().filter(p -> p.getIdPolita() == id).findFirst().orElse(null);
    }

    private void editeazaSelectia() {
        Polita sel = getPolitaSelectata();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează o poliță din tabel.");
            return;
        }
        deschideFormular(sel);
    }

    private void deschideFormular(Polita existenta) {
        JTextField txtNr = new JTextField(existenta != null ? existenta.getNrPolita() : "");
        JComboBox<ComboItem> cmbClient = new JComboBox<>();
        JComboBox<ComboItem> cmbAgent = new JComboBox<>();
        JComboBox<ComboItem> cmbTip = new JComboBox<>();
        JTextField txtEmitere = new JTextField(existenta != null ? existenta.getDataEmiterii().toString() : LocalDate.now().toString());
        JTextField txtInceput = new JTextField(existenta != null ? existenta.getDataInceput().toString() : LocalDate.now().toString());
        JTextField txtExpirare = new JTextField(existenta != null ? existenta.getDataExpirarii().toString() : LocalDate.now().plusYears(1).toString());
        JTextField txtSuma = new JTextField(existenta != null ? existenta.getSumaAsigurata().toPlainString() : "");
        JTextField txtPrima = new JTextField(existenta != null ? existenta.getPrimaAsigurare().toPlainString() : "");
        JComboBox<String> cmbStare = new JComboBox<>(STARI);

        mapClienti.forEach((id, nume) -> cmbClient.addItem(new ComboItem(id, nume)));
        mapAgenti.forEach((id, nume) -> cmbAgent.addItem(new ComboItem(id, nume)));
        mapTipuri.forEach((id, den) -> cmbTip.addItem(new ComboItem(id, den)));

        if (existenta != null) {
            UiHelper.selectComboById(cmbClient, existenta.getIdClient());
            UiHelper.selectComboById(cmbAgent, existenta.getIdAgent());
            UiHelper.selectComboById(cmbTip, existenta.getIdTip());
            cmbStare.setSelectedItem(existenta.getStare());
        }

        boolean ok = UiHelper.showFormDialog(this,
                existenta == null ? "Emite poliță nouă" : "Editează polița",
                "Nr. Poliță*:", txtNr,
                "Client*:", cmbClient,
                "Agent*:", cmbAgent,
                "Tip Asigurare*:", cmbTip,
                "Data Emiterii*:", txtEmitere,
                "Data Început*:", txtInceput,
                "Data Expirării*:", txtExpirare,
                "Sumă Asigurată*:", txtSuma,
                "Primă Asigurare*:", txtPrima,
                "Stare*:", cmbStare
        );
        if (!ok) return;

        try {
            Polita p = existenta != null ? existenta : new Polita();
            p.setNrPolita(txtNr.getText().trim());
            p.setIdClient(((ComboItem) cmbClient.getSelectedItem()).id());
            p.setIdAgent(((ComboItem) cmbAgent.getSelectedItem()).id());
            p.setIdTip(((ComboItem) cmbTip.getSelectedItem()).id());
            p.setDataEmiterii(LocalDate.parse(txtEmitere.getText().trim()));
            p.setDataInceput(LocalDate.parse(txtInceput.getText().trim()));
            p.setDataExpirarii(LocalDate.parse(txtExpirare.getText().trim()));
            p.setSumaAsigurata(new BigDecimal(txtSuma.getText().trim().replace(',', '.')));
            p.setPrimaAsigurare(new BigDecimal(txtPrima.getText().trim().replace(',', '.')));
            p.setStare((String) cmbStare.getSelectedItem());

            if (p.getNrPolita().isEmpty() || p.getDataExpirarii().isBefore(p.getDataInceput())
                    || p.getSumaAsigurata().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Verifică numărul poliței, perioada și sumele (> 0).");
                return;
            }

            UiHelper.runAsync(this, () -> {
                if (existenta == null) politaDao.insert(p);
                else politaDao.update(p);
                return null;
            }, v -> incarcaTot(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date sau sume invalide (format dată: AAAA-LL-ZZ).");
        }
    }

    private void stergeSelectia() {
        Polita sel = getPolitaSelectata();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează o poliță din tabel.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Ștergi polița " + sel.getNrPolita() + "?", "Confirmare",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        UiHelper.runAsync(this, () -> politaDao.deleteById(sel.getIdPolita()), v -> incarcaTot(), null);
    }
}