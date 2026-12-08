package com.kutuphane.ui;

import com.kutuphane.exception.BusinessException;
import com.kutuphane.model.AppSettings;
import com.kutuphane.service.LibraryService;
import com.kutuphane.strategy.FineStrategies;

import javax.swing.*;
import java.awt.*;

/** Personel: ödünç süresi, limit ve ceza kuralları ayarları. */
public class SettingsPanel extends RefreshablePanel {
    private final LibraryService service = LibraryService.getInstance();
    private final JTextField maxLoansF = new JTextField(10);
    private final JTextField loanDaysF = new JTextField(10);
    private final JTextField dailyFineF = new JTextField(10);
    private final JTextField maxFineF = new JTextField(10);
    private final JComboBox<String> policyBox = new JComboBox<>(new String[]{
            "Standart (gün sayısı × günlük ceza)", "Üst sınırlı (en fazla 'Maks. ceza' kadar)"});

    public SettingsPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Kütüphane Kuralları"));
        Ui.addField(form, 0, 0, "Maksimum ödünç kitap sayısı:", maxLoansF);
        Ui.addField(form, 1, 0, "Ödünç süresi (gün):", loanDaysF);
        Ui.addField(form, 2, 0, "Günlük gecikme cezası (TL):", dailyFineF);
        Ui.addField(form, 3, 0, "Ceza hesaplama yöntemi:", policyBox);
        Ui.addField(form, 4, 0, "Maksimum ceza (TL, üst sınırlı yöntem için):", maxFineF);
        JPanel box = new JPanel(new BorderLayout());
        box.add(form, BorderLayout.CENTER);
        box.add(Ui.flow(Ui.button("Ayarları Kaydet", this::save)), BorderLayout.SOUTH);
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.add(box);
        add(wrapper, BorderLayout.NORTH);
    }

    @Override
    public void refresh() {
        AppSettings s = service.getSettings();
        maxLoansF.setText(String.valueOf(s.getMaxLoans()));
        loanDaysF.setText(String.valueOf(s.getLoanDays()));
        dailyFineF.setText(String.valueOf(s.getDailyFine()));
        maxFineF.setText(String.valueOf(s.getMaxFine()));
        policyBox.setSelectedIndex(FineStrategies.CAPPED.equals(s.getFinePolicy()) ? 1 : 0);
    }

    private void save() {
        try {
            int maxLoans = Integer.parseInt(maxLoansF.getText().trim());
            int loanDays = Integer.parseInt(loanDaysF.getText().trim());
            double daily = Double.parseDouble(dailyFineF.getText().trim().replace(',', '.'));
            double maxFine = Double.parseDouble(maxFineF.getText().trim().replace(',', '.'));
            String policy = policyBox.getSelectedIndex() == 1 ? FineStrategies.CAPPED : FineStrategies.STANDARD;
            service.saveSettings(maxLoans, loanDays, daily, policy, maxFine);
            Ui.info(this, "Ayarlar kaydedildi.");
            refresh();
        } catch (NumberFormatException ex) {
            throw new BusinessException("Lütfen tüm alanlara geçerli sayısal değerler girin.");
        }
    }
}
