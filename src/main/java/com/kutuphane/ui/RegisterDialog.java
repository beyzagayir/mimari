package com.kutuphane.ui;

import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;

import javax.swing.*;
import java.awt.*;

/** Giriş ekranından açılan yeni üye kayıt (Üye Ol) penceresi. */
public class RegisterDialog extends JDialog {
    private final LibraryService service = LibraryService.getInstance();
    private final JTextField nameF = new JTextField(22);
    private final JTextField usernameF = new JTextField(22);
    private final JTextField emailF = new JTextField(22);
    private final JTextField phoneF = new JTextField(22);
    private final JPasswordField passF = new JPasswordField(22);
    private final JPasswordField pass2F = new JPasswordField(22);
    private String registeredUsername = null;

    public RegisterDialog(Window owner) {
        super(owner, "Üye Ol", ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));
        Ui.addField(form, 0, 0, "Ad Soyad *:", nameF);
        Ui.addField(form, 1, 0, "Kullanıcı Adı *:", usernameF);
        Ui.addField(form, 2, 0, "E-posta *:", emailF);
        Ui.addField(form, 3, 0, "Telefon:", phoneF);
        Ui.addField(form, 4, 0, "Şifre * (en az 4 karakter):", passF);
        Ui.addField(form, 5, 0, "Şifre Tekrar *:", pass2F);

        JButton register = Ui.button("Kayıt Ol", this::register);
        JButton cancel = new JButton("Vazgeç");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(register);
        buttons.add(cancel);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(register);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void register() {
        String pw = new String(passF.getPassword());
        if (!pw.equals(new String(pass2F.getPassword()))) {
            throw new BusinessException("Şifreler birbiriyle eşleşmiyor.");
        }
        User m = service.newMemberTemplate();
        m.setFullName(nameF.getText());
        m.setUsername(usernameF.getText());
        m.setEmail(emailF.getText());
        m.setPhone(phoneF.getText());
        m.setActive(true);
        User saved = service.saveMember(m, pw);
        registeredUsername = saved.getUsername();
        Ui.info(this, "Kaydınız oluşturuldu. Üye numaranız: " + saved.getUserNo()
                + "\nKullanıcı adınız ve şifrenizle giriş yapabilirsiniz.");
        dispose();
    }

    /** Kayıt başarılıysa kullanıcı adını, aksi halde null döndürür. */
    public String getRegisteredUsername() {
        return registeredUsername;
    }
}
