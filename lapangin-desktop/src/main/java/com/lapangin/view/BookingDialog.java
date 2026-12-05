
package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Lapangan;
import com.lapangin.model.Penyewa;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.BookingService;

import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

public class BookingDialog extends javax.swing.JDialog {

    private final Penyewa penyewa;
    private final Lapangan lapangan;
    private final LocalDate tanggal;
    private final int jamMulai;

    private final BookingService bookingService =
            new BookingService(new ApiClient());

    private final JComboBox<Integer> cmbDurasi =
            new JComboBox<>();

    private final JLabel lblTotal =
            new JLabel("Rp0");

    private final JLabel lblInfo =
            new JLabel(" ");

    private final JButton btnBooking =
            new JButton("Booking");

    private final JButton btnBatal =
            new JButton("Batal");

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    public BookingDialog(
            Window owner,
            Penyewa penyewa,
            Lapangan lapangan,
            LocalDate tanggal,
            int jamMulai
    ) {
        super(owner, "Booking Lapangan", ModalityType.APPLICATION_MODAL);

        this.penyewa = penyewa;
        this.lapangan = lapangan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Membuat form
        FormPanel form = new FormPanel();

        // Informasi booking
        JLabel lblLapangan = new JLabel(lapangan.getInfo());

        JLabel lblTanggal = new JLabel(
                tanggal.format(
                        DateTimeFormatter.ofPattern("dd-MM-yyyy")
                )
        );

        JLabel lblJam = new JLabel(
                String.format("%02d.00", jamMulai)
        );

        form.tambahBaris("Informasi Lapangan", lblLapangan);
        form.tambahBaris("Tanggal", lblTanggal);
        form.tambahBaris("Jam Mulai", lblJam);

        // Pilihan durasi booking
        for (int durasi = 1; durasi <= 3; durasi++) {
            if (jamMulai + durasi <= 23) {
                cmbDurasi.addItem(durasi);
            }
        }

        form.tambahBaris("Durasi", cmbDurasi);

        // Total harga
        lblTotal.setText("Rp0");
        form.tambahBaris("Total Harga", lblTotal);

        // Pesan informasi
        form.tambahPenuh(lblInfo, 6);

        // Tombol
        JPanel panelTombol =
                new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        panelTombol.add(btnBatal);
        panelTombol.add(btnBooking);

        form.tambahPenuh(panelTombol, 10);

        setContentPane(form);

        // Event pilihan durasi
        cmbDurasi.addActionListener(e -> hitungTotal());

        // Event tombol
        btnBatal.addActionListener(e -> dispose());
        btnBooking.addActionListener(e -> prosesBooking());

        // Mengatur tampilan
        formatRupiah.setMaximumFractionDigits(0);

        hitungTotal();

        getRootPane().setDefaultButton(btnBooking);

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * Menghitung total harga berdasarkan durasi.
     */
    private void hitungTotal() {
        Integer durasi = (Integer) cmbDurasi.getSelectedItem();

        if (durasi == null) {
            lblTotal.setText("Tidak tersedia");
            btnBooking.setEnabled(false);
            return;
        }

        Booking booking = new Booking(
                penyewa,
                lapangan,
                tanggal,
                jamMulai,
                durasi
        );

        lblTotal.setText(
                formatRupiah.format(booking.getTotal())
        );

        btnBooking.setEnabled(true);
    }

    /**
     * Memeriksa bentrok dan menyimpan booking.
     */
    private void prosesBooking() {
        Integer durasi = (Integer) cmbDurasi.getSelectedItem();

        if (durasi == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Silakan pilih durasi booking.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Booking bookingBaru = new Booking(
                penyewa,
                lapangan,
                tanggal,
                jamMulai,
                durasi
        );

        setSibuk(true);

        lblInfo.setText("Sedang memeriksa jadwal...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                // Mengambil jadwal terbaru dari server
                List<Booking> daftarBooking =
                        bookingService.getJadwal(tanggal);

                // Memeriksa kemungkinan bentrok
                for (Booking bookingLama : daftarBooking) {

                    if (bookingBaru.bentrokDengan(bookingLama)) {
                        throw new IllegalStateException(
                                "Jadwal sudah dipesan. "
                                + "Silakan pilih jam atau durasi lain."
                        );
                    }
                }

                // Menyimpan booking ke server
                return bookingService.simpan(bookingBaru);
            }

            @Override
            protected void done() {
                setSibuk(false);

                try {
                    boolean berhasil = get();

                    if (berhasil) {
                        JOptionPane.showMessageDialog(
                                BookingDialog.this,
                                "Booking berhasil dibuat!\n"
                                + "Status: MENUNGGU_BAYAR",
                                "Booking Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dispose();
                    }

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    lblInfo.setText("Proses booking terhenti.");

                } catch (ExecutionException e) {

                    Throwable penyebab = e.getCause();

                    String pesan;

                    if (penyebab instanceof ApiException) {
                        pesan = ApiException.pesanUntuk(penyebab);
                    } else {
                        pesan = penyebab.getMessage();
                    }

                    JOptionPane.showMessageDialog(
                            BookingDialog.this,
                            pesan == null
                                    ? "Terjadi kesalahan saat booking."
                                    : pesan,
                            "Booking Gagal",
                            JOptionPane.WARNING_MESSAGE
                    );

                    lblInfo.setText("Booking gagal. Silakan coba lagi.");
                }
            }

        }.execute();
    }

    /**
     * Mengatur kondisi tombol ketika proses berlangsung.
     */
    private void setSibuk(boolean sibuk) {
        btnBooking.setEnabled(!sibuk);
        btnBatal.setEnabled(!sibuk);
        cmbDurasi.setEnabled(!sibuk);

        btnBooking.setText(
                sibuk ? "Memproses..." : "Booking"
        );
    }
}
