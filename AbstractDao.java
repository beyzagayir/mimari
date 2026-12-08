package com.kutuphane.dao;

import com.kutuphane.db.DatabaseManager;
import com.kutuphane.exception.DataAccessException;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ABSTRACT CLASS 2 (DAO deseni): Tüm veri erişim sınıflarının ortak JDBC davranışını
 * (sorgu, güncelleme, parametre bağlama, hata sarmalama) tek yerde toplar.
 * Alt sınıflar yalnızca satır → nesne dönüşümünü ({@link #map}) ve kendi SQL'lerini yazar.
 */
public abstract class AbstractDao<T> {

    protected final DatabaseManager db = DatabaseManager.getInstance();

    /** Sorgu sonucundaki geçerli satırı nesneye dönüştürür. */
    protected abstract T map(ResultSet rs) throws SQLException;

    protected List<T> queryList(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params); ResultSet rs = ps.executeQuery()) {
            List<T> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    protected Optional<T> queryOne(String sql, Object... params) {
        List<T> list = queryList(sql, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    protected int execute(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params)) {
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    protected long insertAndGetId(String sql, Object... params) {
        execute(sql, params);
        try (Statement st = db.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    protected long scalar(String sql, Object... params) {
        try (PreparedStatement ps = prepare(sql, params); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    private PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement ps = db.getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            bind(ps, i + 1, params[i]);
        }
        return ps;
    }

    private void bind(PreparedStatement ps, int index, Object value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.NULL);
        } else if (value instanceof Enum) {
            ps.setString(index, ((Enum<?>) value).name());
        } else if (value instanceof Boolean) {
            ps.setInt(index, ((Boolean) value) ? 1 : 0);
        } else if (value instanceof LocalDate || value instanceof LocalDateTime) {
            ps.setString(index, value.toString());
        } else {
            ps.setObject(index, value);
        }
    }
}
