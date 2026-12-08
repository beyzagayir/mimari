package com.kutuphane.ui;

import com.kutuphane.model.User;
import com.kutuphane.service.Session;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/** Giriş yapan kullanıcının rolüne uygun sekmeleri gösteren ana pencere. */
public class MainFrame extends JFrame {

    public MainFrame(User user, Map<String, RefreshablePanel> tabs) {
        super("Kütüphane Yönetim Sistemi - " + user.getDisplayTitle() + " Paneli");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        JLabel welcome = new JLabel("Hoş geldiniz, " + user.getFullName() + "  (" + user.getRole().getLabel()
                + " - " + user.getUserNo() + ")");
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 14f));
        JButton logout = new JButton("Çıkış Yap");
        logout.addActionListener(e -> {
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(welcome, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        JTabbedPane pane = new JTabbedPane();
        for (Map.Entry<String, RefreshablePanel> e : tabs.entrySet()) {
            pane.addTab(e.getKey(), e.getValue());
        }
        for (RefreshablePanel p : tabs.values()) {
            Ui.run(this, p::refresh);
        }
        pane.addChangeListener(e -> {
            Component c = pane.getSelectedComponent();
            if (c instanceof RefreshablePanel) {
                Ui.run(this, ((RefreshablePanel) c)::refresh);
            }
        });

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(pane, BorderLayout.CENTER);
    }
}
