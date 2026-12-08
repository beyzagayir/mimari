package com.kutuphane.dao;

import com.kutuphane.model.Book;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BookDao extends AbstractDao<Book> {

    private static final String BASE =
            "SELECT b.*, "
                    + "(SELECT COUNT(*) FROM book_copies c WHERE c.book_id = b.id) AS total, "
                    + "(SELECT COUNT(*) FROM book_copies c WHERE c.book_id = b.id AND c.status = 'ON_LOAN') AS on_loan, "
                    + "(SELECT COUNT(*) FROM book_copies c WHERE c.book_id = b.id AND c.status = 'AVAILABLE') AS available "
                    + "FROM books b";

    @Override
    protected Book map(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getLong("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setPublisher(rs.getString("publisher"));
        b.setPublishYear(rs.getInt("publish_year"));
        b.setCategory(rs.getString("category"));
        b.setIsbn(rs.getString("isbn"));
        b.setDescription(rs.getString("description"));
        b.setShelf(rs.getString("shelf"));
        b.setTotalCopies(rs.getInt("total"));
        b.setOnLoanCopies(rs.getInt("on_loan"));
        b.setAvailableCopies(rs.getInt("available"));
        return b;
    }

    public List<Book> findAll() {
        return queryList(BASE + " ORDER BY b.title");
    }

    public Optional<Book> findById(long id) {
        return queryOne(BASE + " WHERE b.id = ?", id);
    }

    public long create(Book b) {
        return insertAndGetId("INSERT INTO books(title, author, publisher, publish_year, category, isbn, description, shelf) "
                        + "VALUES(?,?,?,?,?,?,?,?)",
                b.getTitle(), b.getAuthor(), b.getPublisher(), b.getPublishYear() == 0 ? null : b.getPublishYear(),
                b.getCategory(), b.getIsbn(), b.getDescription(), b.getShelf());
    }

    public void update(Book b) {
        execute("UPDATE books SET title=?, author=?, publisher=?, publish_year=?, category=?, isbn=?, "
                        + "description=?, shelf=? WHERE id=?",
                b.getTitle(), b.getAuthor(), b.getPublisher(), b.getPublishYear() == 0 ? null : b.getPublishYear(),
                b.getCategory(), b.getIsbn(), b.getDescription(), b.getShelf(), b.getId());
    }

    public void delete(long id) {
        execute("DELETE FROM books WHERE id=?", id);
    }

    public boolean isbnTaken(String isbn, long excludeId) {
        return scalar("SELECT COUNT(*) FROM books WHERE isbn = ? AND id <> ?", isbn, excludeId) > 0;
    }

    public boolean hasLoanHistory(long bookId) {
        return scalar("SELECT COUNT(*) FROM loans l JOIN book_copies c ON c.id = l.copy_id WHERE c.book_id = ?",
                bookId) > 0;
    }
}
