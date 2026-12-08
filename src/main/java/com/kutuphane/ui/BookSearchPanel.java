package com.kutuphane.ui;

import com.kutuphane.model.Book;
import com.kutuphane.model.Reservation;
import com.kutuphane.model.ReservationStatus;
import com.kutuphane.model.SearchField;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Üye: kitap arama ve rezervasyon. */
public class BookSearchPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final User user;
    private final JComboBox<SearchField> fieldBox = new JComboBox<>(SearchField.values());
    private final JTextField queryField = new JTextField(25);
    private final DefaultTableModel model = Ui.model("Kitap Adı", "Yazar", "ISBN", "Kategori", "Yayınevi", "Yıl",
            "Raf/Bölüm", "Toplam Kopya", "Ödünçte", "Uygun Kopya");
    private final JTable table = Ui.table(model);
    private List<Book> books = new ArrayList<>();

    public BookSearchPanel(User user) {
        this.user = user;
        JButton search = Ui.button("Ara", this::refresh);
        queryField.addActionListener(e -> Ui.run(this, this::refresh));
        add(Ui.flow(new JLabel("Ara:"), fieldBox, queryField, search,
                Ui.button("Temizle", () -> {
                    queryField.setText("");
                    fieldBox.setSelectedIndex(0);
                    refresh();
                })), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Ui.flow(Ui.button("Seçili Kitap İçin Rezervasyon Yap", this::reserve),
                new JLabel("  (Rafta kopya varsa sizin için ayrılır, yoksa bekleme listesine eklenirsiniz.)")),
                BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        books = service.searchBooks(queryField.getText(), (SearchField) fieldBox.getSelectedItem());
        model.setRowCount(0);
        for (Book b : books) {
            model.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategory(), b.getPublisher(),
                    b.getPublishYear() == 0 ? "" : b.getPublishYear(), b.getShelf(), b.getTotalCopies(),
                    b.getOnLoanCopies(), b.getAvailableCopies()});
        }
    }

    private void reserve() {
        int row = Ui.requireSelection(table, "Lütfen listeden bir kitap seçin.");
        Book book = books.get(row);
        Reservation r = service.reserve(user.getId(), book.getId());
        if (r.getStatus() == ReservationStatus.READY) {
            Ui.info(this, "Rezervasyon oluşturuldu. \"" + book.getTitle() + "\" için bir kopya sizin adınıza ayrıldı"
                    + " (barkod: " + r.getBarcode() + "). Kütüphane görevlisinden teslim alabilirsiniz.");
        } else {
            Ui.info(this, "Rezervasyon oluşturuldu. Şu an rafta kopya olmadığı için bekleme listesine eklendiniz.");
        }
        refresh();
    }
}
