package com.kutuphane.ui;

import com.kutuphane.model.Reservation;
import com.kutuphane.model.Role;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Üye: kendi rezervasyonları. Personel: tüm rezervasyonlar (+ kopya atama). */
public class ReservationsPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final User user;
    private final boolean staff;
    private final DefaultTableModel model;
    private final JTable table;
    private List<Reservation> items = new ArrayList<>();

    public ReservationsPanel(User user) {
        this.user = user;
        this.staff = user.getRole() == Role.STAFF;
        if (staff) {
            model = Ui.model("Üye", "Kitap", "Rezervasyon Tarihi", "Durum", "Ayrılan Kopya (Barkod)");
        } else {
            model = Ui.model("Kitap", "Rezervasyon Tarihi", "Durum", "Ayrılan Kopya (Barkod)");
        }
        table = Ui.table(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = Ui.flow(Ui.button("Seçili Rezervasyonu İptal Et", this::cancel));
        if (staff) {
            buttons.add(Ui.button("Uygun Kopyayla İlişkilendir", this::assign));
        }
        buttons.add(Ui.button("Yenile", this::refresh));
        add(buttons, BorderLayout.SOUTH);
        if (!staff) {
            JLabel info = new JLabel("Durumu \"Kopya ayrıldı\" olan rezervasyonlarda kitabı kütüphaneden teslim alabilirsiniz.");
            add(info, BorderLayout.NORTH);
        }
    }

    @Override
    public void refresh() {
        items = staff ? service.getReservations() : service.getMemberReservations(user.getId());
        model.setRowCount(0);
        for (Reservation r : items) {
            String barcode = r.getBarcode() == null ? "-" : r.getBarcode();
            if (staff) {
                model.addRow(new Object[]{r.getMemberName(), r.getBookTitle(), Ui.dateTime(r.getCreatedAt()),
                        r.getStatus().getLabel(), barcode});
            } else {
                model.addRow(new Object[]{r.getBookTitle(), Ui.dateTime(r.getCreatedAt()),
                        r.getStatus().getLabel(), barcode});
            }
        }
    }

    private Reservation selected() {
        int row = Ui.requireSelection(table, "Lütfen listeden bir rezervasyon seçin.");
        return items.get(row);
    }

    private void cancel() {
        Reservation r = selected();
        if (!Ui.confirm(this, "\"" + r.getBookTitle() + "\" rezervasyonu iptal edilsin mi?")) {
            return;
        }
        service.cancelReservation(r.getId(), user);
        Ui.info(this, "Rezervasyon iptal edildi.");
        refresh();
    }

    private void assign() {
        Reservation r = selected();
        Reservation updated = service.assignReservation(r.getId());
        Ui.info(this, "Rezervasyon için kopya ayrıldı. Barkod: " + updated.getBarcode());
        refresh();
    }
}
