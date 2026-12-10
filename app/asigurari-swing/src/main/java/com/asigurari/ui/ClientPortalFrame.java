package com.asigurari.ui;

import com.asigurari.dao.DosarDaunaDao;
import com.asigurari.dao.MetodaPlataDao;
import com.asigurari.dao.PlataDao;
import com.asigurari.dao.PolitaDao;
import com.asigurari.dao.TipAsigurareDao;
import com.asigurari.model.DosarDauna;
import com.asigurari.model.Plata;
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
import java.util.Set;
import java.util.stream.Collectors;

public class ClientPortalFrame extends JFrame {

    private final Utilizator utilizator;
    private final PolitaDao politaDao = new PolitaDao();
    private final TipAsigurareDao tipDao = new TipAsigurareDao();
    private final DosarDaunaDao daunaDao = new DosarDaunaDao();
    private final PlataDao plataDao = new PlataDao();
    private final MetodaPlataDao metodaDao = new MetodaPlataDao();

    private final Map<Integer, String> mapTipuri = new HashMap<>();
    private final Map<Integer, String> mapPoliteClient = new HashMap<>();
    private final Map<Integer, String> mapMetode = new HashMap<>();
    private List<Polita> politeClient = new ArrayList<>();

    private DefaultTableModel politeModel;
    private DefaultTableModel dauneModel;
    private DefaultTableModel platiModel;

    public ClientPortalFrame(Utilizator utilizator) {
        this.utilizator = Objects.requireNonNull(utilizator, "Utilizatorul nu poate fi null.");

        setTitle("Portal Client - " + safeText(utilizator.getUsername()));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 660);
        setLocationRelativeTo(null);
        getContentPane().setBackground(ModernTheme.BG_APP);
        setLayout(new BorderLayout(8, 8));

        add(construiesteHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Polițele mele", construiesteTabPolite());
        tabs.addTab("Daunele mele", construiesteTabDaune());
        tabs.addTab("Plățile mele", construiesteTabPlati());

        add(tabs, BorderLayout.CENTER);
        incarcaDateClient();
    }

