-- Kutuphane Yonetim Sistemi - Veritabani semasi (SQLite)
CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    user_no       TEXT    NOT NULL UNIQUE,
    username      TEXT    NOT NULL UNIQUE,
    email         TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL,
    full_name     TEXT    NOT NULL,
    phone         TEXT,
    role          TEXT    NOT NULL CHECK (role IN ('MEMBER','STAFF')),
    active        INTEGER NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS books (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    title        TEXT NOT NULL,
    author       TEXT NOT NULL,
    publisher    TEXT,
    publish_year INTEGER,
    category     TEXT,
    isbn         TEXT NOT NULL UNIQUE,
    description  TEXT,
    shelf        TEXT
);

CREATE TABLE IF NOT EXISTS book_copies (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    book_id INTEGER NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    barcode TEXT    NOT NULL UNIQUE,
    status  TEXT    NOT NULL DEFAULT 'AVAILABLE'
            CHECK (status IN ('AVAILABLE','ON_LOAN','RESERVED','LOST','DAMAGED'))
);

CREATE TABLE IF NOT EXISTS loans (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    copy_id     INTEGER NOT NULL REFERENCES book_copies(id),
    member_id   INTEGER NOT NULL REFERENCES users(id),
    loan_date   TEXT    NOT NULL,
    due_date    TEXT    NOT NULL,
    return_date TEXT,
    fine        REAL    NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS reservations (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    book_id    INTEGER NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    member_id  INTEGER NOT NULL REFERENCES users(id),
    copy_id    INTEGER REFERENCES book_copies(id) ON DELETE SET NULL,
    status     TEXT    NOT NULL DEFAULT 'WAITING'
               CHECK (status IN ('WAITING','READY','FULFILLED','CANCELLED')),
    created_at TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS settings (
    key   TEXT PRIMARY KEY,
    value TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS audit_log (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    event_type TEXT NOT NULL,
    message    TEXT NOT NULL,
    created_at TEXT NOT NULL
);
