package com.kutuphane.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AuditDao extends AbstractDao<String[]> {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    @Override
    protected String[] map(ResultSet rs) throws SQLException {
        return new String[]{rs.getString("created_at"), rs.getString("event_type"), rs.getString("message")};
    }

    public void log(String eventType, String message) {
        execute("INSERT INTO audit_log(event_type, message, created_at) VALUES(?,?,?)",
                eventType, message, LocalDateTime.now().format(FMT));
    }

    public List<String[]> recent(int limit) {
        return queryList("SELECT * FROM audit_log ORDER BY id DESC LIMIT ?", limit);
    }
}
