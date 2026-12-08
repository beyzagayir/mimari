package com.kutuphane.dao;

import com.kutuphane.model.BookCopy;
import com.kutuphane.model.CopyStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CopyDao extends AbstractDao<BookCopy> {

    private static final String BASE =
            "SELECT c.*, b.title FROM book_copies c JOIN books b ON b.id = c.book_id";

    @Override
    protected BookCopy map(ResultSet rs) throws SQLException {
        BookCopy c = new BookCopy();
        c.setId(rs.getLong("id"));
        c.setBookId(rs.getLong("book_id"));
        c.setBarcode(rs.getString("barcode"));
        c.setStatus(CopyStatus.valueOf(rs.getString("status")));
        c.setBookTitle(rs.getString("title"));
        return c;
    }

    public List<BookCopy> findAll() {
        return queryList(BASE + " ORDER BY b.title, c.barcode");
    }

    public Optional<BookCopy> findById(long id) {
        return queryOne(BASE + " WHERE c.id = ?", id);
    }

    public Optional<BookCopy> findByBarcode(String barcode) {
        return queryOne(BASE + " WHERE c.barcode = ?", barcode);
    }

    public List<BookCopy> findByBook(long bookId) {
        return queryList(BASE + " WHERE c.book_id = ? ORDER BY c.barcode", bookId);
    }

    public Optional<BookCopy> findFirstByBookAndStatus(long bookId, CopyStatus status) {
        return queryOne(BASE + " WHERE c.book_id = ? AND c.status = ? ORDER BY c.id LIMIT 1", bookId, status);
    }

    public long create(long bookId, String barcode, CopyStatus status) {
        return insertAndGetId("INSERT INTO book_copies(book_id, barcode, status) VALUES(?,?,?)",
                bookId, barcode, status);
    }

    public void updateStatus(long id, CopyStatus status) {
        execute("UPDATE book_copies SET status = ? WHERE id = ?", status, id);
    }

    public void delete(long id) {
        execute("DELETE FROM book_copies WHERE id = ?", id);
    }

    public boolean barcodeTaken(String barcode) {
        return scalar("SELECT COUNT(*) FROM book_copies WHERE barcode = ?", barcode) > 0;
    }

    public long count() {
        return scalar("SELECT COUNT(*) FROM book_copies");
    }

    public boolean hasLoanHistory(long copyId) {
        return scalar("SELECT COUNT(*) FROM loans WHERE copy_id = ?", copyId) > 0;
    }
}
