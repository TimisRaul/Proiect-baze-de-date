package com.asigurari.ui;

import com.asigurari.dao.DocumentDaunaDao;
import com.asigurari.dao.DosarDaunaDao;
import com.asigurari.dao.PolitaDao;
import com.asigurari.model.DocumentDauna;
import com.asigurari.model.DosarDauna;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class ExpertFrame extends JFrame {

    private static final String[] STADII_EVALUARE = {"DESCHIS", "IN_ANALIZA", "APROBAT", "RESPINS", "INCHIS"};

    private final Utilizator utilizator;
    private final DosarDaunaDao daunaDao = new DosarDaunaDao();
    private final DocumentDaunaDao docDao = new DocumentDaunaDao();
    private final PolitaDao politaDao = new PolitaDao();

    private final Map<Integer, String> mapPolite = new HashMap<>();
    private List<DosarDauna> dosareAlocate = new ArrayList<>();

    private DefaultTableModel dosareModel;
    private JTable tblDosare;
    private DefaultTableModel docModel;

    public ExpertFrame(Utilizator utilizator) {
        this.utilizator = Objects.requireNonNull(utilizator, "Utilizatorul nu poate fi null.");

        setTitle("Portal Expert - " + safeText(utilizator.getUsername()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 660);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ModernTheme.BG_APP);
        setLayout(new BorderLayout(8, 8));

        add(construiesteHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dosare daună alocate", construiesteTabDosare());
        tabs.addTab("Documente daună", construiesteTabDocumente());

        add(tabs, BorderLayout.CENTER);
        incarcaDateExpert();
    }

    private JPanel construiesteHeader() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(ModernTheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTheme.ACCENT_SOFT),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        Integer idExpert = utilizator.getIdExpert();
        String expertLabel = (idExpert != null && idExpert > 0) ? String.valueOf(idExpert) : "neasociat";

        JLabel lblInfo = new JLabel("Expert: " + safeText(utilizator.getUsername()) + "  |  ID Expert: " + expertLabel);
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfo.setForeground(ModernTheme.TEXT_PRIMARY);

        JButton btnDeconectare = new JButton("Deconectare");
        ModernTheme.styleSecondaryButton(btnDeconectare);
        btnDeconectare.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightBar.setOpaque(false);
        rightBar.add(btnDeconectare);

        topBar.add(lblInfo, BorderLayout.WEST);
        topBar.add(rightBar, BorderLayout.EAST);
        return topBar;
    }

    private JPanel construiesteTabDosare() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(ModernTheme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnEvalueaza = new JButton("Evaluează dosar");
        JButton btnRefresh = new JButton("Reîncarcă");
        btnEvalueaza.addActionListener(e -> deschideFormularEvaluare());
        btnRefresh.addActionListener(e -> incarcaDateExpert());

        panel.add(ModernTheme.createToolbar(btnEvalueaza, btnRefresh), BorderLayout.NORTH);

        dosareModel = new DefaultTableModel(
                new String[]{"ID", "Poliță", "Eveniment", "Descriere", "Solicitat", "Aprobat", "Stadiu"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblDosare = new JTable(dosareModel);
        tblDosare.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDosare.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tblDosare);

        panel.add(new JScrollPane(tblDosare), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construiesteTabDocumente() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(ModernTheme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAdaugaDoc = new JButton("Adaugă document");
        JButton btnRefresh = new JButton("Reîncarcă");
        btnAdaugaDoc.addActionListener(e -> deschideFormularDocument());
        btnRefresh.addActionListener(e -> incarcaDateExpert());

        panel.add(ModernTheme.createToolbar(btnAdaugaDoc, btnRefresh), BorderLayout.NORTH);

        docModel = new DefaultTableModel(
                new String[]{"ID", "ID Dosar", "Nume fișier", "Tip document", "Cale fișier"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblDoc = new JTable(docModel);
        tblDoc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDoc.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tblDoc);

        panel.add(new JScrollPane(tblDoc), BorderLayout.CENTER);
        return panel;
    }

    private void incarcaDateExpert() {
        Integer idExpert = utilizator.getIdExpert();
        UiHelper.runAsync(this, () -> {
            mapPolite.clear();
            politaDao.findAll().forEach(p -> {
                if (p != null && p.getIdPolita() > 0) {
                    mapPolite.put(p.getIdPolita(), safeText(p.getNrPolita()));
                }
            });

            if (idExpert != null && idExpert > 0) {
                dosareAlocate = daunaDao.findAll().stream()
                        .filter(d -> d != null && d.getIdExpert() == idExpert)
                        .toList();
            } else {
                dosareAlocate = List.of();
            }

            Set<Integer> idsDosare = dosareAlocate.stream().map(DosarDauna::getIdDauna).collect(Collectors.toSet());
            return docDao.findAll().stream()
                    .filter(doc -> doc != null && idsDosare.contains(doc.getIdDauna()))
                    .toList();
        }, docs -> {
            dosareModel.setRowCount(0);
            for (DosarDauna d : dosareAlocate) {
                dosareModel.addRow(new Object[]{
                        d.getIdDauna(),
                        mapPolite.getOrDefault(d.getIdPolita(), "#" + d.getIdPolita()),
                        d.getDataEveniment(),
                        safeText(d.getDescriere()),
                        d.getSumaSolicitata(),
                        d.getSumaAprobata(),
                        safeText(d.getStadiu())
                });
            }

            docModel.setRowCount(0);
            for (DocumentDauna doc : docs) {
                docModel.addRow(new Object[]{
                        doc.getIdDocument(),
                        doc.getIdDauna(),
                        safeText(doc.getNumeFisier()),
                        safeText(doc.getTipDocument()),
                        safeText(doc.getCaleFisier())
                });
            }
        }, null);
    }

    private void deschideFormularEvaluare() {
        int row = tblDosare.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selectează un dosar de daună.");
            return;
        }
        Object val = dosareModel.getValueAt(tblDosare.convertRowIndexToModel(row), 0);
        if (!(val instanceof Integer id)) return;

        DosarDauna sel = dosareAlocate.stream().filter(d -> d.getIdDauna() == id).findFirst().orElse(null);
        if (sel == null) return;

        JTextField txtAprobat = new JTextField(sel.getSumaAprobata() != null ? sel.getSumaAprobata().toPlainString() : "");
        JComboBox<String> cmbStadiu = new JComboBox<>(STADII_EVALUARE);
        if (sel.getStadiu() != null) {
            cmbStadiu.setSelectedItem(sel.getStadiu().toUpperCase().replace(' ', '_'));
        }
        JTextField txtDescriere = new JTextField(safeText(sel.getDescriere()));

        boolean ok = UiHelper.showFormDialog(this, "Evaluare dosar #" + sel.getIdDauna(),
                "Sumă aprobată:", txtAprobat,
                "Stadiu*:", cmbStadiu,
                "Constatare / Descriere*:", txtDescriere
        );
        if (!ok) return;

        try {
            String apr = txtAprobat.getText().trim();
            sel.setSumaAprobata(apr.isEmpty() ? null : new BigDecimal(apr.replace(',', '.')));
            sel.setStadiu((String) cmbStadiu.getSelectedItem());
            sel.setDescriere(txtDescriere.getText().trim());

            if (sel.getDescriere().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Descrierea / constatarea nu poate fi goală.");
                return;
            }

            UiHelper.runAsync(this, () -> {
                daunaDao.update(sel);
                return null;
            }, v -> incarcaDateExpert(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sumă aprobată invalidă.");
        }
    }

    private void deschideFormularDocument() {
        if (dosareAlocate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nu ai dosare de daună alocate.");
            return;
        }
        JComboBox<ComboItem> cmbDosar = new JComboBox<>();
        dosareAlocate.forEach(d -> cmbDosar.addItem(new ComboItem(d.getIdDauna(), "Dosar #" + d.getIdDauna())));
        JTextField txtNumeFisier = new JTextField();
        JTextField txtTip = new JTextField("PROCES_VERBAL");
        JTextField txtCale = new JTextField();

        boolean ok = UiHelper.showFormDialog(this, "Adaugă document daună",
                "Dosar daună*:", cmbDosar,
                "Nume fișier*:", txtNumeFisier,
                "Tip document*:", txtTip,
                "Cale / Referință fișier*:", txtCale
        );
        if (!ok) return;

        ComboItem selDosar = (ComboItem) cmbDosar.getSelectedItem();
        if (selDosar == null || selDosar.id() == null) return;

        String numeFisier = txtNumeFisier.getText().trim();
        String tip = txtTip.getText().trim();
        String cale = txtCale.getText().trim();
        if (numeFisier.isEmpty() || tip.isEmpty() || cale.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Completează numele fișierului, tipul și calea.");
            return;
        }

        DocumentDauna doc = new DocumentDauna();
        doc.setIdDauna(selDosar.id());
        doc.setNumeFisier(numeFisier);
        doc.setTipDocument(tip);
        doc.setCaleFisier(cale);

        UiHelper.runAsync(this, () -> {
            docDao.insert(doc);
            return null;
        }, v -> incarcaDateExpert(), null);
    }

    private String safeText(String s) {
        return s == null ? "" : s.trim();
    }
}