package com.lapangin.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JLabel;
import javax.swing.JTextField;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Rows that span both columns (the court form's type-specific row) must line up with the label column.
 */
class FormPanelTest {

    private static final int JARAK_LABEL = 12;

    @BeforeAll
    static void pasangTema() {
        Tema.pasang();
    }

    @Test
    void lebarKolomLabelMengikutiLabelTerlebarDitambahJarak() {
        FormPanel form = new FormPanel();
        form.tambahBaris("Nama", new JTextField());
        form.tambahBaris("Harga/Jam (Rp)", new JTextField());
        int terlebar = new JLabel("Harga/Jam (Rp)").getPreferredSize().width;
        assertEquals(terlebar + JARAK_LABEL, form.getLebarKolomLabel());
        assertTrue(form.getLebarKolomLabel() > new JLabel("Nama").getPreferredSize().width + JARAK_LABEL);
    }

    @Test
    void formTanpaBarisHanyaPunyaJarak() {
        assertEquals(JARAK_LABEL, new FormPanel().getLebarKolomLabel());
    }

    @Test
    void barisPenuhDanErrorTidakMengubahLebarKolomLabel() {
        FormPanel form = new FormPanel();
        form.tambahBaris("Nama", new JTextField());
        int sebelum = form.getLebarKolomLabel();
        form.tambahError(new JLabel("Nama wajib diisi, maksimal 100 karakter"));
        form.tambahPenuh(new JLabel("Teks penuh yang jauh lebih panjang daripada label mana pun di form ini"), 8);
        assertEquals(sebelum, form.getLebarKolomLabel());
    }

    @Test
    void kolomFieldDimulaiTepatSetelahKolomLabel() {
        FormPanel form = new FormPanel();
        JTextField field = new JTextField(10);
        form.tambahBaris("Nama", new JTextField(10));
        form.tambahBaris("Harga/Jam (Rp)", field);
        form.setSize(form.getPreferredSize());
        form.doLayout();
        assertEquals(form.getInsets().left + form.getLebarKolomLabel(), field.getX());
    }
}