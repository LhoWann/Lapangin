
package com.lapangin.view;

import com.lapangin.model.Penyewa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class RiwayatPanel extends JPanel {

    private final Penyewa penyewa;

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Tanggal", "Lapangan", "Jam", "Total", "Status", "ID"},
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
    private final JButton btnBayar = new JButton("Bayar");

    public RiwayatPanel(Penyewa penyewa) {
        super(new BorderLayout(10, 10));
        this.penyewa = penyewa;

        tabel.removeColumn(tabel.getColumnModel().getColumn(5));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        atas.add(btnMuatUlang);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(btnBatalkan);
        bawah.add(btnBayar);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnBatalkan.addActionListener(e -> batalkan());
        btnMuatUlang.addActionListener(e -> muatUlang());

        btnBayar.setEnabled(false);
        btnBayar.setToolTipText("Menunggu integrasi pembayaran dari Auliya");

        btnBatalkan.setEnabled(false);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });
    }

    private void perbaruiTombol() {
        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            btnBatalkan.setEnabled(false);
            return;
        }

        Object status = model.getValueAt(baris, 4);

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
            "Apakah kamu yakin ingin membatalkan booking ini?",
            "Konfirmasi Pembatalan",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(
                this,
                "Integrasi BookingService.batalkan() akan dilakukan setelah service selesai."
            );
        }
    }

    private void muatUlang() {
        JOptionPane.showMessageDialog(
            this,
            "Integrasi BookingService.muatRiwayat() akan dilakukan setelah service selesai."
        );
    }
}
