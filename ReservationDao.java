package com.kutuphane.dao;

import com.kutuphane.model.Reservation;
import com.kutuphane.model.ReservationStatus;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ReservationDao extends AbstractDao<Reservation> {

    private static final String BASE =
            "SELECT r.*, b.title AS title, u.full_name AS full_name, c.barcode AS barcode "
                    + "FROM reservations r "
                    + "JOIN books b ON b.id = r.book_id "
                    + "JOIN users u ON u.id = r.member_id "
                    + "LEFT JOIN book_copies c ON c.id = r.copy_id";

    @Override
    protected Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getLong("id"));
        r.setBookId(rs.getLong("book_id"));
        r.setMemberId(rs.getLong("member_id"));
        long copy = rs.getLong("copy_id");
        r.setCopyId(rs.wasNull() ? null : copy);
        r.setStatus(ReservationStatus.valueOf(rs.getString("status")));
        r.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        r.setBookTitle(rs.getString("title"));
        r.setMemberName(rs.getString("full_name"));
        r.setBarcode(rs.getString("barcode"));
        return r;
    }

    public List<Reservation> findAll() {
        return queryList(BASE + " ORDER BY CASE r.status WHEN 'READY' THEN 0 WHEN 'WAITING' THEN 1 ELSE 2 END, "
                + "r.created_at, r.id");
    }

    public List<Reservation> findByMember(long memberId) {
        return queryList(BASE + " WHERE r.member_id = ? ORDER BY r.created_at DESC, r.id DESC", memberId);
    }

    public Optional<Reservation> findById(long id) {
        return queryOne(BASE + " WHERE r.id = ?", id);
    }

    public List<Reservation> findWaitingByBook(long bookId) {
        return queryList(BASE + " WHERE r.book_id = ? AND r.status = 'WAITING' ORDER BY r.created_at, r.id", bookId);
    }

    public Optional<Reservation> findActiveByBookAndMember(long bookId, long memberId) {
        return queryOne(BASE + " WHERE r.book_id = ? AND r.member_id = ? AND r.status IN ('WAITING','READY')",
                bookId, memberId);
    }

    public Optional<Reservation> findReadyByCopy(long copyId) {
        return queryOne(BASE + " WHERE r.copy_id = ? AND r.status = 'READY'", copyId);
    }

    public long create(long bookId, long memberId) {
        return insertAndGetId("INSERT INTO reservations(book_id, member_id, status, created_at) VALUES(?,?,?,?)",
                bookId, memberId, ReservationStatus.WAITING, LocalDateTime.now().withNano(0));
    }

    public void updateStatus(long id, ReservationStatus status, Long copyId) {
        execute("UPDATE reservations SET status = ?, copy_id = ? WHERE id = ?", status, copyId, id);
    }

    public boolean hasHistoryForMember(long memberId) {
        return scalar("SELECT COUNT(*) FROM reservations WHERE member_id = ?", memberId) > 0;
    }
}
