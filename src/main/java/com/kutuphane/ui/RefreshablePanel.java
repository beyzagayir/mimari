package com.kutuphane.ui;

import javax.swing.*;
import java.awt.*;

/** Sekme seçildiğinde verilerini yeniden yükleyebilen panel. */
public abstract class RefreshablePanel extends JPanel {
    protected RefreshablePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public abstract void refresh();
}
