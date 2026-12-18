package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Transfer;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.PembayaranService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Admin tab Konfirmasi Transfer.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class KonfirmasiTransferPanel extends JPanel {

    private final PembayaranService pembayaranService;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JButton btnTerima;
    private final JButton btnTolak;
    private final JButton btnRefresh;

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemproses = false;

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    private final DateTimeFormatter formatTanggal =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public KonfirmasiTransferPanel() {

        super(new BorderLayout(10, 10));

        pembayaranService =
                new PembayaranService(new ApiClient());

        // Membuat model tabel
        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID Booking",
                    "Penyewa",
                    "Lapangan",
                    "Tanggal",
                    "Jam",
                    "Total",
                    "Bank",
                    "No. Referensi"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel tombol
        JPanel panelTombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        btnRefresh = new JButton("Muat Ulang");
        btnTerima = new JButton("Terima");
        btnTolak = new JButton("Tolak");

        panelTombol.add(btnRefresh);
        panelTombol.add(btnTolak);
        panelTombol.add(btnTerima);

        add(panelTombol, BorderLayout.SOUTH);

        // Event tombol
        btnRefresh.addActionListener(
                e -> muatData()
        );

        btnTerima.addActionListener(
                e -> prosesKonfirmasi(true)
        );

        btnTolak.addActionListener(
                e -> prosesKonfirmasi(false)
        );

        // Memperbarui tombol ketika booking dipilih
        table.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        perbaruiTombol();

        // Memuat data ketika panel dibuka
        muatData();
    }

    /**
     * Mengatur kondisi tombol berdasarkan booking
     * yang dipilih dan proses yang sedang berlangsung.
     */
    private void perbaruiTombol() {

        Booking booking = getBookingTerpilih();

        boolean bisaDiproses =
                !sedangMemproses
                && booking != null
                && booking.getStatus()
                == StatusBooking.MENUNGGU_KONFIRMASI;

        btnTerima.setEnabled(bisaDiproses);
        btnTolak.setEnabled(bisaDiproses);

        btnRefresh.setEnabled(!sedangMemproses);
        table.setEnabled(!sedangMemproses);
    }

    /**
     * Mengambil daftar pembayaran transfer
     * yang menunggu konfirmasi admin.
     */
    private void muatData() {

        if (sedangMemproses) {
            return;
        }

        sedangMemproses = true;

        table.clearSelection();
        tableModel.setRowCount(0);
        daftarBooking.clear();

        btnRefresh.setText("Memuat...");

        perbaruiTombol();

        new SwingWorker<List<Booking>, Void>() {

            @Override
            protected List<Booking> doInBackground()
                    throws Exception {

                return pembayaranService
                        .getMenungguKonfirmasi();
            }

            @Override
            protected void done() {

                try {

                    List<Booking> hasil = get();

                    for (Booking booking : hasil) {

                        // Hanya menampilkan booking
                        // yang menunggu konfirmasi
                        if (booking.getStatus()
                                != StatusBooking
                                        .MENUNGGU_KONFIRMASI) {

                            continue;
                        }

                        String namaPenyewa =
                                booking.getPenyewa() != null
                                ? booking.getPenyewa()
                                        .getNama()
                                : "-";

                        String namaLapangan =
                                booking.getLapangan() != null
                                ? booking.getLapangan()
                                        .getNama()
                                : "-";

                        String tanggal =
                                booking.getTanggal() != null
                                ? booking.getTanggal()
                                        .format(formatTanggal)
                                : "-";

                        String jam = String.format(
                                "%02d:00 - %02d:00",
                                booking.getJamMulai(),
                                booking.getJamSelesai()
                        );

                        Transfer transfer =
                                pembayaranService
                                        .getTransfer(booking);

                        daftarBooking.add(booking);

                        tableModel.addRow(new Object[]{

                            booking.getId(),

                            namaPenyewa,

                            namaLapangan,

                            tanggal,

                            jam,

                            formatRupiah.format(
                                    booking.getTotal()
                            ),

                            transfer != null
                            ? transfer.getNamaBank()
                            : "-",

                            transfer != null
                            ? transfer.getNoReferensi()
                            : "-"
                        });
                    }

                } catch (Exception ex) {

                    table.clearSelection();
                    tableModel.setRowCount(0);
                    daftarBooking.clear();

                    JOptionPane.showMessageDialog(
                            KonfirmasiTransferPanel.this,
                            "Gagal mengambil data pembayaran:\n"
                            + ApiException.pesanUntuk(ex.getCause()),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    sedangMemproses = false;

                    btnRefresh.setText("Muat Ulang");

                    perbaruiTombol();
                }
            }

        }.execute();
    }

    /**
     * Memproses penerimaan atau penolakan transfer.
     */
    private void prosesKonfirmasi(boolean terima) {

        if (sedangMemproses) {
            return;
        }

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih pembayaran terlebih dahulu."
            );

            return;
        }

        // Validasi status booking
        if (booking.getStatus()
                != StatusBooking.MENUNGGU_KONFIRMASI) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pembayaran ini tidak dapat diproses.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Transfer transfer =
                pembayaranService.getTransfer(booking);

        if (transfer == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Data transfer tidak ditemukan.",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );

            muatData();
            return;
        }

        String aksi =
                terima ? "menerima" : "menolak";

        String statusBaru =
                terima ? "LUNAS" : "MENUNGGU_BAYAR";

        // Menampilkan detail sebelum konfirmasi
        int pilihan = JOptionPane.showConfirmDialog(
                this,

                "ID Booking: " + booking.getId()
                + "\nNama Bank: "
                + transfer.getNamaBank()
                + "\nNo. Referensi: "
                + transfer.getNoReferensi()
                + "\nTotal: "
                + formatRupiah.format(booking.getTotal())
                + "\n\nApakah kamu yakin ingin "
                + aksi + " pembayaran ini?"
                + "\nStatus booking akan menjadi "
                + statusBaru + ".",

                "Konfirmasi Pembayaran",

                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        sedangMemproses = true;

        if (terima) {
            btnTerima.setText("Memproses...");
        } else {
            btnTolak.setText("Memproses...");
        }

        perbaruiTombol();

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return pembayaranService.konfirmasi(
                        booking,
                        terima
                );
            }

            @Override
            protected void done() {

                try {

                    boolean berhasil = get();

                    if (berhasil) {

                        String pesan;

                        if (terima) {

                            pesan =
                                    "Pembayaran transfer "
                                    + "berhasil diterima."
                                    + "\nStatus booking: LUNAS";

                        } else {

                            pesan =
                                    "Pembayaran transfer "
                                    + "berhasil ditolak."
                                    + "\nStatus booking: "
                                    + "MENUNGGU_BAYAR"
                                    + "\nPenyewa dapat "
                                    + "melakukan pembayaran ulang.";
                        }

                        JOptionPane.showMessageDialog(
                                KonfirmasiTransferPanel.this,
                                pesan,
                                "Konfirmasi Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                KonfirmasiTransferPanel.this,
                                "Pembayaran gagal diproses.",
                                "Kesalahan",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            KonfirmasiTransferPanel.this,
                            "Terjadi kesalahan:\n"
                            + ApiException.pesanUntuk(ex.getCause()),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    sedangMemproses = false;

                    btnTerima.setText("Terima");
                    btnTolak.setText("Tolak");

                    // Memuat ulang data dari database
                    muatData();
                }
            }

        }.execute();
    }

    /**
     * Mengambil objek booking dari baris yang dipilih.
     */
    private Booking getBookingTerpilih() {

        int baris = table.getSelectedRow();

        if (baris < 0) {
            return null;
        }

        int modelRow =
                table.convertRowIndexToModel(baris);

        if (modelRow < 0
                || modelRow >= daftarBooking.size()) {

            return null;
        }

        return daftarBooking.get(modelRow);
    }
}