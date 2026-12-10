package com.asigurari.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public final class ModernTheme {

    public static final Color BG_APP = new Color(244, 246, 250);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_ALT_ROW = new Color(248, 250, 252);
    public static final Color BG_SELECTION = new Color(219, 234, 254);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);
    public static final Color ACCENT = new Color(37, 99, 235);
    public static final Color ACCENT_SOFT = new Color(203, 213, 225);

    private static final Font FONT_PRIMARY_BTN = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FONT_SECONDARY_BTN = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_TABLE = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 12);
    private static final Dimension BTN_SIZE = new Dimension(150, 32);
    private static final Dimension INPUT_SIZE = new Dimension(220, 32);

    private ModernTheme() {
    }

    public static void stylePrimaryButton(JButton button) {
        if (button == null) return;
        button.setFont(FONT_PRIMARY_BTN);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(BTN_SIZE);
        button.setMinimumSize(BTN_SIZE);
        button.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
    }

    public static void styleSecondaryButton(JButton button) {
        if (button == null) return;
        button.setFont(FONT_SECONDARY_BTN);
        button.setBackground(BG_CARD);
        button.setForeground(TEXT_PRIMARY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(BTN_SIZE);
        button.setMinimumSize(BTN_SIZE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_SOFT, 1, true),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    public static void styleTextField(JTextField field) {
        if (field == null) return;
        field.setFont(FONT_INPUT);
        field.setBackground(BG_CARD);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT);
        field.setPreferredSize(INPUT_SIZE);
        field.setMinimumSize(new Dimension(140, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_SOFT, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    public static void styleSearchField(JTextField field, String placeholder) {
        if (field == null) return;
        styleTextField(field);

        String hint = (placeholder == null) ? "" : placeholder;
        if (field.getText().isEmpty() && !hint.isEmpty()) {
            field.setText(hint);
            field.setForeground(TEXT_MUTED);
        }

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (!hint.isEmpty() && hint.equals(field.getText()) && field.getForeground().equals(TEXT_MUTED)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (!hint.isEmpty() && field.getText().trim().isEmpty()) {
                    field.setText(hint);
                    field.setForeground(TEXT_MUTED);
                }
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_SOFT, 1, true),
                        BorderFactory.createEmptyBorder(5, 10, 5, 10)
                ));
            }
        });
    }

    public static JPanel createToolbar(JButton... buttons) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            JButton b = buttons[i];
            if (b == null) continue;
            if (i == 0) {
                stylePrimaryButton(b);
            } else {
                styleSecondaryButton(b);
            }
            bar.add(b);
        }
        return bar;
    }

    public static void styleTable(JTable table) {
        if (table == null) return;
        table.setFont(FONT_TABLE);
        table.setRowHeight(26);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setSelectionBackground(BG_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setFont(FONT_HEADER);
            header.setBackground(BG_ALT_ROW);
            header.setForeground(TEXT_PRIMARY);
            header.setReorderingAllowed(false);
            header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, ACCENT_SOFT));
        }
    }
}