package com.kutuphane.observer;

public class LibraryEvent {
    private final EventType type;
    private final String message;
    private final long bookId;

    public LibraryEvent(EventType type, String message, long bookId) {
        this.type = type;
        this.message = message;
        this.bookId = bookId;
    }

    public EventType getType() { return type; }
    public String getMessage() { return message; }
    public long getBookId() { return bookId; }
}
