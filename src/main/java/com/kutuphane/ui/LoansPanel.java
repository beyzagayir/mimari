package com.kutuphane.ui;

import com.kutuphane.model.BookCopy;
import com.kutuphane.model.Loan;
import com.kutuphane.model.ReturnCondition;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Personel: ödünç verme ve iade alma işlemleri. */
public class LoansPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final JComboBox<User> memberBox = new JComboBox<>();
    private final JComboBox<BookCopy> copyBox = new JComboBox<>();
    private final JCheckBox showAll = new JCheckBox("Geçmiş (iade edilmiş) kayıtları da göster");
    private final JComboBox<ReturnCondition> conditionBox = new JComboBox<>(ReturnCondition.values());
    private final DefaultTableModel model = Ui.model("Üye No", "Üye", "Kitap", "Barkod", "Ödünç Tarihi",
            "Son İade", "İade Tarihi", "Durum", "Ceza");
    private final JTable table = Ui.table(model);
    private List<Loan> loans = new ArrayList<>();

    public LoansPanel() {
        JPanel lend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        lend.setBorder(BorderFactory.createTitledBorder("Ödünç Ver"));
        memberBox.setPrototypeDisplayValue(null);
        lend.add(new JLabel("Üye:"));
        lend.add(memberBox);
        lend.add(new JLabel("Kopya:"));
        lend.add(copyBox);
        lend.add(Ui.button("Ödünç Ver", this::lend));
        add(lend, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        showAll.addActionListener(e -> Ui.run(this, this::refresh));
        JPanel south = Ui.flow(showAll, new JLabel("   İade durumu:"), conditionBox,
                Ui.button("Seçili Ödünçü İade Al", this::returnSelected), Ui.button("Yenile", this::refresh));
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        User selMember = (User) memberBox.getSelectedItem();
        BookCopy selCopy = (BookCopy) copyBox.getSelectedItem();
        memberBox.removeAllItems();
        for (User u : service.getMembers()) {
            if (u.isActive()) {
                memberBox.addItem(u);
                if (selMember != null && u.getId() == selMember.getId()) {
                    memberBox.setSelectedItem(u);
                }
            }
        }
        copyBox.removeAllItems();
        for (BookCopy c : service.getLendableCopies()) {
            copyBox.addItem(c);
            if (selCopy != null && c.getId() == selCopy.getId()) {
                copyBox.setSelectedItem(c);
            }
        }

        loans = service.getLoans(!showAll.isSelected());
        model.setRowCount(0);
        for (Loan l : loans) {
            model.addRow(new Object[]{l.getMemberNo(), l.getMemberName(), l.getBookTitle(), l.getBarcode(),
                    Ui.date(l.getLoanDate()), Ui.date(l.getDueDate()), Ui.date(l.getReturnDate()),
                    l.getStatusText(), Ui.money(l.getFine())});
        }
    }

    private void lend() {
        User member = (User) memberBox.getSelectedItem();
        BookCopy copy = (BookCopy) copyBox.getSelectedItem();
        if (member == null) {
            throw new com.kutuphane.exception.BusinessException("Önce 'Üyeler' sekmesinden bir üye ekleyin.");
        }
        if (copy == null) {
            throw new com.kutuphane.exception.BusinessException("Ödünç verilebilecek (rafta veya ayrılmış) kopya bulunmuyor.");
        }
        Loan loan = service.lend(member.getId(), copy.getBarcode());
        Ui.info(this, "Ödünç verildi.\nKitap: " + loan.getBookTitle() + "\nÜye: " + loan.getMemberName()
                + "\nSon iade tarihi: " + Ui.date(loan.getDueDate()));
        refresh();
    }

    private void returnSelected() {
        int row = Ui.requireSelection(table, "Lütfen iade alınacak ödünç kaydını listeden seçin.");
        Loan l = loans.get(row);
        ReturnCondition cond = (ReturnCondition) conditionBox.getSelectedItem();
        Loan result = service.returnLoan(l.getId(), cond);
        String msg = "İade alındı: " + result.getBookTitle() + " (" + cond + ")";
        if (result.getFine() > 0) {
            msg += "\nGecikme cezası: " + Ui.money(result.getFine());
        }
        Ui.info(this, msg);
        refresh();
    }
}
