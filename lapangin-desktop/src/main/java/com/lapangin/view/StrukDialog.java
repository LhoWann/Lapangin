package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Pembayaran;
import com.lapangin.model.Struk;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Shows the receipt of a booking that has just become LUNAS (PRD F4.4).
 */
public class StrukDialog extends JDialog {

    public StrukDialog(Window owner, Booking booking, Pembayaran pembayaran) {
        super(owner, "Struk Pembayaran", ModalityType.APPLICATION_MODAL);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextArea area = new JTextArea(new Struk(booking, pembayaran).getTeks());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, Tema.FONT_ISI));
        area.setBackground(Tema.CARD);
        area.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dispose());
        Tema.utama(btnTutup);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        panelTombol.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDER));
        panelTombol.add(btnTutup);

        add(area, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnTutup);

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}