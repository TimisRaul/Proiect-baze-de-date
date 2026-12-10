package com.asigurari.ui;

import com.asigurari.dao.DosarDaunaDao;
import com.asigurari.dao.ExpertDao;
import com.asigurari.dao.MetodaPlataDao;
import com.asigurari.dao.PlataDao;
import com.asigurari.dao.PolitaDao;
import com.asigurari.model.DosarDauna;
import com.asigurari.model.Plata;
import com.asigurari.ui.UiHelper.ComboItem;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DaunePlatiPanel extends JPanel {

    private static final String[] STADII = {"DESCHIS", "IN_ANALIZA", "APROBAT", "RESPINS", "INCHIS"};
    private static final String[] TIPURI_PLATA = {"PRIMA_ASIGURARE", "DESPAGUBIRE_DAUNA", "RETURNARE_PRIMA"};

    private final DosarDaunaDao daunaDao = new DosarDaunaDao();
    private final PlataDao plataDao = new PlataDao();
    private final PolitaDao politaDao = new PolitaDao();
    private final ExpertDao expertDao = new ExpertDao();
    private final MetodaPlataDao metodaDao = new MetodaPlataDao();

    private final DefaultTableModel dauneModel;
    private final JTable tblDaune;
    private List<DosarDauna> daune = new ArrayList<>();

    private final DefaultTableModel platiModel;
    private final JTable tblPlati;
    private List<Plata> plati = new ArrayList<>();

    private final Map<Integer, String> mapPolite = new HashMap<>();
    private final Map<Integer, String> mapExperti = new HashMap<>();
    private final Map<Integer, String> mapMetode = new HashMap<>();

    public DaunePlatiPanel() {
        setLayout(new BorderLayout(8, 8));
        setBackground(ModernTheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Dosare de daună ---
        JPanel panelDaune = new JPanel(new BorderLayout(6, 6));
        panelDaune.setBackground(ModernTheme.BG_APP);
        panelDaune.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ModernTheme.ACCENT_SOFT, 1, true),
                "Dosare de daună",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                ModernTheme.TEXT_PRIMARY
        ));

        JButton btnAddDauna = new JButton("Adaugă daună");
        JButton btnEditDauna = new JButton("Editează");
        JButton btnDelDauna = new JButton("Șterge");
        btnAddDauna.addActionListener(e -> deschideFormularDauna(null));
        btnEditDauna.addActionListener(e -> editeazaDauna());
        btnDelDauna.addActionListener(e -> stergeDauna());
        panelDaune.add(ModernTheme.createToolbar(btnAddDauna, btnEditDauna, btnDelDauna), BorderLayout.NORTH);

        dauneModel = new DefaultTableModel(
                new String[]{"ID", "Poliță", "Expert", "Eveniment", "Descriere", "Solicitat", "Aprobat", "Stadiu"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblDaune = new JTable(dauneModel);
        tblDaune.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDaune.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tblDaune);
        panelDaune.add(new JScrollPane(tblDaune), BorderLayout.CENTER);

        // --- Plăți ---
        JPanel panelPlati = new JPanel(new BorderLayout(6, 6));
        panelPlati.setBackground(ModernTheme.BG_APP);
        panelPlati.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ModernTheme.ACCENT_SOFT, 1, true),
                "Plăți",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                ModernTheme.TEXT_PRIMARY
        ));

        JButton btnAddPlata = new JButton("Adaugă plată");
        JButton btnDelPlata = new JButton("Șterge");
        JButton btnRefresh = new JButton("Reîncarcă tot");
        btnAddPlata.addActionListener(e -> deschideFormularPlata());
        btnDelPlata.addActionListener(e -> stergePlata());
        btnRefresh.addActionListener(e -> incarcaTot());
        panelPlati.add(ModernTheme.createToolbar(btnAddPlata, btnDelPlata, btnRefresh), BorderLayout.NORTH);

        platiModel = new DefaultTableModel(
                new String[]{"ID", "Poliță", "ID Daună", "Metodă", "Data", "Sumă", "Tip", "Referință"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblPlati = new JTable(platiModel);
        tblPlati.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPlati.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tblPlati);
        panelPlati.add(new JScrollPane(tblPlati), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelDaune, panelPlati);
        split.setBackground(ModernTheme.BG_APP);
        split.setBorder(null);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        incarcaTot();
    }

    private void incarcaTot() {
        UiHelper.runAsync(this, () -> {
            mapPolite.clear();
            mapExperti.clear();
            mapMetode.clear();
            politaDao.findAll().forEach(p -> mapPolite.put(p.getIdPolita(), nullToEmpty(p.getNrPolita())));
            expertDao.findAll().forEach(ex -> {
                String nume = (nullToEmpty(ex.getNume()) + " " + nullToEmpty(ex.getPrenume())).trim();
                mapExperti.put(ex.getIdExpert(), nume.isEmpty() ? "Expert #" + ex.getIdExpert() : nume);
            });
            metodaDao.findAll().forEach(m -> mapMetode.put(m.getIdMetoda(), nullToEmpty(m.getDenumire())));
            daune = daunaDao.findAll();
            plati = plataDao.findAll();
            return null;
        }, v -> {
            redesenareDaune();
            redesenarePlati();
        }, null);
    }

    private void redesenareDaune() {
        dauneModel.setRowCount(0);
        for (DosarDauna d : daune) {
            Integer idExp = d.getIdExpert();
            String expLabel = (idExp == null || idExp <= 0)
                    ? "-"
                    : mapExperti.getOrDefault(idExp, "Expert #" + idExp);
            dauneModel.addRow(new Object[]{
                    d.getIdDauna(),
                    mapPolite.getOrDefault(d.getIdPolita(), "#" + d.getIdPolita()),
                    expLabel,
                    d.getDataEveniment(),
                    nullToEmpty(d.getDescriere()),
                    d.getSumaSolicitata(),
                    d.getSumaAprobata(),
                    nullToEmpty(d.getStadiu())
            });
        }
    }

    private void redesenarePlati() {
        platiModel.setRowCount(0);
        for (Plata p : plati) {
            Integer idD = p.getIdDauna();
            platiModel.addRow(new Object[]{
                    p.getIdPlata(),
                    mapPolite.getOrDefault(p.getIdPolita(), "#" + p.getIdPolita()),
                    (idD == null || idD <= 0) ? "-" : "#" + idD,
                    mapMetode.getOrDefault(p.getIdMetoda(), "#" + p.getIdMetoda()),
                    p.getDataPlatii(),
                    p.getSuma(),
                    nullToEmpty(p.getTipPlata()),
                    p.getReferintaBancara() == null ? "" : p.getReferintaBancara().trim()
            });
        }
    }

    private DosarDauna getDaunaSelectata() {
        int row = tblDaune.getSelectedRow();
        if (row < 0) return null;
        Object val = dauneModel.getValueAt(tblDaune.convertRowIndexToModel(row), 0);
        if (!(val instanceof Integer id)) return null;
        return daune.stream().filter(d -> d.getIdDauna() == id).findFirst().orElse(null);
    }

    private Plata getPlataSelectata() {
        int row = tblPlati.getSelectedRow();
        if (row < 0) return null;
        Object val = platiModel.getValueAt(tblPlati.convertRowIndexToModel(row), 0);
        if (!(val instanceof Integer id)) return null;
        return plati.stream().filter(p -> p.getIdPlata() == id).findFirst().orElse(null);
    }

    private void editeazaDauna() {
        DosarDauna sel = getDaunaSelectata();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un dosar de daună.");
            return;
        }
        deschideFormularDauna(sel);
    }

    private void deschideFormularDauna(DosarDauna existenta) {
        JComboBox<ComboItem> cmbPolita = new JComboBox<>();
        JComboBox<ComboItem> cmbExpert = new JComboBox<>();
        cmbExpert.addItem(new ComboItem(null, "-- Nealocat --"));
        JTextField txtEveniment = new JTextField(existenta != null && existenta.getDataEveniment() != null
                ? existenta.getDataEveniment().toString() : LocalDate.now().toString());
        JTextField txtInreg = new JTextField(existenta != null && existenta.getDataInregistrare() != null
                ? existenta.getDataInregistrare().toString() : LocalDate.now().toString());
        JTextField txtSolicitat = new JTextField(existenta != null && existenta.getSumaSolicitata() != null
                ? existenta.getSumaSolicitata().toPlainString() : "");
        JTextField txtAprobat = new JTextField(existenta != null && existenta.getSumaAprobata() != null
                ? existenta.getSumaAprobata().toPlainString() : "");
        JTextField txtDescriere = new JTextField(existenta != null ? nullToEmpty(existenta.getDescriere()) : "");
        JComboBox<String> cmbStadiu = new JComboBox<>(STADII);

        mapPolite.forEach((id, nr) -> cmbPolita.addItem(new ComboItem(id, nr)));
        mapExperti.forEach((id, nume) -> cmbExpert.addItem(new ComboItem(id, nume)));

        if (existenta != null) {
            UiHelper.selectComboById(cmbPolita, existenta.getIdPolita());
            UiHelper.selectComboById(cmbExpert, existenta.getIdExpert());
            cmbStadiu.setSelectedItem(existenta.getStadiu());
        }

        boolean ok = UiHelper.showFormDialog(this,
                existenta == null ? "Înregistrează daună" : "Editează daună",
                "Poliță*:", cmbPolita,
                "Expert:", cmbExpert,
                "Data Eveniment*:", txtEveniment,
                "Data Înregistrare*:", txtInreg,
                "Sumă Solicitată*:", txtSolicitat,
                "Sumă Aprobată:", txtAprobat,
                "Descriere*:", txtDescriere,
                "Stadiu*:", cmbStadiu
        );
        if (!ok) return;

        ComboItem selPolita = (ComboItem) cmbPolita.getSelectedItem();
        ComboItem selExpert = (ComboItem) cmbExpert.getSelectedItem();
        if (selPolita == null || selPolita.id() == null) {
            JOptionPane.showMessageDialog(this, "Selectează o poliță.");
            return;
        }

        try {
            DosarDauna d = existenta != null ? existenta : new DosarDauna();
            d.setIdPolita(selPolita.id());
            d.setIdExpert(selExpert != null ? selExpert.id() : null);
            d.setDataEveniment(LocalDate.parse(txtEveniment.getText().trim()));
            d.setDataInregistrare(LocalDate.parse(txtInreg.getText().trim()));
            d.setSumaSolicitata(new BigDecimal(txtSolicitat.getText().trim().replace(',', '.')));
            String aprText = txtAprobat.getText().trim();
            d.setSumaAprobata(aprText.isEmpty() ? null : new BigDecimal(aprText.replace(',', '.')));
            d.setDescriere(txtDescriere.getText().trim());
            d.setStadiu((String) cmbStadiu.getSelectedItem());

            if (d.getDescriere().isEmpty() || d.getSumaSolicitata().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Completează descrierea și o sumă solicitată > 0.");
                return;
            }

            UiHelper.runAsync(this, () -> {
                if (existenta == null) daunaDao.insert(d);
                else daunaDao.update(d);
                return null;
            }, v -> incarcaTot(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date sau sume invalide (format dată: AAAA-LL-ZZ).");
        }
    }

    private void stergeDauna() {
        DosarDauna sel = getDaunaSelectata();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează un dosar de daună.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Ștergi dosarul #" + sel.getIdDauna() + "?",
                "Confirmare", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        UiHelper.runAsync(this, () -> daunaDao.deleteById(sel.getIdDauna()), v -> incarcaTot(), null);
    }

    private void deschideFormularPlata() {
        JComboBox<ComboItem> cmbPolita = new JComboBox<>();
        JComboBox<ComboItem> cmbDauna = new JComboBox<>();
        cmbDauna.addItem(new ComboItem(null, "-- Fără dosar daună --"));
        JComboBox<ComboItem> cmbMetoda = new JComboBox<>();
        JComboBox<String> cmbTip = new JComboBox<>(TIPURI_PLATA);
        JTextField txtData = new JTextField(LocalDate.now().toString());
        JTextField txtSuma = new JTextField();
        JTextField txtRef = new JTextField();

        mapPolite.forEach((id, nr) -> cmbPolita.addItem(new ComboItem(id, nr)));
        daune.forEach(d -> cmbDauna.addItem(new ComboItem(d.getIdDauna(), "Dosar #" + d.getIdDauna())));
        mapMetode.forEach((id, den) -> cmbMetoda.addItem(new ComboItem(id, den)));

        boolean ok = UiHelper.showFormDialog(this, "Înregistrează plată",
                "Poliță*:", cmbPolita,
                "Dosar daună:", cmbDauna,
                "Metodă*:", cmbMetoda,
                "Tip plată*:", cmbTip,
                "Data*:", txtData,
                "Sumă*:", txtSuma,
                "Referință:", txtRef
        );
        if (!ok) return;

        ComboItem selPolita = (ComboItem) cmbPolita.getSelectedItem();
        ComboItem selDauna = (ComboItem) cmbDauna.getSelectedItem();
        ComboItem selMetoda = (ComboItem) cmbMetoda.getSelectedItem();
        if (selPolita == null || selMetoda == null || selPolita.id() == null || selMetoda.id() == null) {
            JOptionPane.showMessageDialog(this, "Selectează polița și metoda de plată.");
            return;
        }

        try {
            Plata p = new Plata();
            p.setIdPolita(selPolita.id());
            p.setIdDauna(selDauna != null ? selDauna.id() : null);
            p.setIdMetoda(selMetoda.id());
            p.setTipPlata((String) cmbTip.getSelectedItem());
            p.setDataPlatii(LocalDate.parse(txtData.getText().trim()));
            p.setSuma(new BigDecimal(txtSuma.getText().trim().replace(',', '.')));
            String ref = txtRef.getText().trim();
            p.setReferintaBancara(ref.isEmpty() ? null : ref);

            if (p.getSuma().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Suma plății trebuie să fie > 0.");
                return;
            }

            UiHelper.runAsync(this, () -> {
                plataDao.insert(p);
                return null;
            }, v -> incarcaTot(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date sau sumă invalide (format dată: AAAA-LL-ZZ).");
        }
    }

    private void stergePlata() {
        Plata sel = getPlataSelectata();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selectează o plată.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Ștergi plata #" + sel.getIdPlata() + "?",
                "Confirmare", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

        UiHelper.runAsync(this, () -> plataDao.deleteById(sel.getIdPlata()), v -> incarcaTot(), null);
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}