package com.kutuphane.dao;

import com.kutuphane.factory.UserFactory;
import com.kutuphane.model.Role;
import com.kutuphane.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDao extends AbstractDao<User> {

    @Override
    protected User map(ResultSet rs) throws SQLException {
        User u = UserFactory.create(Role.valueOf(rs.getString("role"))); // FACTORY kullanımı
        u.setId(rs.getLong("id"));
        u.setUserNo(rs.getString("user_no"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setActive(rs.getInt("active") == 1);
        return u;
    }

    public Optional<User> findById(long id) {
        return queryOne("SELECT * FROM users WHERE id = ?", id);
    }

    public Optional<User> findByLogin(String text) {
        return queryOne("SELECT * FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) "
                + "OR LOWER(user_no) = LOWER(?)", text, text, text);
    }

    public List<User> findByRole(Role role) {
        return queryList("SELECT * FROM users WHERE role = ? ORDER BY full_name", role);
    }

    public long create(User u) {
        return insertAndGetId("INSERT INTO users(user_no, username, email, password_hash, full_name, phone, role, active) "
                        + "VALUES(?,?,?,?,?,?,?,?)",
                u.getUserNo(), u.getUsername(), u.getEmail(), u.getPasswordHash(), u.getFullName(),
                u.getPhone(), u.getRole(), u.isActive());
    }

    public void update(User u) {
        execute("UPDATE users SET username=?, email=?, full_name=?, phone=?, active=? WHERE id=?",
                u.getUsername(), u.getEmail(), u.getFullName(), u.getPhone(), u.isActive(), u.getId());
    }

    public void updateContact(long id, String email, String phone) {
        execute("UPDATE users SET email=?, phone=? WHERE id=?", email, phone, id);
    }

    public void updatePassword(long id, String hash) {
        execute("UPDATE users SET password_hash=? WHERE id=?", hash, id);
    }

    public void delete(long id) {
        execute("DELETE FROM users WHERE id=?", id);
    }

    public long count() {
        return scalar("SELECT COUNT(*) FROM users");
    }

    /** column: user_no, username veya email olmalıdır. */
    public boolean isTaken(String column, String value, long excludeId) {
        if (!column.equals("user_no") && !column.equals("username") && !column.equals("email")) {
            throw new IllegalArgumentException("Geçersiz sütun: " + column);
        }
        return scalar("SELECT COUNT(*) FROM users WHERE LOWER(" + column + ") = LOWER(?) AND id <> ?",
                value, excludeId) > 0;
    }
}
