package com.asigurari.ui;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class UiHelper {

    private UiHelper() {
    }

    public static <T> void runAsync(Component parent, Callable<T> task, Consumer<T> onSuccess, Runnable onAlways) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    showError(parent, "Eroare la operarea cu baza de date", ex);
                } finally {
                    if (onAlways != null) {
                        onAlways.run();
                    }
                }
            }
        }.execute();
    }

    public static <T> void runAction(Component parent, javax.swing.AbstractButton trigger,
                                   Callable<T> task, Consumer<T> onSuccess) {
        if (trigger != null) {
            trigger.setEnabled(false);
        }
        runAsync(parent, task, onSuccess, () -> {
            if (trigger != null) {
                trigger.setEnabled(true);
            }
        });
    }

    public static boolean showFormDialog(Component parent, String title, Object... labelsAndFields) {
        int rows = labelsAndFields.length / 2;
        JPanel panel = new JPanel(new GridLayout(rows, 2, 8, 6));
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            panel.add(new JLabel(labelsAndFields[i].toString()));
            panel.add((JComponent) labelsAndFields[i + 1]);
        }
        int res = JOptionPane.showConfirmDialog(
                parent, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        return res == JOptionPane.OK_OPTION;
    }

    public static void showError(Component parent, String title, Exception ex) {
        Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
        JOptionPane.showMessageDialog(parent, title + ": " + cause.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
    }

    public static void selectComboById(JComboBox<ComboItem> combo, Integer id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (Objects.equals(combo.getItemAt(i).id(), id)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    public record ComboItem(Integer id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}