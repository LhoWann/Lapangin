package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.Tunai;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.BookingService;
import com.lapangin.service.PembayaranService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Admin tab Kasir Tunai.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class KasirTunaiPanel extends JPanel {

    private final BookingService bookingService;
    private final PembayaranService pembayaranService;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField txtTanggal;
    private final JTextField txtUangDiterima;

    private final JLabel lblTotal;
    private final JLabel lblKembalian;

    private final JButton btnHitung;
    private final JButton btnSimpan;
    private final JButton btnRefresh;

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemproses = false;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    public KasirTunaiPanel() {

        super(new BorderLayout(10, 10));

        // Inisialisasi service
        ApiClient api = new ApiClient();

        bookingService = new BookingService(api);
        pembayaranService = new PembayaranService(api);

        // Membuat tabel booking
        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID Booking",
                    "Penyewa",
                    "Lapangan",
                    "Tanggal",
                    "Jam",
                    "Durasi",
                    "Total"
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

        table.setRowHeight(25);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Panel pemilihan tanggal booking
        JPanel panelAtas = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        txtTanggal = new JTextField(
                LocalDate.now().toString(), 10
        );

        txtTanggal.setToolTipText("Format: YYYY-MM-DD");

        btnRefresh = new JButton("Muat Ulang");

        panelAtas.add(new JLabel("Tanggal Booking:"));
        panelAtas.add(txtTanggal);
        panelAtas.add(btnRefresh);

        add(panelAtas, BorderLayout.NORTH);

        // Panel pembayaran
        JPanel panelPembayaran = new JPanel(
                new GridLayout(4, 2, 8, 8)
        );

        txtUangDiterima = new JTextField();

        lblTotal = new JLabel("Rp0");
        lblKembalian = new JLabel("Rp0");

        panelPembayaran.add(
                new JLabel("Total Pembayaran")
        );
        panelPembayaran.add(lblTotal);

        panelPembayaran.add(
                new JLabel("Uang Diterima")
        );
        panelPembayaran.add(txtUangDiterima);

        panelPembayaran.add(
                new JLabel("Kembalian")
        );
        panelPembayaran.add(lblKembalian);

        btnHitung = new JButton("Hitung Kembalian");
        btnSimpan = new JButton("Simpan Pembayaran");

        panelPembayaran.add(btnHitung);
        panelPembayaran.add(btnSimpan);

        add(panelPembayaran, BorderLayout.SOUTH);

        // Event tombol
        btnRefresh.addActionListener(
                e -> muatBooking()
        );

        txtTanggal.addActionListener(
                e -> muatBooking()
        );

        btnHitung.addActionListener(
                e -> hitungKembalian()
        );

        btnSimpan.addActionListener(
                e -> simpanPembayaran()
        );

        // Event pemilihan booking
        table.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                tampilkanTotalBooking();
                perbaruiTombol();
            }
        });

        perbaruiTombol();

        // Memuat booking ketika panel dibuka
        muatBooking();
    }

    /**
     * Mengatur kondisi tombol selama proses berlangsung.
     */
    private void perbaruiTombol() {

        Booking booking = getBookingTerpilih();

        boolean bisaDiproses =
                !sedangMemproses
                && booking != null
                && booking.getStatus()
                == StatusBooking.MENUNGGU_BAYAR;

        btnHitung.setEnabled(bisaDiproses);
        btnSimpan.setEnabled(bisaDiproses);
        txtUangDiterima.setEnabled(bisaDiproses);

        btnRefresh.setEnabled(!sedangMemproses);
        txtTanggal.setEnabled(!sedangMemproses);
        table.setEnabled(!sedangMemproses);
    }

    /**
     * Mengambil booking berdasarkan tanggal.
     * Hanya booking MENUNGGU_BAYAR yang ditampilkan.
     */
    private void muatBooking() {

        if (sedangMemproses) {
            return;
        }

        LocalDate tanggal;

        try {

            tanggal = LocalDate.parse(
                    txtTanggal.getText().trim()
            );

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal harus YYYY-MM-DD.",
                    "Tanggal Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        sedangMemproses = true;

        table.clearSelection();
        tableModel.setRowCount(0);
        daftarBooking.clear();

        kosongkanPembayaran();

        btnRefresh.setText("Memuat...");
        perbaruiTombol();

        new SwingWorker<List<Booking>, Void>() {

            @Override
            protected List<Booking> doInBackground()
                    throws Exception {

                return bookingService.getSemua(tanggal);
            }

            @Override
            protected void done() {

                try {

                    List<Booking> semuaBooking = get();

                    for (Booking booking : semuaBooking) {

                        if (booking.getStatus()
                                == StatusBooking.MENUNGGU_BAYAR) {

                            daftarBooking.add(booking);

                            tableModel.addRow(new Object[]{

                                booking.getId(),

                                booking.getPenyewa().getNama(),

                                booking.getLapangan().getNama(),

                                booking.getTanggal(),

                                String.format(
                                        "%02d:00 - %02d:00",
                                        booking.getJamMulai(),
                                        booking.getJamSelesai()
                                ),

                                booking.getDurasi() + " jam",

                                rupiah.format(
                                        booking.getTotal()
                                )
                            });
                        }
                    }

                } catch (Exception ex) {

                    table.clearSelection();
                    tableModel.setRowCount(0);
                    daftarBooking.clear();

                    JOptionPane.showMessageDialog(
                            KasirTunaiPanel.this,
                            "Gagal mengambil data booking:\n"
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
     * Menampilkan total booking yang dipilih.
     */
    private void tampilkanTotalBooking() {

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            kosongkanPembayaran();
            return;
        }

        lblTotal.setText(
                rupiah.format(booking.getTotal())
        );

        txtUangDiterima.setText("");
        lblKembalian.setText("Rp0");
    }

    /**
     * Memvalidasi nominal uang yang diterima.
     */
    private double ambilUangDiterima()
            throws NumberFormatException {

        String input =
                txtUangDiterima.getText().trim();

        // Maksimal 8 digit dan 2 angka desimal
        if (!input.matches(
                "[0-9]{1,8}([.][0-9]{1,2})?")) {

            throw new NumberFormatException(
                    "Nominal uang tidak valid."
            );
        }

        double uang = Double.parseDouble(input);

        return uang;
    }

    /**
     * Menghitung kembalian pembayaran tunai.
     */
    private void hitungKembalian() {

        if (sedangMemproses) {
            return;
        }

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih booking terlebih dahulu."
            );

            return;
        }

        try {

            double uang = ambilUangDiterima();

            double total = booking.getTotal();

            if (uang < total) {

                double kurang = total - uang;

                lblKembalian.setText(
                        "Uang kurang "
                        + rupiah.format(kurang)
                );

            } else {

                double kembalian = uang - total;

                lblKembalian.setText(
                        rupiah.format(kembalian)
                );
            }

        } catch (NumberFormatException ex) {

            lblKembalian.setText("Rp0");

            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nominal uang yang valid.\n"
                    + "Contoh: 250000",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Menyimpan pembayaran tunai.
     */
    private void simpanPembayaran() {

        if (sedangMemproses) {
            return;
        }

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih booking terlebih dahulu."
            );

            return;
        }

        // Validasi status booking
        if (booking.getStatus()
                != StatusBooking.MENUNGGU_BAYAR) {

            JOptionPane.showMessageDialog(
                    this,
                    "Booking ini tidak dapat dibayar."
            );

            return;
        }

        double uang;

        try {

            uang = ambilUangDiterima();

        } catch (NumberFormatException ex) {

            lblKembalian.setText("Rp0");

            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nominal uang yang valid.\n"
                    + "Contoh: 250000",
                    "Input Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        double total = booking.getTotal();

        // Menolak pembayaran jika uang kurang
        if (uang < total) {

            double kurang = total - uang;

            lblKembalian.setText(
                    "Uang kurang "
                    + rupiah.format(kurang)
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Uang kurang "
                    + rupiah.format(kurang),
                    "Pembayaran Ditolak",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        double kembalian = uang - total;

        lblKembalian.setText(
                rupiah.format(kembalian)
        );

        // Konfirmasi sebelum pembayaran disimpan
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Total pembayaran: "
                + rupiah.format(total)
                + "\nUang diterima: "
                + rupiah.format(uang)
                + "\nKembalian: "
                + rupiah.format(kembalian)
                + "\n\nSimpan pembayaran ini?",
                "Konfirmasi Pembayaran",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        sedangMemproses = true;

        btnSimpan.setText("Menyimpan...");

        perbaruiTombol();

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                Tunai tunai = new Tunai(uang);

                return pembayaranService.bayar(
                        booking,
                        tunai
                );
            }

            @Override
            protected void done() {

                try {

                    boolean berhasil = get();

                    if (berhasil) {

                        JOptionPane.showMessageDialog(
                                KasirTunaiPanel.this,
                                "Pembayaran tunai berhasil."
                                + "\nStatus: LUNAS"
                                + "\nKembalian: "
                                + rupiah.format(kembalian),
                                "Pembayaran Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                KasirTunaiPanel.this,
                                "Pembayaran gagal diproses.",
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            KasirTunaiPanel.this,
                            "Terjadi kesalahan:\n"
                            + ApiException.pesanUntuk(ex.getCause()),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    sedangMemproses = false;

                    btnSimpan.setText(
                            "Simpan Pembayaran"
                    );

                    perbaruiTombol();

                    // Sinkronisasi kembali dengan database
                    muatBooking();
                }
            }

        }.execute();
    }

    /**
     * Mengosongkan informasi pembayaran.
     */
    private void kosongkanPembayaran() {

        txtUangDiterima.setText("");
        lblTotal.setText("Rp0");
        lblKembalian.setText("Rp0");
    }

    /**
     * Mengambil objek booking yang dipilih.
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