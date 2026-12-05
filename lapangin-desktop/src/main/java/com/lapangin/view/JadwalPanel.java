package com.lapangin.view;

import com.lapangin.model.Penyewa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class JadwalPanel extends JPanel {

    private final Penyewa penyewa;

    private final JComboBox<LocalDate> cmbTanggal = new JComboBox<>();

    private final JLabel lblInfo = new JLabel(
        "Pilih tanggal untuk melihat jadwal lapangan."
    );

    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"Jam", "Ketersediaan"},
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    private final JButton btnMuatUlang = new JButton("Muat Ulang");

    private static final DateTimeFormatter FORMAT_JAM =
        DateTimeFormatter.ofPattern("HH.mm");

    public JadwalPanel(Penyewa penyewa) {
        super(new BorderLayout(10, 10));

        this.penyewa = penyewa;

        // Bagian atas: pilihan tanggal dan tombol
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

        // Bagian tengah: tabel jam
        for (int jam = 8; jam <= 22; jam++) {
            model.addRow(new Object[]{
                String.format("%02d.00", jam),
                "Menunggu data lapangan"
            });
        }

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lblInfo, BorderLayout.SOUTH);

        btnMuatUlang.addActionListener(e -> {
            lblInfo.setText(
                "Data jadwal akan dimuat setelah integrasi API selesai."
            );
        });
    }
}
