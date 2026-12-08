package com.kutuphane.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

public class SettingsDao extends AbstractDao<String[]> {

    @Override
    protected String[] map(ResultSet rs) throws SQLException {
        return new String[]{rs.getString("key"), rs.getString("value")};
    }

    public String get(String key, String defaultValue) {
        return queryOne("SELECT key, value FROM settings WHERE key = ?", key)
                .map(a -> a[1]).orElse(defaultValue);
    }

    public void set(String key, String value) {
        execute("INSERT OR REPLACE INTO settings(key, value) VALUES(?, ?)", key, value);
    }

    public void setIfAbsent(String key, String value) {
        execute("INSERT OR IGNORE INTO settings(key, value) VALUES(?, ?)", key, value);
    }
}
