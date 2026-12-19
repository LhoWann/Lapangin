package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.Lapangan;
import com.lapangin.model.LapanganFutsal;
import com.lapangin.model.Penyewa;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.BookingService;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;

/**
 * Booking dialog (PRD S4): shows the chosen slot, lets the renter pick a duration and previews the total with the
 * price of every hour.
 */
public class BookingDialog extends JDialog {

    private static final int JAM_TUTUP = 23;
    private static final int DURASI_MAKSIMAL = 3;

    private final Penyewa penyewa;
    private final Lapangan lapangan;
    private final LocalDate tanggal;
    private final int jamMulai;

    private final BookingService bookingService = new BookingService(new ApiClient());
    private final JComboBox<Integer> cmbDurasi = new JComboBox<>();
    private final JLabel lblJamSelesai = new JLabel();
    private final JLabel lblRincian = new JLabel(" ");
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblTarifMalam = new JLabel(" ");
    private final JLabel lblInfo = new JLabel(" ");
    private final JButton btnBooking = new JButton("Booking");
    private final JButton btnBatal = new JButton("Batal");

    public BookingDialog(Window owner, Penyewa penyewa, Lapangan lapangan, LocalDate tanggal, int jamMulai) {
        super(owner, "Booking Lapangan", ModalityType.APPLICATION_MODAL);

        this.penyewa = penyewa;
        this.lapangan = lapangan;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        for (int durasi = 1; durasi <= DURASI_MAKSIMAL && jamMulai + durasi <= JAM_TUTUP; durasi++) {
            cmbDurasi.addItem(durasi);
        }
        cmbDurasi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks, boolean dipilih,
                    boolean fokus) {
                return super.getListCellRendererComponent(list, nilai + " jam", indeks, dipilih, fokus);
            }
        });

        String namaLapangan = lapangan.getNama() + " (" + lapangan.getJenis() + ")";
        if (lapangan instanceof LapanganFutsal futsal) {
            namaLapangan += " " + futsal.getJenisRumput();
        }

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 20f));
        lblRincian.setForeground(Tema.MUTED_FOREGROUND);
        lblInfo.putClientProperty("FlatLaf.styleClass", "small");

        FormPanel form = new FormPanel();
        form.tambahBaris("Lapangan", new JLabel(namaLapangan));
        form.tambahBaris("Tanggal", new JLabel(FormatIndonesia.tanggal(tanggal)));
        form.tambahBaris("Jam mulai", new JLabel(FormatIndonesia.jam(jamMulai)));
        form.tambahBaris("Durasi", cmbDurasi);
        form.tambahBaris("Jam selesai", lblJamSelesai);
        form.tambahBaris("Rincian", lblRincian);
        form.tambahBaris("Total", lblTotal);
        form.tambahError(lblTarifMalam);
        lblTarifMalam.setForeground(Tema.MUTED_FOREGROUND);
        form.tambahPenuh(lblInfo, 6);

        Tema.utama(btnBooking);
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.add(btnBatal);
        panelTombol.add(btnBooking);
        form.tambahPenuh(panelTombol, 10);

        setContentPane(form);

        cmbDurasi.addActionListener(e -> {
            hitungTotal();
            pack();
        });
        btnBatal.addActionListener(e -> dispose());
        btnBooking.addActionListener(e -> prosesBooking());

        hitungTotal();

        getRootPane().setDefaultButton(btnBooking);

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** One line per booked hour with its own price, e.g. {@code 18.00-19.00: Rp120.000 (tarif malam)}. */
    static List<String> rincianHarga(Lapangan lapangan, int jamMulai, int durasi) {
        List<String> baris = new ArrayList<>();

        for (int jam = jamMulai; jam < jamMulai + durasi; jam++) {
            boolean malam = lapangan instanceof LapanganFutsal futsal && futsal.memuatTarifMalam(jam, 1);

            baris.add(FormatIndonesia.rentangJam(jam, jam + 1) + ": "
                    + FormatIndonesia.rupiah(lapangan.hitungHarga(jam, 1)) + (malam ? " (tarif malam)" : ""));
        }

        return baris;
    }

    private void hitungTotal() {
        Integer durasi = (Integer) cmbDurasi.getSelectedItem();

        if (durasi == null) {
            lblTotal.setText("Tidak tersedia");
            lblJamSelesai.setText("-");
            lblRincian.setText("-");
            btnBooking.setEnabled(false);
            return;
        }

        Booking booking = new Booking(penyewa, lapangan, tanggal, jamMulai, durasi);
        boolean tarifMalam = lapangan instanceof LapanganFutsal futsal && futsal.memuatTarifMalam(jamMulai, durasi);

        lblJamSelesai.setText(FormatIndonesia.jam(jamMulai + durasi));
        lblRincian.setText("<html>" + String.join("<br>", rincianHarga(lapangan, jamMulai, durasi)) + "</html>");
        lblTotal.setText(FormatIndonesia.rupiah(booking.getTotal()));
        lblTarifMalam.setText(tarifMalam ? "termasuk tarif malam" : " ");
        btnBooking.setEnabled(true);
    }

    private void prosesBooking() {
        Integer durasi = (Integer) cmbDurasi.getSelectedItem();

        if (durasi == null) {
            tampilkanError("Silakan pilih durasi booking.");
            return;
        }

        Booking bookingBaru = new Booking(penyewa, lapangan, tanggal, jamMulai, durasi);

        setSibuk(true);
        lblInfo.setForeground(Tema.MUTED_FOREGROUND);
        lblInfo.setText("Sedang memeriksa jadwal...");

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {
                List<Booking> daftarBooking = bookingService.getJadwal(tanggal);

                for (Booking bookingLama : daftarBooking) {
                    if (bookingBaru.bentrokDengan(bookingLama)) {
                        throw new IllegalStateException("Jadwal sudah dipesan. Silakan pilih jam atau durasi lain.");
                    }
                }

                return bookingService.simpan(bookingBaru);
            }

            @Override
            protected void done() {
                setSibuk(false);

                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(BookingDialog.this,
                                "Booking berhasil dibuat!\nStatus: " + StatusBooking.MENUNGGU_BAYAR.getLabel()
                                        + ". Bayar lewat tab Riwayat.",
                                "Booking Berhasil", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilkanError("Proses booking terhenti.");
                } catch (ExecutionException e) {
                    Throwable penyebab = e.getCause();
                    String pesan = penyebab instanceof ApiException ? ApiException.pesanUntuk(penyebab)
                            : penyebab.getMessage();

                    tampilkanError(pesan == null ? "Terjadi kesalahan saat booking." : pesan);
                }
            }
        }.execute();
    }

    private void tampilkanError(String pesan) {
        lblInfo.setForeground(Tema.ERROR_TEKS);
        lblInfo.setText("<html><body style='width:280px'>" + pesan.replace("&", "&amp;").replace("<", "&lt;")
                + "</body></html>");
        pack();
    }

    private void setSibuk(boolean sibuk) {
        btnBooking.setEnabled(!sibuk);
        btnBatal.setEnabled(!sibuk);
        cmbDurasi.setEnabled(!sibuk);
        btnBooking.setText(sibuk ? "Memproses..." : "Booking");
    }
}