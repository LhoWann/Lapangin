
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
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class RiwayatPanel extends JPanel {

    private final Penyewa penyewa;
    private final BookingService bookingService;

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

    private final JButton btnBatalkan =
            new JButton("Batalkan");

    private final JButton btnBayar =
            new JButton("Bayar");

    private final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final NumberFormat FORMAT_RUPIAH =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    public RiwayatPanel(Penyewa penyewa) {
        super(new BorderLayout(10, 10));

        this.penyewa = penyewa;
        this.bookingService =
                new BookingService(new ApiClient());

        // Menyembunyikan kolom ID
        tabel.removeColumn(
                tabel.getColumnModel().getColumn(5)
        );

        tabel.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        JPanel atas = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        atas.add(btnMuatUlang);

        JPanel bawah = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bawah.add(btnBatalkan);
        bawah.add(btnBayar);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnBatalkan.addActionListener(
                e -> batalkan()
        );

        btnMuatUlang.addActionListener(
                e -> muatUlang()
        );

        // Pembayaran akan diintegrasikan bersama fitur Auliya
        btnBayar.setEnabled(false);
        btnBayar.setToolTipText(
                "Menunggu integrasi dialog pembayaran"
        );

        btnBatalkan.setEnabled(false);

        tabel.getSelectionModel().addListSelectionListener(
                e -> {
                    if (!e.getValueIsAdjusting()) {
                        perbaruiTombol();
                    }
                }
        );

        // Memuat riwayat pertama kali
        muatUlang();
    }

    /**
     * Mengatur tombol berdasarkan status booking.
     */
    private void perbaruiTombol() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            btnBatalkan.setEnabled(false);
            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        Object status =
                model.getValueAt(barisModel, 4);

        btnBatalkan.setEnabled(
                StatusBooking.MENUNGGU_BAYAR.name()
                        .equals(status)
        );
    }

    /**
     * Mengambil data riwayat dari API.
     */
    private void muatUlang() {

        if (penyewa == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data penyewa tidak ditemukan.",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        aturTombol(false);

        model.setRowCount(0);

        SwingWorker<Void, Void> worker =
                new SwingWorker<>() {

            @Override
            protected Void doInBackground()
                    throws Exception {

                bookingService.muatRiwayat(penyewa);

                return null;
            }

            @Override
            protected void done() {

                aturTombol(true);

                try {

                    get();

                    tampilkanRiwayat(
                            penyewa.getDaftarBooking()
                    );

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
                }
            }
        };

        worker.execute();
    }

    /**
     * Menampilkan daftar booking pada tabel.
     */
    private void tampilkanRiwayat(
            List<Booking> daftarBooking
    ) {

        model.setRowCount(0);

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

        btnBatalkan.setEnabled(false);
    }

    /**
     * Membatalkan booking yang dipilih.
     */
    private void batalkan() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            return;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        int id = ((Number) model.getValueAt(
                barisModel,
                5
        )).intValue();

        Booking bookingDipilih = null;

        for (Booking booking : penyewa.getDaftarBooking()) {

            if (booking.getId() == id) {
                bookingDipilih = booking;
                break;
            }
        }

        if (bookingDipilih == null) {
            tampilkanError(
                    "Data booking tidak ditemukan."
            );
            return;
        }

        if (
                bookingDipilih.getStatus()
                        != StatusBooking.MENUNGGU_BAYAR
        ) {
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

        Booking booking = bookingDipilih;

        aturTombol(false);

        SwingWorker<Boolean, Void> worker =
                new SwingWorker<>() {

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

                    muatUlang();

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    aturTombol(true);

                    tampilkanError(
                            "Proses pembatalan terganggu."
                    );

                } catch (ExecutionException ex) {

                    aturTombol(true);

                    Throwable penyebab = ex.getCause();

                    tampilkanError(
                            penyebab != null
                                    ? penyebab.getMessage()
                                    : ex.getMessage()
                    );
                }
            }
        };

        worker.execute();
    }

    /**
     * Mengatur kondisi tombol selama proses API.
     */
    private void aturTombol(boolean aktif) {

        btnMuatUlang.setEnabled(aktif);
        btnBatalkan.setEnabled(false);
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
