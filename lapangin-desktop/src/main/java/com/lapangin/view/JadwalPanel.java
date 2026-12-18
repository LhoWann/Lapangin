
package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Lapangan;
import com.lapangin.model.Penyewa;
import com.lapangin.service.ApiClient;
import com.lapangin.service.BookingService;
import com.lapangin.service.LapanganService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class JadwalPanel extends JPanel {

    private final Penyewa penyewa;

    private final BookingService bookingService;
    private final LapanganService lapanganService;

    private final JComboBox<LocalDate> cmbTanggal =
            new JComboBox<>();

    private final JLabel lblInfo = new JLabel(
            "Pilih tanggal untuk melihat jadwal lapangan."
    );

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new Object[]{
                        "Lapangan",
                        "Jam Mulai",
                        "Ketersediaan"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(
                        int row,
                        int column
                ) {
                    return false;
                }
            };

    private final JTable tabel = new JTable(model);

    private final JButton btnMuatUlang =
            new JButton("Muat Ulang");

    private final JButton btnBooking =
            new JButton("Booking Slot Dipilih");

    private final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final List<SlotJadwal> daftarSlot =
            new ArrayList<>();

    public JadwalPanel(Penyewa penyewa) {
        super(new BorderLayout(10, 10));

        this.penyewa = penyewa;

        ApiClient api = new ApiClient();

        this.bookingService = new BookingService(api);
        this.lapanganService = new LapanganService(api);

        // Bagian atas: pilihan tanggal dan tombol
        JPanel atas = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        atas.add(new JLabel("Tanggal:"));

        LocalDate hariIni = LocalDate.now();

        for (int i = 0; i <= 7; i++) {
            cmbTanggal.addItem(hariIni.plusDays(i));
        }

        cmbTanggal.setRenderer(
                (list, value, index, selected, focus) -> {

                    JLabel label = new JLabel();

                    if (value != null) {
                        label.setText(
                                value.format(FORMAT_TANGGAL)
                        );
                    }

                    return label;
                }
        );

        atas.add(cmbTanggal);
        atas.add(btnMuatUlang);

        // Bagian tengah: tabel jadwal
        tabel.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // Bagian bawah: informasi dan tombol booking
        JPanel bawah = new JPanel(
                new BorderLayout(10, 10)
        );

        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(btnBooking, BorderLayout.EAST);

        add(bawah, BorderLayout.SOUTH);

        // Event tombol muat ulang
        btnMuatUlang.addActionListener(
                e -> muatJadwal()
        );

        // Event perubahan tanggal
        cmbTanggal.addActionListener(
                e -> muatJadwal()
        );

        // Event tombol booking
        btnBooking.addActionListener(
                e -> bukaDialogBooking()
        );

        // Double-click pada slot tersedia
        tabel.addMouseListener(
                new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent e
                    ) {
                        if (e.getClickCount() == 2) {
                            bukaDialogBooking();
                        }
                    }
                }
        );

        btnBooking.setEnabled(false);

        // Memuat jadwal pertama kali
        muatJadwal();
    }

    /**
     * Mengambil data lapangan dan booking dari API.
     */
    private void muatJadwal() {

        LocalDate tanggal =
                (LocalDate) cmbTanggal.getSelectedItem();

        if (tanggal == null) {
            return;
        }

        btnMuatUlang.setEnabled(false);
        btnBooking.setEnabled(false);

        lblInfo.setText("Sedang memuat jadwal...");

        model.setRowCount(0);
        daftarSlot.clear();

        SwingWorker<Object[], Void> worker =
                new SwingWorker<>() {

            @Override
            protected Object[] doInBackground()
                    throws Exception {

                List<Lapangan> daftarLapangan =
                        lapanganService.getSemua(false);

                List<Booking> daftarBooking =
                        bookingService.getJadwal(tanggal);

                return new Object[]{
                    daftarLapangan,
                    daftarBooking
                };
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {

                btnMuatUlang.setEnabled(true);

                try {

                    Object[] hasil = get();

                    List<Lapangan> daftarLapangan =
                            (List<Lapangan>) hasil[0];

                    List<Booking> daftarBooking =
                            (List<Booking>) hasil[1];

                    tampilkanJadwal(
                            daftarLapangan,
                            daftarBooking
                    );

                } catch (Exception ex) {

                    Throwable penyebab = ex.getCause();

                    String pesan = penyebab != null
                            ? penyebab.getMessage()
                            : ex.getMessage();

                    lblInfo.setText(
                            "Gagal memuat jadwal."
                    );

                    JOptionPane.showMessageDialog(
                            JadwalPanel.this,
                            pesan,
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    /**
     * Membentuk slot jadwal setiap lapangan.
     */
    private void tampilkanJadwal(
            List<Lapangan> daftarLapangan,
            List<Booking> daftarBooking
    ) {

        model.setRowCount(0);
        daftarSlot.clear();

        LocalDate tanggal =
                (LocalDate) cmbTanggal.getSelectedItem();

        LocalDateTime sekarang =
                LocalDateTime.now(ZoneId.of("Asia/Jakarta"));

        for (Lapangan lapangan : daftarLapangan) {

            for (int jam = 8; jam <= 22; jam++) {

                boolean terisi = false;

                for (Booking booking : daftarBooking) {

                    if (
                            booking.getLapangan().getId()
                                    != lapangan.getId()
                    ) {
                        continue;
                    }

                    boolean bentrok =
                            jam < booking.getJamSelesai()
                            && jam + 1 > booking.getJamMulai();

                    if (bentrok) {
                        terisi = true;
                        break;
                    }
                }

                boolean lewat = Booking.jamSudahLewat(
                        tanggal,
                        jam,
                        sekarang
                );

                String status = terisi
                        ? "Terisi"
                        : lewat ? "Lewat" : "Tersedia";

                model.addRow(new Object[]{
                    lapangan.getNama(),
                    String.format("%02d.00", jam),
                    status
                });

                daftarSlot.add(
                        new SlotJadwal(
                                lapangan,
                                jam,
                                terisi,
                                lewat
                        )
                );
            }
        }

        lblInfo.setText(
                "Tanggal: "
                + ((LocalDate) cmbTanggal.getSelectedItem())
                        .format(FORMAT_TANGGAL)
                + " | "
                + daftarSlot.size()
                + " slot ditampilkan."
        );

        btnBooking.setEnabled(!daftarSlot.isEmpty());
    }

    /**
     * Membuka BookingDialog untuk slot yang dipilih.
     */
    private void bukaDialogBooking() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih slot jadwal terlebih dahulu.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        SlotJadwal slot = daftarSlot.get(
                tabel.convertRowIndexToModel(baris)
        );

        if (slot.isTerisi()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Slot tersebut sudah terisi.",
                    "Slot Tidak Tersedia",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (slot.isLewat()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Jam tersebut sudah lewat.",
                    "Slot Tidak Tersedia",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        LocalDate tanggal =
                (LocalDate) cmbTanggal.getSelectedItem();

        Window owner =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        BookingDialog dialog = new BookingDialog(
                owner,
                penyewa,
                slot.getLapangan(),
                tanggal,
                slot.getJamMulai()
        );

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        // Memuat ulang jadwal setelah dialog ditutup
        muatJadwal();
    }

    /**
     * Representasi satu slot jadwal.
     */
    private static class SlotJadwal {

        private final Lapangan lapangan;
        private final int jamMulai;
        private final boolean terisi;
        private final boolean lewat;

        public SlotJadwal(
                Lapangan lapangan,
                int jamMulai,
                boolean terisi,
                boolean lewat
        ) {
            this.lapangan = lapangan;
            this.jamMulai = jamMulai;
            this.terisi = terisi;
            this.lewat = lewat;
        }

        public Lapangan getLapangan() {
            return lapangan;
        }

        public int getJamMulai() {
            return jamMulai;
        }

        public boolean isTerisi() {
            return terisi;
        }

        public boolean isLewat() {
            return lewat;
        }
    }
}
