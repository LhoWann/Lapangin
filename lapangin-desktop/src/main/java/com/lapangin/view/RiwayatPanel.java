package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Penyewa;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.BookingService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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

    private final BookingService bookingService =
            new BookingService(new ApiClient());

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemuat = false;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new Object[]{
                        "Tanggal", "Lapangan", "Jam",
                        "Total", "Status", "ID"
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

        // Menambahkan komponen ke panel
        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        // Event masing-masing tombol
        btnBatalkan.addActionListener(e -> batalkan());
        btnMuatUlang.addActionListener(e -> muatUlang());
        btnBayar.addActionListener(e -> bayar());

        // Kondisi awal tombol
        btnBayar.setEnabled(false);
        btnBatalkan.setEnabled(false);

        btnBayar.setToolTipText(
                "Bayar booking melalui transfer"
        );

        // Memperbarui tombol ketika baris dipilih
        tabel.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        // Memuat riwayat saat panel dibuka
        muatUlang();
    }

    /**
     * Mengambil objek booking dari baris yang dipilih.
     */
    private Booking getBookingTerpilih() {

        int baris = tabel.getSelectedRow();

        if (baris < 0) {
            return null;
        }

        int barisModel =
                tabel.convertRowIndexToModel(baris);

        if (barisModel < 0
                || barisModel >= daftarBooking.size()) {

            return null;
        }

        return daftarBooking.get(barisModel);
    }

    /**
     * Mengatur kondisi tombol berdasarkan status booking.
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
     * Membuka dialog pembayaran transfer.
     */
    private void bayar() {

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
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Integrasi dengan dialog pembayaran transfer
        PembayaranTransferDialog dialog =
                new PembayaranTransferDialog(
                        SwingUtilities.getWindowAncestor(this),
                        booking
                );

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        // Memuat ulang riwayat setelah dialog ditutup
        muatUlang();
    }

    /**
     * Membatalkan booking yang belum dibayar.
     */
    private void batalkan() {

        Booking booking = getBookingTerpilih();

        if (booking == null) {
            return;
        }

        if (booking.getStatus()
                != StatusBooking.MENUNGGU_BAYAR) {

            JOptionPane.showMessageDialog(
                    this,
                    "Booking ini tidak dapat dibatalkan."
            );

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin membatalkan booking ini?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        sedangMemuat = true;
        btnMuatUlang.setEnabled(false);
        perbaruiTombol();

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

                    if (get()) {

                        JOptionPane.showMessageDialog(
                                RiwayatPanel.this,
                                "Booking berhasil dibatalkan."
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                RiwayatPanel.this,
                                "Booking gagal dibatalkan."
                        );
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            RiwayatPanel.this,
                            "Terjadi kesalahan:\n"
                            + ex.getMessage(),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    sedangMemuat = false;
                    muatUlang();
                }
            }
        };

        worker.execute();
    }

    /**
     * Mengambil data riwayat booking dari REST API.
     */
    private void muatUlang() {

        if (sedangMemuat) {
            return;
        }

        sedangMemuat = true;

        btnMuatUlang.setEnabled(false);
        btnMuatUlang.setText("Memuat...");

        perbaruiTombol();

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

                    List<Booking> hasil = get();

                    tabel.clearSelection();
                    model.setRowCount(0);

                    daftarBooking.clear();
                    daftarBooking.addAll(hasil);

                    for (Booking booking : daftarBooking) {

                        model.addRow(new Object[]{

                            booking.getTanggal(),

                            booking.getLapangan().getNama(),

                            String.format(
                                    "%02d:00 - %02d:00",
                                    booking.getJamMulai(),
                                    booking.getJamSelesai()
                            ),

                            rupiah.format(
                                    booking.getTotal()
                            ),

                            booking.getStatus().name(),

                            booking.getId()
                        });
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            RiwayatPanel.this,
                            "Gagal memuat riwayat booking:\n"
                            + ex.getMessage(),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    sedangMemuat = false;

                    btnMuatUlang.setEnabled(true);
                    btnMuatUlang.setText("Muat Ulang");

                    perbaruiTombol();
                }
            }
        };

        worker.execute();
    }
}