package com.kutuphane.observer;

import com.kutuphane.dao.AuditDao;

/** Her olayı veritabanındaki olay günlüğüne (audit_log) yazan gözlemci. */
public class AuditLogObserver implements LibraryObserver {
    private final AuditDao auditDao;

    public AuditLogObserver(AuditDao auditDao) {
        this.auditDao = auditDao;
    }

    @Override
    public void update(LibraryEvent event) {
        auditDao.log(event.getType().name(), event.getMessage());
    }
}
