
package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Penyewa;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.BookingService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class RiwayatPanel extends JPanel {

    private final Penyewa penyewa;
    private final BookingService bookingService;

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemuat = false;

    private final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final NumberFormat FORMAT_RUPIAH =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new Object[]{
                        "Tanggal",
                        "Lapangan",
                        "Jam",
                        "Total",
                        "Status",
                        "ID"
                    },
                    0
            ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    private final JButton btnMuatUlang =
            new JButton("Muat Ulang");

    private final JButton btnBatalkan =
            new JButton("Batalkan");

    private final JButton btnBayar =
            new JButton("Bayar");

    public RiwayatPanel(Penyewa penyewa) {

        super(new BorderLayout(10, 10));

        this.penyewa = penyewa;
        this.bookingService =
                new BookingService(new ApiClient());

        // Menyembunyikan kolom ID booking
        tabel.removeColumn(
                tabel.getColumnModel().getColumn(5)
        );

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setRowHeight(25);

        // Panel bagian atas
        JPanel atas = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        atas.add(btnMuatUlang);

        // Panel bagian bawah
        JPanel bawah = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bawah.add(btnBatalkan);
        bawah.add(btnBayar);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        // Event masing-masing tombol
        btnMuatUlang.addActionListener(
                e -> muatUlang()
        );

        btnBatalkan.addActionListener(
                e -> batalkan()
        );

        btnBayar.addActionListener(
                e -> bayar()
        );

        btnBatalkan.setEnabled(false);
        btnBayar.setEnabled(false);

        btnBayar.setToolTipText(
                "Bayar booking melalui transfer"
        );

        tabel.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        // Memuat riwayat pertama kali
        muatUlang();
    }

    /**
     * Mengambil objek booking berdasarkan ID
     * dari baris yang dipilih.
     */
    private Booking getBookingTerpilih() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            return null;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        if (barisModel < 0
                || barisModel >= model.getRowCount()) {
            return null;
        }

        int id = ((Number) model.getValueAt(
                barisModel, 5
        )).intValue();

        for (Booking booking : daftarBooking) {

            if (booking.getId() == id) {
                return booking;
            }
        }

        return null;
    }

    /**
     * Mengatur tombol berdasarkan status booking.
     */
    private void perbaruiTombol() {

        Booking booking = getBookingTerpilih();

        boolean bisaDiproses =
                !sedangMemuat
                && booking != null
                && booking.getStatus()
                == StatusBooking.MENUNGGU_BAYAR;

        btnBatalkan.setEnabled(bisaDiproses);
        btnBayar.setEnabled(bisaDiproses);
    }

    /**
     * Mengatur kondisi tombol selama proses API.
     */
    private void aturProses(boolean memuat) {

        sedangMemuat = memuat;

        btnMuatUlang.setEnabled(!memuat);

        btnMuatUlang.setText(
                memuat ? "Memuat..." : "Muat Ulang"
        );

        perbaruiTombol();
    }

    /**
     * Mengambil data riwayat dari REST API.
     */
    private void muatUlang() {

        if (sedangMemuat) {
            return;
        }

        if (penyewa == null) {

            tampilkanError(
                    "Data penyewa tidak ditemukan."
            );

            return;
        }

        aturProses(true);

        tabel.clearSelection();
        model.setRowCount(0);
        daftarBooking.clear();

        SwingWorker<List<Booking>, Void> worker =
                new SwingWorker<List<Booking>, Void>() {

            @Override
            protected List<Booking> doInBackground()
                    throws Exception {

                bookingService.muatRiwayat(penyewa);

                return new ArrayList<>(
                        penyewa.getDaftarBooking()
                );
            }

            @Override
            protected void done() {

                try {

                    tampilkanRiwayat(get());

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    tampilkanError(
                            "Proses pemuatan riwayat terganggu."
                    );

                } catch (ExecutionException ex) {

                    Throwable penyebab = ex.getCause();

                    tampilkanError(
                            penyebab != null
                                    ? penyebab.getMessage()
                                    : ex.getMessage()
                    );

                } finally {

                    aturProses(false);
                }
            }
        };

        worker.execute();
    }

    /**
     * Menampilkan daftar booking pada tabel.
     */
    private void tampilkanRiwayat(
            List<Booking> hasil
    ) {

        tabel.clearSelection();
        model.setRowCount(0);

        daftarBooking.clear();
        daftarBooking.addAll(hasil);

        for (Booking booking : daftarBooking) {

            String tanggal =
                    booking.getTanggal().format(
                            FORMAT_TANGGAL
                    );

            String lapangan =
                    booking.getLapangan().getNama();

            String jam = String.format(
                    "%02d.00 - %02d.00",
                    booking.getJamMulai(),
                    booking.getJamSelesai()
            );

            String total =
                    FORMAT_RUPIAH.format(
                            booking.getTotal()
                    );

            String status =
                    booking.getStatus().name();

            model.addRow(new Object[]{
                tanggal,
                lapangan,
                jam,
                total,
                status,
                booking.getId()
            });
        }

        perbaruiTombol();
    }

    /**
     * F3 - Membatalkan booking yang dipilih.
     */
    private void batalkan() {

        if (sedangMemuat) {
            return;
        }

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            tampilkanError(
                    "Silakan pilih booking terlebih dahulu."
            );

            return;
        }

        if (booking.getStatus()
                != StatusBooking.MENUNGGU_BAYAR) {

            JOptionPane.showMessageDialog(
                    this,
                    "Hanya booking yang menunggu pembayaran "
                            + "yang dapat dibatalkan.",
                    "Pembatalan Tidak Diizinkan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin membatalkan booking ini?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        aturProses(true);

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return bookingService.batalkan(booking);
            }

            @Override
            protected void done() {

                try {

                    boolean berhasil = get();

                    if (berhasil) {

                        JOptionPane.showMessageDialog(
                                RiwayatPanel.this,
                                "Booking berhasil dibatalkan.",
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                RiwayatPanel.this,
                                "Booking tidak dapat dibatalkan.",
                                "Informasi",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    tampilkanError(
                            "Proses pembatalan terganggu."
                    );

                } catch (ExecutionException ex) {

                    Throwable penyebab = ex.getCause();

                    tampilkanError(
                            penyebab != null
                                    ? penyebab.getMessage()
                                    : ex.getMessage()
                    );

                } finally {

                    aturProses(false);
                    muatUlang();
                }
            }
        };

        worker.execute();
    }

    /**
     * F4 - Membuka dialog pembayaran transfer.
     */
    private void bayar() {

        if (sedangMemuat) {
            return;
        }

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Silakan pilih booking terlebih dahulu."
            );

            return;
        }

        if (booking.getStatus()
                != StatusBooking.MENUNGGU_BAYAR) {

            JOptionPane.showMessageDialog(
                    this,
                    "Booking ini tidak dapat dibayar.",
                    "Pembayaran Tidak Diizinkan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Integrasi dengan fitur pembayaran F4
        PembayaranTransferDialog dialog =
                new PembayaranTransferDialog(
                        SwingUtilities.getWindowAncestor(this),
                        booking
                );

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        // Memperbarui status setelah dialog ditutup
        muatUlang();
    }

    /**
     * Menampilkan pesan kesalahan.
     */
    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan != null
                        ? pesan
                        : "Terjadi kesalahan.",
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
