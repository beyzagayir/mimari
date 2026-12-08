package com.kutuphane.ui;

import com.kutuphane.model.Book;
import com.kutuphane.model.BookCopy;
import com.kutuphane.model.CopyStatus;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Personel: fiziksel kitap kopyaları ve envanter yönetimi. */
public class CopiesPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final JComboBox<Book> bookBox = new JComboBox<>();
    private final JTextField barcodeField = new JTextField(14);
    private final JComboBox<CopyStatus> statusBox = new JComboBox<>(
            new CopyStatus[]{CopyStatus.AVAILABLE, CopyStatus.DAMAGED, CopyStatus.LOST});
    private final DefaultTableModel model = Ui.model("Barkod", "Kitap", "Durum");
    private final JTable table = Ui.table(model);
    private List<BookCopy> copies = new ArrayList<>();
    private boolean loading = false;

    public CopiesPanel() {
        bookBox.setPrototypeDisplayValue(null);
        bookBox.addActionListener(e -> {
            if (!loading) {
                Ui.run(this, this::loadCopies);
            }
        });
        add(Ui.flow(new JLabel("Kitap:"), bookBox), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel add = Ui.flow(new JLabel("Yeni kopya barkodu (boş bırakılırsa otomatik):"), barcodeField,
                Ui.button("Kopya Ekle", this::addCopy), Ui.button("Seçili Kopyayı Sil", this::deleteCopy));
        JPanel status = Ui.flow(new JLabel("Seçili kopyanın durumunu değiştir:"), statusBox,
                Ui.button("Durumu Uygula", this::changeStatus));
        JPanel south = new JPanel(new GridLayout(2, 1));
        south.add(add);
        south.add(status);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        loading = true;
        Book selected = (Book) bookBox.getSelectedItem();
        bookBox.removeAllItems();
        List<Book> books = service.getBooks();
        Book toSelect = null;
        for (Book b : books) {
            bookBox.addItem(b);
            if (selected != null && b.getId() == selected.getId()) {
                toSelect = b;
            }
        }
        if (toSelect != null) {
            bookBox.setSelectedItem(toSelect);
        }
        loading = false;
        loadCopies();
    }

    private void loadCopies() {
        model.setRowCount(0);
        copies = new ArrayList<>();
        Book b = (Book) bookBox.getSelectedItem();
        if (b == null) {
            return;
        }
        copies = service.getCopies(b.getId());
        for (BookCopy c : copies) {
            model.addRow(new Object[]{c.getBarcode(), c.getBookTitle(), c.getStatus().getLabel()});
        }
    }

    private Book requireBook() {
        Book b = (Book) bookBox.getSelectedItem();
        if (b == null) {
            throw new com.kutuphane.exception.BusinessException("Önce 'Kitaplar' sekmesinden bir kitap ekleyin.");
        }
        return b;
    }

    private void addCopy() {
        Book b = requireBook();
        BookCopy c = service.addCopy(b.getId(), barcodeField.getText());
        barcodeField.setText("");
        Ui.info(this, "Kopya eklendi. Barkod: " + c.getBarcode());
        refresh();
    }

    private void deleteCopy() {
        int row = Ui.requireSelection(table, "Lütfen listeden bir kopya seçin.");
        BookCopy c = copies.get(row);
        if (!Ui.confirm(this, c.getBarcode() + " barkodlu kopya silinsin mi?")) {
            return;
        }
        service.deleteCopy(c.getId());
        Ui.info(this, "Kopya silindi.");
        refresh();
    }

    private void changeStatus() {
        int row = Ui.requireSelection(table, "Lütfen listeden bir kopya seçin.");
        BookCopy c = copies.get(row);
        CopyStatus target = (CopyStatus) statusBox.getSelectedItem();
        service.changeCopyStatus(c.getId(), target);
        Ui.info(this, "Kopya durumu güncellendi.");
        refresh();
    }
}
