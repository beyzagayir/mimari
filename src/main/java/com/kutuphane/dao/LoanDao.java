package com.kutuphane.dao;

import com.kutuphane.model.Loan;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LoanDao extends AbstractDao<Loan> {

    private static final String BASE =
            "SELECT l.*, c.book_id AS book_id, b.title AS title, c.barcode AS barcode, "
                    + "u.full_name AS full_name, u.user_no AS user_no "
                    + "FROM loans l "
                    + "JOIN book_copies c ON c.id = l.copy_id "
                    + "JOIN books b ON b.id = c.book_id "
                    + "JOIN users u ON u.id = l.member_id";
    private static final String ORDER = " ORDER BY l.loan_date DESC, l.id DESC";

    @Override
    protected Loan map(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getLong("id"));
        l.setCopyId(rs.getLong("copy_id"));
        l.setBookId(rs.getLong("book_id"));
        l.setMemberId(rs.getLong("member_id"));
        l.setLoanDate(LocalDate.parse(rs.getString("loan_date")));
        l.setDueDate(LocalDate.parse(rs.getString("due_date")));
        String ret = rs.getString("return_date");
        l.setReturnDate(ret == null ? null : LocalDate.parse(ret));
        l.setFine(rs.getDouble("fine"));
        l.setBookTitle(rs.getString("title"));
        l.setBarcode(rs.getString("barcode"));
        l.setMemberName(rs.getString("full_name"));
        l.setMemberNo(rs.getString("user_no"));
        return l;
    }

    public List<Loan> findAll() {
        return queryList(BASE + ORDER);
    }

    public List<Loan> findActive() {
        return queryList(BASE + " WHERE l.return_date IS NULL" + ORDER);
    }

    public List<Loan> findByMember(long memberId) {
        return queryList(BASE + " WHERE l.member_id = ?" + ORDER, memberId);
    }

    public List<Loan> findActiveByMember(long memberId) {
        return queryList(BASE + " WHERE l.member_id = ? AND l.return_date IS NULL" + ORDER, memberId);
    }

    public Optional<Loan> findById(long id) {
        return queryOne(BASE + " WHERE l.id = ?", id);
    }

    public long create(long copyId, long memberId, LocalDate loanDate, LocalDate dueDate) {
        return insertAndGetId("INSERT INTO loans(copy_id, member_id, loan_date, due_date, fine) VALUES(?,?,?,?,0)",
                copyId, memberId, loanDate, dueDate);
    }

    public void close(long id, LocalDate returnDate, double fine) {
        execute("UPDATE loans SET return_date = ?, fine = ? WHERE id = ?", returnDate, fine, id);
    }

    public boolean hasActiveLoanOfBook(long memberId, long bookId) {
        return scalar("SELECT COUNT(*) FROM loans l JOIN book_copies c ON c.id = l.copy_id "
                + "WHERE l.member_id = ? AND c.book_id = ? AND l.return_date IS NULL", memberId, bookId) > 0;
    }

    public long countActiveByMember(long memberId) {
        return scalar("SELECT COUNT(*) FROM loans WHERE member_id = ? AND return_date IS NULL", memberId);
    }

    public boolean hasOverdue(long memberId, LocalDate today) {
        return scalar("SELECT COUNT(*) FROM loans WHERE member_id = ? AND return_date IS NULL AND due_date < ?",
                memberId, today) > 0;
    }

    public boolean hasHistoryForMember(long memberId) {
        return scalar("SELECT COUNT(*) FROM loans WHERE member_id = ?", memberId) > 0;
    }
}
