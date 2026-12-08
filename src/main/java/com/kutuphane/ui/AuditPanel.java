package com.kutuphane.ui;

import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Personel: Observer deseni ile veritabanına yazılan olay günlüğü. */
public class AuditPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final DefaultTableModel model = Ui.model("Tarih", "Olay Türü", "Açıklama");
    private final JTable table = Ui.table(model);

    public AuditPanel() {
        add(new JLabel("Sistemde gerçekleşen son 300 olay (Observer deseni ile otomatik kaydedilir):"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Ui.flow(Ui.button("Yenile", this::refresh)), BorderLayout.SOUTH);
        table.setAutoCreateRowSorter(false);
        table.setRowSorter(null);
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (String[] row : service.getAuditLog(300)) {
            model.addRow(row);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(700);
    }
}
