package com.kutuphane.ui;

import com.kutuphane.exception.BusinessException;
import com.kutuphane.exception.DataAccessException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Arayüz için ortak yardımcı metotlar. */
public final class Ui {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Ui() { }

    public static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // varsayılan görünüm kullanılır
        }
        Font base = new Font("SansSerif", Font.PLAIN, 13);
        for (String key : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "Table.font", "TableHeader.font", "TabbedPane.font", "TextArea.font",
                "CheckBox.font", "OptionPane.messageFont", "OptionPane.buttonFont"}) {
            UIManager.put(key, base);
        }
    }

    public static String date(LocalDate d) {
        return d == null ? "-" : d.format(DATE);
    }

    public static String dateTime(LocalDateTime d) {
        return d == null ? "-" : d.format(DATETIME);
    }

    public static String money(double v) {
        return String.format("%.2f TL", v);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Onay", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** İşlemi güvenli çalıştırır: iş kuralı ve veritabanı hatalarını kullanıcıya mesaj olarak gösterir. */
    public static void run(Component parent, Runnable action) {
        try {
            action.run();
        } catch (BusinessException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        } catch (DataAccessException ex) {
            ex.printStackTrace();
            error(parent, "Veritabanı hatası: " + ex.getMessage());
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            error(parent, "Beklenmeyen bir hata oluştu: " + ex.getMessage());
        }
    }

    public static JButton button(String text, Runnable action) {
        JButton b = new JButton(text);
        b.addActionListener(e -> run(b, action));
        return b;
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    /** Seçili satırın model indeksini döndürür; seçim yoksa -1. */
    public static int selectedRow(JTable table) {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? -1 : table.convertRowIndexToModel(viewRow);
    }

    /** Seçili satırın model indeksini döndürür; seçim yoksa uyarı verir. */
    public static int requireSelection(JTable table, String message) {
        int row = selectedRow(table);
        if (row < 0) {
            throw new BusinessException(message);
        }
        return row;
    }

    public static JPanel flow(Component... components) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        for (Component c : components) {
            p.add(c);
        }
        return p;
    }

    /** Form düzeni: col = 0 veya 1 (iki sütunlu form). */
    public static void addField(JPanel form, int row, int col, String label, JComponent field) {
        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = col * 2;
        lc.gridy = row;
        lc.anchor = GridBagConstraints.NORTHWEST;
        lc.insets = new Insets(4, 8, 4, 6);
        form.add(new JLabel(label), lc);

        GridBagConstraints fc = new GridBagConstraints();
        fc.gridx = col * 2 + 1;
        fc.gridy = row;
        fc.weightx = 1;
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.insets = new Insets(4, 0, 4, 8);
        form.add(field, fc);
    }
}
