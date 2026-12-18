package com.lapangin.view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Two-column form: labels on the left, fields on the right, error text under a field.
 */
public class FormPanel extends JPanel {
    private static final int JARAK_LABEL = 12;

    private final List<JLabel> labelBaris = new ArrayList<>();
    private int baris;

    public FormPanel() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
    }

    /** Adds a component that spans both columns. */
    public void tambahPenuh(JComponent komponen, int jarakAtas) {
        GridBagConstraints c = posisi(0, jarakAtas);
        c.gridwidth = 2;
        add(komponen, c);
        baris++;
    }

    public void tambahBaris(String label, JComponent field) {
        JLabel judul = new JLabel(label);
        labelBaris.add(judul);
        GridBagConstraints kiri = posisi(0, 10);
        kiri.insets.right = JARAK_LABEL;
        add(judul, kiri);
        add(field, posisi(1, 10));
        baris++;
    }

    /** Current width of the label column, so a row spanning both columns can line its field up with the others. */
    public int getLebarKolomLabel() {
        int terlebar = 0;
        for (JLabel judul : labelBaris) {
            terlebar = Math.max(terlebar, judul.getPreferredSize().width);
        }
        return terlebar + JARAK_LABEL;
    }

    /** Adds an error label under the field on the previous row. */
    public void tambahError(JLabel error) {
        error.putClientProperty("FlatLaf.styleClass", "small");
        error.setForeground(Tema.ERROR_TEKS);
        add(error, posisi(1, 2));
        baris++;
    }

    private GridBagConstraints posisi(int kolom, int jarakAtas) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = kolom;
        c.gridy = baris;
        c.weightx = kolom == 1 ? 1 : 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(jarakAtas, 0, 0, 0);
        return c;
    }
}