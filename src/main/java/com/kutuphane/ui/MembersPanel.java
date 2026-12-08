package com.kutuphane.ui;

import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Personel: üye kayıt, listeleme, arama, güncelleme, silme ve detay. */
public class MembersPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final JTextField queryField = new JTextField(24);
    private final DefaultTableModel model = Ui.model("Üye No", "Ad Soyad", "Kullanıcı Adı", "E-posta", "Telefon", "Durum");
    private final JTable table = Ui.table(model);
    private List<User> members = new ArrayList<>();
    private User current = null;

    private final JTextField noF = new JTextField(20);
    private final JTextField nameF = new JTextField(20);
    private final JTextField usernameF = new JTextField(20);
    private final JTextField emailF = new JTextField(20);
    private final JTextField phoneF = new JTextField(20);
    private final JPasswordField passF = new JPasswordField(20);
    private final JCheckBox activeChk = new JCheckBox("Aktif", true);

    public MembersPanel() {
        queryField.addActionListener(e -> Ui.run(this, this::refresh));
        add(Ui.flow(new JLabel("Ad, soyad veya üye numarası ile ara:"), queryField,
                Ui.button("Ara", this::refresh),
                Ui.button("Temizle", () -> {
                    queryField.setText("");
                    refresh();
                })), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        noF.setEditable(false);
        noF.setText("(otomatik verilir)");
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Üye Bilgileri"));
        Ui.addField(form, 0, 0, "Üye No:", noF);
        Ui.addField(form, 0, 1, "Ad Soyad *:", nameF);
        Ui.addField(form, 1, 0, "Kullanıcı Adı *:", usernameF);
        Ui.addField(form, 1, 1, "E-posta *:", emailF);
        Ui.addField(form, 2, 0, "Telefon:", phoneF);
        Ui.addField(form, 2, 1, "Şifre (yeni üyede zorunlu; boşsa değişmez):", passF);
        Ui.addField(form, 3, 0, "Durum:", activeChk);

        JPanel buttons = Ui.flow(
                Ui.button("Yeni / Temizle", this::clearForm),
                Ui.button("Kaydet (Ekle / Güncelle)", this::save),
                Ui.button("Seçili Üyeyi Sil", this::delete),
                Ui.button("Üye Detayı (Ödünç / Ceza)", this::detail));
        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = Ui.selectedRow(table);
                if (row >= 0 && row < members.size()) {
                    fill(members.get(row));
                }
            }
        });
    }

    @Override
    public void refresh() {
        members = service.searchMembers(queryField.getText());
        model.setRowCount(0);
        for (User u : members) {
            model.addRow(new Object[]{u.getUserNo(), u.getFullName(), u.getUsername(), u.getEmail(),
                    u.getPhone() == null ? "" : u.getPhone(), u.isActive() ? "Aktif" : "Pasif"});
        }
    }

    private void fill(User u) {
        current = u;
        noF.setText(u.getUserNo());
        nameF.setText(u.getFullName());
        usernameF.setText(u.getUsername());
        emailF.setText(u.getEmail());
        phoneF.setText(u.getPhone() == null ? "" : u.getPhone());
        passF.setText("");
        activeChk.setSelected(u.isActive());
    }

    private void clearForm() {
        current = null;
        table.clearSelection();
        noF.setText("(otomatik verilir)");
        nameF.setText("");
        usernameF.setText("");
        emailF.setText("");
        phoneF.setText("");
        passF.setText("");
        activeChk.setSelected(true);
    }

    private void save() {
        User m = service.newMemberTemplate();
        if (current != null) {
            m.setId(current.getId());
            m.setUserNo(current.getUserNo());
        }
        m.setFullName(nameF.getText());
        m.setUsername(usernameF.getText());
        m.setEmail(emailF.getText());
        m.setPhone(phoneF.getText());
        m.setActive(activeChk.isSelected());
        boolean isNew = current == null;
        User saved = service.saveMember(m, new String(passF.getPassword()));
        Ui.info(this, isNew ? "Üye kaydedildi. Üye numarası: " + saved.getUserNo() : "Üye bilgileri güncellendi.");
        clearForm();
        refresh();
    }

    private void delete() {
        int row = Ui.requireSelection(table, "Lütfen silinecek üyeyi listeden seçin.");
        User u = members.get(row);
        if (!Ui.confirm(this, u.getFullName() + " adlı üye silinsin mi?")) {
            return;
        }
        service.deleteMember(u.getId());
        Ui.info(this, "Üye silindi.");
        clearForm();
        refresh();
    }

    private void detail() {
        int row = Ui.requireSelection(table, "Lütfen listeden bir üye seçin.");
        new MemberDetailDialog(SwingUtilities.getWindowAncestor(this), members.get(row)).setVisible(true);
    }
}
