package com.kutuphane.ui;

import com.kutuphane.model.Loan;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Üyenin mevcut ödünçlerini, geçmiş kayıtlarını, gecikmelerini ve cezalarını gösterir. */
public class MemberDetailDialog extends JDialog {

    public MemberDetailDialog(Window owner, User member) {
        super(owner, "Üye Detayı - " + member.getFullName(), ModalityType.APPLICATION_MODAL);
        LibraryService service = LibraryService.getInstance();
        List<Loan> active = service.getMemberLoans(member.getId(), true);
        List<Loan> all = service.getMemberLoans(member.getId(), false);

        double fineTotal = 0;
        int overdue = 0;
        for (Loan l : active) {
            fineTotal += l.getFine();
            if (l.isOverdue()) {
                overdue++;
            }
        }
        JLabel head = new JLabel("<html><b>" + member.getFullName() + "</b> (" + member.getUserNo() + ") &nbsp; | &nbsp; "
                + "E-posta: " + member.getEmail() + " &nbsp; | &nbsp; Telefon: "
                + (member.getPhone() == null ? "-" : member.getPhone()) + "<br>"
                + "Mevcut ödünç: " + active.size() + " &nbsp; | &nbsp; Gecikmiş: " + overdue
                + " &nbsp; | &nbsp; Güncel gecikme cezası: " + Ui.money(fineTotal) + "</html>");
        head.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Mevcut Ödünç Kitaplar", new JScrollPane(buildTable(active)));
        tabs.addTab("Tüm Geçmiş Kayıtlar", new JScrollPane(buildTable(all)));

        setLayout(new BorderLayout());
        add(head, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        JButton close = new JButton("Kapat");
        close.addActionListener(e -> dispose());
        JPanel south = new JPanel();
        south.add(close);
        add(south, BorderLayout.SOUTH);
        setSize(900, 480);
        setLocationRelativeTo(owner);
    }

    private JTable buildTable(List<Loan> loans) {
        DefaultTableModel m = Ui.model("Kitap", "Barkod", "Ödünç Tarihi", "Son İade", "İade Tarihi", "Durum", "Ceza");
        for (Loan l : loans) {
            m.addRow(new Object[]{l.getBookTitle(), l.getBarcode(), Ui.date(l.getLoanDate()), Ui.date(l.getDueDate()),
                    Ui.date(l.getReturnDate()), l.getStatusText(), Ui.money(l.getFine())});
        }
        return Ui.table(m);
    }
}
