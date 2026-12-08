package com.kutuphane.ui;

import com.kutuphane.model.Loan;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Üye: mevcut ödünç kitaplar (activeOnly = true) veya tüm geçmiş işlemler (false). */
public class MyLoansPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final User user;
    private final boolean activeOnly;
    private final DefaultTableModel model = Ui.model("Kitap", "Barkod", "Ödünç Tarihi", "Son İade Tarihi",
            "İade Tarihi", "Durum", "Gecikme Cezası");
    private final JTable table = Ui.table(model);
    private final JLabel summary = new JLabel(" ");

    public MyLoansPanel(User user, boolean activeOnly) {
        this.user = user;
        this.activeOnly = activeOnly;
        JLabel title = new JLabel(activeOnly
                ? "Şu an üzerinizde bulunan kitaplar"
                : "Geçmiş ödünç alma ve iade işlemleriniz");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(summary, BorderLayout.WEST);
        south.add(Ui.button("Yenile", this::refresh), BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        List<Loan> loans = service.getMemberLoans(user.getId(), activeOnly);
        model.setRowCount(0);
        double totalFine = 0;
        int overdue = 0;
        for (Loan l : loans) {
            model.addRow(new Object[]{l.getBookTitle(), l.getBarcode(), Ui.date(l.getLoanDate()),
                    Ui.date(l.getDueDate()), Ui.date(l.getReturnDate()), l.getStatusText(), Ui.money(l.getFine())});
            totalFine += l.getFine();
            if (l.isOverdue()) {
                overdue++;
            }
        }
        summary.setText("Kayıt sayısı: " + loans.size()
                + (activeOnly ? "   |   Gecikmiş kitap: " + overdue : "")
                + "   |   Toplam ceza: " + Ui.money(totalFine));
    }
}
