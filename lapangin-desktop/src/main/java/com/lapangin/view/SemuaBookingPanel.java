
package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.BookingService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class SemuaBookingPanel extends JPanel {

    private static final int KOLOM_ID = 0;
    private static final int KOLOM_TOTAL = 5;
    private static final int KOLOM_STATUS = 6;

    private final BookingService bookingService;

    private final JComboBox<LocalDate> cmbTanggal =
            Tema.pilihanTanggal(7);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Penyewa",
                        "Lapangan",
                        "Tanggal",
                        "Jam",
                        "Total",
                        "Status"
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
            new JButton("Muat ulang");

    private final JButton btnBatalkan =
            new JButton("Batalkan");

    private final JLabel lblInfo = new JLabel(" ");

    private List<Booking> daftarBooking =
            new ArrayList<>();

    public SemuaBookingPanel() {
        super(new BorderLayout(0, 10));

        this.bookingService =
                new BookingService(new ApiClient());

        setBorder(BorderFactory.createEmptyBorder(Tema.JARAK, Tema.JARAK, Tema.JARAK, Tema.JARAK));

        // Bagian atas: pilihan tanggal
        JPanel kiri = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        kiri.setOpaque(false);
        kiri.add(new JLabel("Tanggal:"));
        kiri.add(cmbTanggal);

        JPanel atas = new JPanel(new BorderLayout());

        atas.setOpaque(false);
        atas.add(kiri, BorderLayout.WEST);
        atas.add(btnMuatUlang, BorderLayout.EAST);

        // Bagian bawah: tombol pembatalan
        Tema.bahaya(btnBatalkan);
        lblInfo.setForeground(Tema.MUTED_FOREGROUND);

        JPanel bawah = new JPanel(new BorderLayout(Tema.JARAK, 0));

        bawah.setOpaque(false);
        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(btnBatalkan, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(Tema.gulir(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tabel.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

        Tema.gayaTabel(tabel);
        Tema.tampilkanStatus(tabel, KOLOM_STATUS);
        Tema.rataKanan(tabel, KOLOM_TOTAL);
        Tema.aturLebar(tabel, 50, 150, 130, 110, 120, 120, 200);
        tabel.getColumnModel().getColumn(KOLOM_ID).setMaxWidth(60);

        btnBatalkan.setEnabled(false);

        // Event tombol muat ulang
        btnMuatUlang.addActionListener(
                e -> muatUlang()
        );

        // Event perubahan tanggal
        cmbTanggal.addActionListener(
                e -> muatUlang()
        );

        // Event tombol batalkan
        btnBatalkan.addActionListener(
                e -> batalkan()
        );

        // Event pemilihan baris
        tabel.getSelectionModel().addListSelectionListener(
                e -> {
                    if (!e.getValueIsAdjusting()) {
                        perbaruiTombol();
                    }
                }
        );

        // Memuat data pertama kali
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

        btnBatalkan.setEnabled(
                model.getValueAt(barisModel, KOLOM_STATUS)
                        == StatusBooking.MENUNGGU_BAYAR
        );
    }

    /**
     * Mengambil seluruh booking berdasarkan tanggal.
     */
    private void muatUlang() {

        LocalDate tanggal =
                (LocalDate) cmbTanggal.getSelectedItem();

        if (tanggal == null) {
            return;
        }

        aturTombol(false);

        lblInfo.setText("Memuat booking...");
        model.setRowCount(0);
        daftarBooking.clear();

        SwingWorker<List<Booking>, Void> worker =
                new SwingWorker<>() {

            @Override
            protected List<Booking> doInBackground()
                    throws Exception {

                return bookingService.getSemua(tanggal);
            }

            @Override
            protected void done() {

                try {

                    daftarBooking = get();

                    tampilkanBooking(daftarBooking);

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    tampilkanError(
                            "Proses pemuatan booking terganggu."
                    );

                } catch (ExecutionException ex) {

                    Throwable penyebab = ex.getCause();

                    tampilkanError(
                            penyebab != null
                                    ? penyebab.getMessage()
                                    : ex.getMessage()
                    );

                } finally {

                    aturTombol(true);
                }
            }
        };

        worker.execute();
    }

    /**
     * Menampilkan data booking pada tabel.
     */
    private void tampilkanBooking(
            List<Booking> daftar
    ) {

        model.setRowCount(0);

        for (Booking booking : daftar) {

            model.addRow(new Object[]{
                booking.getId(),
                booking.getPenyewa().getNama(),
                booking.getLapangan().getNama(),
                FormatIndonesia.tanggalSingkat(booking.getTanggal()),
                FormatIndonesia.rentangJam(
                        booking.getJamMulai(),
                        booking.getJamSelesai()
                ),
                FormatIndonesia.rupiah(booking.getTotal()),
                booking.getStatus()
            });
        }

        lblInfo.setText(
                daftar.isEmpty()
                        ? "Belum ada booking pada tanggal ini."
                        : "Pilih booking yang menunggu bayar untuk membatalkannya."
        );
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

        Booking booking =
                daftarBooking.get(barisModel);

        if (
                booking.getStatus()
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
                "Yakin ingin membatalkan booking ini?",
                "Konfirmasi Pembatalan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        aturTombol(false);
        btnBatalkan.setText("Memproses...");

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
                                SemuaBookingPanel.this,
                                "Booking berhasil dibatalkan.",
                                "Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                SemuaBookingPanel.this,
                                "Booking tidak dapat dibatalkan.",
                                "Informasi",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

                    muatUlang();

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    tampilkanError(
                            "Proses pembatalan terganggu."
                    );

                    aturTombol(true);

                } catch (ExecutionException ex) {

                    Throwable penyebab = ex.getCause();

                    tampilkanError(
                            penyebab != null
                                    ? penyebab.getMessage()
                                    : ex.getMessage()
                    );

                    aturTombol(true);
                }
            }
        };

        worker.execute();
    }

    /**
     * Mengatur tombol selama proses API.
     */
    private void aturTombol(boolean aktif) {

        btnMuatUlang.setEnabled(aktif);
        btnMuatUlang.setText(aktif ? "Muat ulang" : "Memproses...");
        btnBatalkan.setEnabled(false);

        if (aktif) {
            btnBatalkan.setText("Batalkan");
        }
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