    private JPanel construiesteHeader() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(ModernTheme.BG_CARD);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTheme.ACCENT_SOFT),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        Integer idClient = utilizator.getIdClient();
        String clientLabel = (idClient != null && idClient > 0) ? String.valueOf(idClient) : "neasociat";

        JLabel lblInfo = new JLabel("Client: " + safeText(utilizator.getUsername()) + "  |  ID Client: " + clientLabel);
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

    private JPanel construiesteTabPolite() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(ModernTheme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnRefresh = new JButton("Reîncarcă");
        btnRefresh.addActionListener(e -> incarcaDateClient());
        ModernTheme.styleSecondaryButton(btnRefresh);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);
        bar.add(btnRefresh);
        panel.add(bar, BorderLayout.NORTH);

        politeModel = new DefaultTableModel(
                new String[]{"ID", "Nr. Poliță", "Tip", "Început", "Expirare", "Sumă Asigurată", "Primă", "Stare"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tbl = new JTable(politeModel);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tbl);

        panel.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construiesteTabDaune() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(ModernTheme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAvizeaza = new JButton("Avizează daună");
        JButton btnRefresh = new JButton("Reîncarcă");
        btnAvizeaza.addActionListener(e -> deschideFormularAvizareDauna());
        btnRefresh.addActionListener(e -> incarcaDateClient());

        panel.add(ModernTheme.createToolbar(btnAvizeaza, btnRefresh), BorderLayout.NORTH);

        dauneModel = new DefaultTableModel(
                new String[]{"ID", "Poliță", "Data Eveniment", "Descriere", "Sumă Solicitată", "Sumă Aprobată", "Stadiu"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tbl = new JTable(dauneModel);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tbl);

        panel.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construiesteTabPlati() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(ModernTheme.BG_APP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnPlateste = new JButton("Plătește primă");
        JButton btnRefresh = new JButton("Reîncarcă");
        btnPlateste.addActionListener(e -> deschideFormularPlataClient());
        btnRefresh.addActionListener(e -> incarcaDateClient());

        panel.add(ModernTheme.createToolbar(btnPlateste, btnRefresh), BorderLayout.NORTH);

        platiModel = new DefaultTableModel(
                new String[]{"ID", "Poliță", "Metodă", "Data", "Sumă", "Tip", "Referință"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tbl = new JTable(platiModel);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setAutoCreateRowSorter(true);
        ModernTheme.styleTable(tbl);

        panel.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return panel;
    }

    private void incarcaDateClient() {
        Integer idClient = utilizator.getIdClient();
        UiHelper.runAsync(this, () -> {
            mapTipuri.clear();
            mapPoliteClient.clear();
            mapMetode.clear();

            tipDao.findAll().forEach(t -> {
                if (t != null && t.getIdTip() > 0) {
                    String den = safeText(t.getDenumire());
                    mapTipuri.put(t.getIdTip(), den.isEmpty() ? "Tip #" + t.getIdTip() : den);
                }
            });

            metodaDao.findAll().forEach(m -> {
                if (m != null && m.getIdMetoda() > 0) {
                    String den = safeText(m.getDenumire());
                    mapMetode.put(m.getIdMetoda(), den.isEmpty() ? "Metodă #" + m.getIdMetoda() : den);
                }
            });

            if (idClient != null && idClient > 0) {
                politeClient = politaDao.findAll().stream()
                        .filter(p -> p != null && p.getIdClient() == idClient)
                        .toList();
            } else {
                politeClient = List.of();
            }

            politeClient.forEach(p -> mapPoliteClient.put(p.getIdPolita(), safeText(p.getNrPolita())));
            Set<Integer> idsPolite = politeClient.stream().map(Polita::getIdPolita).collect(Collectors.toSet());

            List<DosarDauna> daune = daunaDao.findAll().stream()
                    .filter(d -> d != null && idsPolite.contains(d.getIdPolita()))
                    .toList();

            List<Plata> plati = plataDao.findAll().stream()
                    .filter(p -> p != null && idsPolite.contains(p.getIdPolita()))
                    .toList();

            return new Object[]{daune, plati};
        }, res -> {
            @SuppressWarnings("unchecked")
            List<DosarDauna> daune = (List<DosarDauna>) res[0];
            @SuppressWarnings("unchecked")
            List<Plata> plati = (List<Plata>) res[1];

            politeModel.setRowCount(0);
            for (Polita p : politeClient) {
                politeModel.addRow(new Object[]{
                        p.getIdPolita(),
                        safeText(p.getNrPolita()),
                        p.getIdTip() <= 0 ? "-" : mapTipuri.getOrDefault(p.getIdTip(), "Tip #" + p.getIdTip()),
                        p.getDataInceput(),
                        p.getDataExpirarii(),
                        p.getSumaAsigurata(),
                        p.getPrimaAsigurare(),
                        safeText(p.getStare())
                });
            }

            dauneModel.setRowCount(0);
            for (DosarDauna d : daune) {
                dauneModel.addRow(new Object[]{
                        d.getIdDauna(),
                        mapPoliteClient.getOrDefault(d.getIdPolita(), "#" + d.getIdPolita()),
                        d.getDataEveniment(),
                        safeText(d.getDescriere()),
                        d.getSumaSolicitata(),
                        d.getSumaAprobata(),
                        safeText(d.getStadiu())
                });
            }

            platiModel.setRowCount(0);
            for (Plata pl : plati) {
                platiModel.addRow(new Object[]{
                        pl.getIdPlata(),
                        mapPoliteClient.getOrDefault(pl.getIdPolita(), "#" + pl.getIdPolita()),
                        pl.getIdMetoda() <= 0 ? "-" : mapMetode.getOrDefault(pl.getIdMetoda(), "#" + pl.getIdMetoda()),
                        pl.getDataPlatii(),
                        pl.getSuma(),
                        safeText(pl.getTipPlata()),
                        safeText(pl.getReferintaBancara())
                });
            }
        }, null);
    }

    private void deschideFormularAvizareDauna() {
        if (politeClient.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nu ai polițe active pentru a aviza o daună.");
            return;
        }
        JComboBox<ComboItem> cmbPolita = new JComboBox<>();
        politeClient.forEach(p -> cmbPolita.addItem(new ComboItem(p.getIdPolita(), safeText(p.getNrPolita()))));
        JTextField txtEveniment = new JTextField(LocalDate.now().toString());
        JTextField txtSolicitat = new JTextField();
        JTextField txtDescriere = new JTextField();

        boolean ok = UiHelper.showFormDialog(this, "Avizează daună nouă",
                "Poliță*:", cmbPolita,
                "Data eveniment (AAAA-LL-ZZ)*:", txtEveniment,
                "Sumă solicitată*:", txtSolicitat,
                "Descriere*:", txtDescriere
        );
        if (!ok) return;

        ComboItem selPolita = (ComboItem) cmbPolita.getSelectedItem();
        if (selPolita == null || selPolita.id() == null) return;

        try {
            DosarDauna d = new DosarDauna();
            d.setIdPolita(selPolita.id());
            d.setDataEveniment(LocalDate.parse(txtEveniment.getText().trim()));
            d.setDataInregistrare(LocalDate.now());
            d.setSumaSolicitata(new BigDecimal(txtSolicitat.getText().trim().replace(',', '.')));
            d.setDescriere(txtDescriere.getText().trim());
            d.setStadiu("IN_ANALIZA");

            if (d.getDescriere().isEmpty() || d.getSumaSolicitata().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Completează descrierea și o sumă solicitată > 0.");
                return;
            }

            UiHelper.runAsync(this, () -> {
                daunaDao.insert(d);
                return null;
            }, v -> incarcaDateClient(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Date sau sumă invalide (format dată: AAAA-LL-ZZ).");
        }
    }

    private void deschideFormularPlataClient() {
        if (politeClient.isEmpty() || mapMetode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nu există polițe sau metode de plată disponibile.");
            return;
        }
        JComboBox<ComboItem> cmbPolita = new JComboBox<>();
        politeClient.forEach(p -> cmbPolita.addItem(new ComboItem(p.getIdPolita(), safeText(p.getNrPolita()))));
        JComboBox<ComboItem> cmbMetoda = new JComboBox<>();
        mapMetode.forEach((id, den) -> cmbMetoda.addItem(new ComboItem(id, den)));
        JTextField txtSuma = new JTextField();
        JTextField txtRef = new JTextField();

        boolean ok = UiHelper.showFormDialog(this, "Plată primă asigurare",
                "Poliță*:", cmbPolita,
                "Metodă plată*:", cmbMetoda,
                "Sumă*:", txtSuma,
                "Referință:", txtRef
        );
        if (!ok) return;

        ComboItem selPolita = (ComboItem) cmbPolita.getSelectedItem();
        ComboItem selMetoda = (ComboItem) cmbMetoda.getSelectedItem();
        if (selPolita == null || selMetoda == null || selPolita.id() == null || selMetoda.id() == null) return;

        try {
            Plata p = new Plata();
            p.setIdPolita(selPolita.id());
            p.setIdMetoda(selMetoda.id());
            p.setTipPlata("PRIMA_ASIGURARE");
            p.setDataPlatii(LocalDate.now());
            p.setSuma(new BigDecimal(txtSuma.getText().trim().replace(',', '.')));
            String ref = txtRef.getText().trim();
            p.setReferintaBancara(ref.isEmpty() ? null : ref);

            if (p.getSuma().compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Suma trebuie să fie > 0.");
                return;
            }

            UiHelper.runAsync(this, () -> {
                plataDao.insert(p);
                return null;
            }, v -> incarcaDateClient(), null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sumă invalidă.");
        }
    }

    private String safeText(String s) {
        return s == null ? "" : s.trim();
    }
}