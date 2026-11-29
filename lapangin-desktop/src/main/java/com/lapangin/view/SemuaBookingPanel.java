package com.lapangin.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class SemuaBookingPanel extends JPanel {

    private final JComboBox<LocalDate> cmbTanggal = new JComboBox<>();

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{
            "ID", "Penyewa", "Lapangan",
            "Tanggal", "Jam", "Total", "Status"
        },
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    private final JButton btnMuatUlang = new JButton("Muat Ulang");
    private final JButton btnBatalkan = new JButton("Batalkan");

    public SemuaBookingPanel() {
        super(new BorderLayout(10, 10));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));

        atas.add(new JLabel("Tanggal:"));

        LocalDate hariIni = LocalDate.now();

        for (int i = 0; i <= 7; i++) {
            cmbTanggal.addItem(hariIni.plusDays(i));
        }

        cmbTanggal.setRenderer((list, value, index, selected, focus) -> {
            JLabel label = new JLabel();

            if (value != null) {
                label.setText(value.format(
                    DateTimeFormatter.ofPattern("dd-MM-yyyy")
                ));
            }

            return label;
        });

        atas.add(cmbTanggal);
        atas.add(btnMuatUlang);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnBatalkan);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnBatalkan.setEnabled(false);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        btnMuatUlang.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "Data booking akan dimuat setelah integrasi API selesai."
            );
        });

        btnBatalkan.addActionListener(e -> batalkan());
    }

    private void perbaruiTombol() {
        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            btnBatalkan.setEnabled(false);
            return;
        }

        String status = model.getValueAt(baris, 6).toString();

        btnBatalkan.setEnabled(
            "MENUNGGU_BAYAR".equals(status)
        );
    }

    private void batalkan() {
        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin membatalkan booking ini?",
            "Konfirmasi Pembatalan",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(
                this,
                "Integrasi pembatalan booking akan dilakukan setelah service selesai."
            );
        }
    }
}
