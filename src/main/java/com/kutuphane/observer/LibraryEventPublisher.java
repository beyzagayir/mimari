package com.kutuphane.observer;

import java.util.ArrayList;
import java.util.List;

/** OBSERVER deseni: Konu (Subject). Olay oluştuğunda kayıtlı tüm gözlemcileri bilgilendirir. */
public class LibraryEventPublisher {
    private final List<LibraryObserver> observers = new ArrayList<>();

    public void subscribe(LibraryObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(LibraryObserver observer) {
        observers.remove(observer);
    }

    public void publish(LibraryEvent event) {
        for (LibraryObserver o : new ArrayList<>(observers)) {
            o.update(event);
        }
    }
}
