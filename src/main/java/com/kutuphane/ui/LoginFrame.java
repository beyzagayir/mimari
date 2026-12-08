package com.kutuphane.ui;

import com.kutuphane.model.Role;
import com.kutuphane.model.User;
import com.kutuphane.service.LibraryService;
import com.kutuphane.service.Session;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class LoginFrame extends JFrame {
    private final JTextField idField = new JTextField(20);
    private final JPasswordField pwField = new JPasswordField(20);

    public LoginFrame() {
        super("Kütüphane Yönetim Sistemi - Giriş");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Kütüphane Yönetim Sistemi", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 5, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        Ui.addField(form, 0, 0, "Kullanıcı adı / E-posta / No:", idField);
        Ui.addField(form, 1, 0, "Şifre:", pwField);

        JButton loginButton = new JButton("Giriş Yap");
        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);





        JPanel south = new JPanel(new BorderLayout());
        JButton registerButton = new JButton("Üye Ol");
        registerButton.addActionListener(e -> openRegister());
        JPanel btnPanel = new JPanel();
        btnPanel.add(loginButton);
        btnPanel.add(registerButton);
        south.add(btnPanel, BorderLayout.NORTH);


        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        pack();
        setSize(Math.max(getWidth(), 480), getHeight());
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void openRegister() {
        RegisterDialog dialog = new RegisterDialog(this);
        dialog.setVisible(true);
        if (dialog.getRegisteredUsername() != null) {
            idField.setText(dialog.getRegisteredUsername());
            pwField.setText("");
            pwField.requestFocusInWindow();
        }
    }

    private void doLogin() {
        Ui.run(this, () -> {
            User user = LibraryService.getInstance().login(idField.getText(), new String(pwField.getPassword()));
            Session.setCurrentUser(user);
            Map<String, RefreshablePanel> tabs = new LinkedHashMap<>();
            if (user.getRole() == Role.STAFF) {
                tabs.put("Kitaplar", new BooksPanel());
                tabs.put("Kopyalar / Envanter", new CopiesPanel());
                tabs.put("Üyeler", new MembersPanel());
                tabs.put("Ödünç / İade", new LoansPanel());
                tabs.put("Rezervasyonlar", new ReservationsPanel(user));
                tabs.put("Sistem Ayarları", new SettingsPanel());
                tabs.put("Olay Günlüğü", new AuditPanel());
            } else {
                tabs.put("Kitap Ara", new BookSearchPanel(user));
                tabs.put("Ödünç Kitaplarım", new MyLoansPanel(user, true));
                tabs.put("Rezervasyonlarım", new ReservationsPanel(user));
                tabs.put("Geçmiş İşlemlerim", new MyLoansPanel(user, false));
                tabs.put("Profilim", new ProfilePanel(user));
            }
            MainFrame frame = new MainFrame(user, tabs);
            frame.setVisible(true);
            dispose();
        });
    }
}
