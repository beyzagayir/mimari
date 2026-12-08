package com.kutuphane.ui;

import com.kutuphane.model.Book;
import com.kutuphane.model.SearchField;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Personel: kitap kataloğu CRUD işlemleri. */
public class BooksPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final JComboBox<SearchField> fieldBox = new JComboBox<>(SearchField.values());
    private final JTextField queryField = new JTextField(22);
    private final DefaultTableModel model = Ui.model("Kitap Adı", "Yazar", "Yayınevi", "Yıl", "Kategori", "ISBN",
            "Raf", "Toplam", "Ödünçte", "Uygun");
    private final JTable table = Ui.table(model);
    private List<Book> books = new ArrayList<>();
    private Book current = null;

    private final JTextField titleF = new JTextField(20);
    private final JTextField authorF = new JTextField(20);
    private final JTextField publisherF = new JTextField(20);
    private final JTextField yearF = new JTextField(20);
    private final JTextField categoryF = new JTextField(20);
    private final JTextField isbnF = new JTextField(20);
    private final JTextField shelfF = new JTextField(20);
    private final JTextArea descF = new JTextArea(3, 20);

    public BooksPanel() {
        queryField.addActionListener(e -> Ui.run(this, this::refresh));
        add(Ui.flow(new JLabel("Ara:"), fieldBox, queryField, Ui.button("Ara", this::refresh),
                Ui.button("Temizle", () -> {
                    queryField.setText("");
                    fieldBox.setSelectedIndex(0);
                    refresh();
                })), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Kitap Bilgileri"));
        Ui.addField(form, 0, 0, "Kitap Adı *:", titleF);
        Ui.addField(form, 0, 1, "Yazar *:", authorF);
        Ui.addField(form, 1, 0, "Yayınevi:", publisherF);
        Ui.addField(form, 1, 1, "Yayın Yılı:", yearF);
        Ui.addField(form, 2, 0, "Kategori:", categoryF);
        Ui.addField(form, 2, 1, "ISBN *:", isbnF);
        Ui.addField(form, 3, 0, "Raf/Bölüm:", shelfF);
        Ui.addField(form, 3, 1, "Açıklama:", new JScrollPane(descF));
        descF.setLineWrap(true);
        descF.setWrapStyleWord(true);

        JPanel buttons = Ui.flow(
                Ui.button("Yeni / Temizle", this::clearForm),
                Ui.button("Kaydet (Ekle / Güncelle)", this::save),
                Ui.button("Seçili Kitabı Sil", this::delete));
        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = Ui.selectedRow(table);
                if (row >= 0 && row < books.size()) {
                    fill(books.get(row));
                }
            }
        });
    }

    @Override
    public void refresh() {
        books = service.searchBooks(queryField.getText(), (SearchField) fieldBox.getSelectedItem());
        model.setRowCount(0);
        for (Book b : books) {
            model.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getPublisher(),
                    b.getPublishYear() == 0 ? "" : b.getPublishYear(), b.getCategory(), b.getIsbn(), b.getShelf(),
                    b.getTotalCopies(), b.getOnLoanCopies(), b.getAvailableCopies()});
        }
    }

    private void fill(Book b) {
        current = b;
        titleF.setText(b.getTitle());
        authorF.setText(b.getAuthor());
        publisherF.setText(nz(b.getPublisher()));
        yearF.setText(b.getPublishYear() == 0 ? "" : String.valueOf(b.getPublishYear()));
        categoryF.setText(nz(b.getCategory()));
        isbnF.setText(b.getIsbn());
        shelfF.setText(nz(b.getShelf()));
        descF.setText(nz(b.getDescription()));
    }

    private void clearForm() {
        current = null;
        table.clearSelection();
        for (JTextField f : new JTextField[]{titleF, authorF, publisherF, yearF, categoryF, isbnF, shelfF}) {
            f.setText("");
        }
        descF.setText("");
    }

    private void save() {
        Book b = new Book();
        if (current != null) {
            b.setId(current.getId());
        }
        b.setTitle(titleF.getText());
        b.setAuthor(authorF.getText());
        b.setPublisher(publisherF.getText().trim());
        String y = yearF.getText().trim();
        try {
            b.setPublishYear(y.isEmpty() ? 0 : Integer.parseInt(y));
        } catch (NumberFormatException ex) {
            throw new com.kutuphane.exception.BusinessException("Yayın yılı yalnızca rakamlardan oluşmalıdır.");
        }
        b.setCategory(categoryF.getText().trim());
        b.setIsbn(isbnF.getText());
        b.setShelf(shelfF.getText().trim());
        b.setDescription(descF.getText().trim());
        boolean isNew = b.getId() == 0;
        service.saveBook(b);
        Ui.info(this, isNew ? "Kitap eklendi. Kopya eklemek için 'Kopyalar / Envanter' sekmesini kullanın."
                : "Kitap bilgileri güncellendi.");
        clearForm();
        refresh();
    }

    private void delete() {
        int row = Ui.requireSelection(table, "Lütfen silinecek kitabı listeden seçin.");
        Book b = books.get(row);
        if (!Ui.confirm(this, "\"" + b.getTitle() + "\" kitabı ve tüm kopyaları silinecek. Emin misiniz?")) {
            return;
        }
        service.deleteBook(b.getId());
        Ui.info(this, "Kitap silindi.");
        clearForm();
        refresh();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
