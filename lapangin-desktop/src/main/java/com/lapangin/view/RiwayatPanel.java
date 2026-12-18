
package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.Penyewa;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.BookingService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class RiwayatPanel extends JPanel {

    private static final int KOLOM_TOTAL = 3;
    private static final int KOLOM_STATUS = 4;
    private static final int KOLOM_ID = 5;

    private final Penyewa penyewa;
    private final BookingService bookingService;

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemuat = false;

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
            new JButton("Muat ulang");

    private final JButton btnBatalkan =
            new JButton("Batalkan");

    private final JButton btnBayar =
            new JButton("Bayar");

    private final JLabel lblInfo = new JLabel(" ");

    public RiwayatPanel(Penyewa penyewa) {

        super(new BorderLayout(0, 10));

        this.penyewa = penyewa;
        this.bookingService =
                new BookingService(new ApiClient());

        setBorder(BorderFactory.createEmptyBorder(Tema.JARAK, Tema.JARAK, Tema.JARAK, Tema.JARAK));

        // Menyembunyikan kolom ID booking
        tabel.removeColumn(
                tabel.getColumnModel().getColumn(KOLOM_ID)
        );

        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        Tema.gayaTabel(tabel);
        Tema.tampilkanStatus(tabel, KOLOM_STATUS);
        Tema.rataKanan(tabel, KOLOM_TOTAL);
        Tema.aturLebar(tabel, 110, 170, 140, 120, 170);
        Tema.bahaya(btnBatalkan);
        Tema.utama(btnBayar);
        lblInfo.setForeground(Tema.MUTED_FOREGROUND);

        // Panel bagian atas
        JPanel atas = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );

        atas.setOpaque(false);
        atas.add(btnMuatUlang);

        // Panel bagian bawah
        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        tombol.setOpaque(false);
        tombol.add(btnBatalkan);
        tombol.add(btnBayar);

        JPanel bawah = new JPanel(new BorderLayout(Tema.JARAK, 0));

        bawah.setOpaque(false);
        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(Tema.gulir(tabel), BorderLayout.CENTER);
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
                barisModel, KOLOM_ID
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
                memuat ? "Memproses..." : "Muat ulang"
        );

        if (!memuat) {
            btnBatalkan.setText("Batalkan");
        }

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

        lblInfo.setText("Memuat riwayat...");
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

            model.addRow(new Object[]{
                FormatIndonesia.tanggalSingkat(booking.getTanggal()),
                booking.getLapangan().getNama(),
                FormatIndonesia.rentangJam(
                        booking.getJamMulai(),
                        booking.getJamSelesai()
                ),
                FormatIndonesia.rupiah(booking.getTotal()),
                booking.getStatus(),
                booking.getId()
            });
        }

        lblInfo.setText(
                daftarBooking.isEmpty()
                        ? "Belum ada booking. Buka tab Jadwal untuk memesan lapangan."
                        : "Pilih booking yang menunggu bayar untuk membayar atau membatalkan."
        );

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
        btnBatalkan.setText("Memproses...");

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
