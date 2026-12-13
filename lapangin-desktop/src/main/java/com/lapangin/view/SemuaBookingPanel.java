
package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.BookingService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class SemuaBookingPanel extends JPanel {

    private final BookingService bookingService;

    private final JComboBox<LocalDate> cmbTanggal =
            new JComboBox<>();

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
            new JButton("Muat Ulang");

    private final JButton btnBatalkan =
            new JButton("Batalkan");

    private final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final NumberFormat FORMAT_RUPIAH =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    private List<Booking> daftarBooking =
            new ArrayList<>();

    public SemuaBookingPanel() {
        super(new BorderLayout(10, 10));

        this.bookingService =
                new BookingService(new ApiClient());

        // Bagian atas: pilihan tanggal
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

        // Bagian bawah: tombol pembatalan
        JPanel bawah = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bawah.add(btnBatalkan);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tabel.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );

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

        Object status =
                model.getValueAt(barisModel, 6);

        btnBatalkan.setEnabled(
                StatusBooking.MENUNGGU_BAYAR.name()
                        .equals(status)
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

                    btnMuatUlang.setEnabled(true);
                    btnBatalkan.setEnabled(false);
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

            String namaPenyewa =
                    booking.getPenyewa().getNama();

            String namaLapangan =
                    booking.getLapangan().getNama();

            String tanggal =
                    booking.getTanggal().format(
                            FORMAT_TANGGAL
                    );

            String jam = String.format(
                    "%02d.00 - %02d.00",
                    booking.getJamMulai(),
                    booking.getJamSelesai()
            );

            String total =
                    FORMAT_RUPIAH.format(
                            booking.getTotal()
                    );

            model.addRow(new Object[]{
                booking.getId(),
                namaPenyewa,
                namaLapangan,
                tanggal,
                jam,
                total,
                booking.getStatus().name()
            });
        }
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
