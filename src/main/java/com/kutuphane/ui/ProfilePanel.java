package com.kutuphane.ui;

import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;
import com.kutuphane.service.Session;

import javax.swing.*;
import java.awt.*;

/** Üye: profil ve iletişim bilgilerini görüntüleme/güncelleme, şifre değiştirme. */
public class ProfilePanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private User user;
    private final JTextField nameField = new JTextField(22);
    private final JTextField noField = new JTextField(22);
    private final JTextField usernameField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JPasswordField oldPw = new JPasswordField(22);
    private final JPasswordField newPw = new JPasswordField(22);

    public ProfilePanel(User user) {
        this.user = user;
        nameField.setEditable(false);
        noField.setEditable(false);
        usernameField.setEditable(false);

        JPanel info = new JPanel(new GridBagLayout());
        info.setBorder(BorderFactory.createTitledBorder("Profil Bilgilerim"));
        Ui.addField(info, 0, 0, "Ad Soyad:", nameField);
        Ui.addField(info, 1, 0, "Üye No:", noField);
        Ui.addField(info, 2, 0, "Kullanıcı Adı:", usernameField);
        Ui.addField(info, 3, 0, "E-posta:", emailField);
        Ui.addField(info, 4, 0, "Telefon:", phoneField);
        JPanel infoBtn = Ui.flow(Ui.button("İletişim Bilgilerini Güncelle", this::saveContact));

        JPanel pw = new JPanel(new GridBagLayout());
        pw.setBorder(BorderFactory.createTitledBorder("Şifre Değiştir"));
        Ui.addField(pw, 0, 0, "Mevcut Şifre:", oldPw);
        Ui.addField(pw, 1, 0, "Yeni Şifre:", newPw);
        JPanel pwBtn = Ui.flow(Ui.button("Şifreyi Değiştir", this::changePassword));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(info);
        box.add(infoBtn);
        box.add(pw);
        box.add(pwBtn);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.add(box);
        add(wrapper, BorderLayout.NORTH);
    }

    @Override
    public void refresh() {
        user = service.getUser(user.getId());
        nameField.setText(user.getFullName());
        noField.setText(user.getUserNo());
        usernameField.setText(user.getUsername());
        emailField.setText(user.getEmail());
        phoneField.setText(user.getPhone() == null ? "" : user.getPhone());
    }

    private void saveContact() {
        user = service.updateProfile(user.getId(), emailField.getText(), phoneField.getText());
        Session.setCurrentUser(user);
        Ui.info(this, "İletişim bilgileriniz güncellendi.");
        refresh();
    }

    private void changePassword() {
        service.changePassword(user.getId(), new String(oldPw.getPassword()), new String(newPw.getPassword()));
        oldPw.setText("");
        newPw.setText("");
        Ui.info(this, "Şifreniz değiştirildi.");
    }
}
