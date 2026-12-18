package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.StatusBooking;
import com.lapangin.model.Tunai;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.BookingService;
import com.lapangin.service.PembayaranService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Admin tab Kasir Tunai (PRD F4.3): pick an unpaid booking, enter the cash received, see the change, save.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class KasirTunaiPanel extends JPanel {

    private static final int KOLOM_TOTAL = 6;
    private static final String TOMBOL_SIMPAN = "Simpan pembayaran";

    private final BookingService bookingService;
    private final PembayaranService pembayaranService;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JComboBox<LocalDate> cmbTanggal = Tema.pilihanTanggal(7);
    private final JTextField txtUangDiterima = new JTextField(14);

    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblKembalian = new JLabel("-");
    private final JLabel lblError = new JLabel(" ");
    private final JLabel lblInfo = new JLabel(" ");

    private final JButton btnHitung = new JButton("Hitung kembalian");
    private final JButton btnSimpan = new JButton(TOMBOL_SIMPAN);
    private final JButton btnRefresh = new JButton("Muat ulang");

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemproses = false;

    public KasirTunaiPanel() {

        super(new BorderLayout(0, 10));

        setBorder(BorderFactory.createEmptyBorder(Tema.JARAK, Tema.JARAK, Tema.JARAK, Tema.JARAK));

        // Inisialisasi service
        ApiClient api = new ApiClient();

        bookingService = new BookingService(api);
        pembayaranService = new PembayaranService(api);

        // Membuat tabel booking
        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID",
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

        Tema.gayaTabel(table);
        Tema.rataKanan(table, KOLOM_TOTAL);
        Tema.aturLebar(table, 50, 170, 130, 110, 130, 80, 120);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        add(Tema.gulir(table), BorderLayout.CENTER);

        add(buatPanelAtas(), BorderLayout.NORTH);
        add(buatPanelBawah(), BorderLayout.SOUTH);

        // Event tombol
        btnRefresh.addActionListener(
                e -> muatBooking()
        );

        cmbTanggal.addActionListener(
                e -> muatBooking()
        );

        btnHitung.addActionListener(
                e -> hitungKembalian()
        );

        txtUangDiterima.addActionListener(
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

    private JPanel buatPanelAtas() {

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        kiri.setOpaque(false);
        kiri.add(new JLabel("Tanggal booking:"));
        kiri.add(cmbTanggal);

        JPanel atas = new JPanel(new BorderLayout());

        atas.setOpaque(false);
        atas.add(kiri, BorderLayout.WEST);
        atas.add(btnRefresh, BorderLayout.EAST);

        return atas;
    }

    private JPanel buatPanelBawah() {

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        lblKembalian.setFont(lblKembalian.getFont().deriveFont(Font.BOLD, 18f));
        lblError.setForeground(Tema.ERROR_TEKS);
        lblInfo.setForeground(Tema.MUTED_FOREGROUND);
        lblInfo.setVerticalAlignment(SwingConstants.TOP);
        Tema.utama(btnSimpan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        tombol.setOpaque(false);
        tombol.add(btnHitung);
        tombol.add(btnSimpan);

        FormPanel kartu = new FormPanel();

        kartu.setBackground(Tema.CARD);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDER),
                BorderFactory.createEmptyBorder(8, 12, 12, 12)));
        kartu.tambahBaris("Total pembayaran", lblTotal);
        kartu.tambahBaris("Uang diterima", txtUangDiterima);
        kartu.tambahError(lblError);
        kartu.tambahBaris("Kembalian", lblKembalian);
        kartu.tambahPenuh(tombol, 12);

        JPanel bawah = new JPanel(new BorderLayout(Tema.JARAK, 0));

        bawah.setOpaque(false);
        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(kartu, BorderLayout.EAST);

        return bawah;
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
        cmbTanggal.setEnabled(!sedangMemproses);
        table.setEnabled(!sedangMemproses);
    }

    /**
     * Mengambil booking berdasarkan tanggal.
     * Hanya booking MENUNGGU_BAYAR yang ditampilkan.
     */
    private void muatBooking() {

        LocalDate tanggal = (LocalDate) cmbTanggal.getSelectedItem();

        if (sedangMemproses || tanggal == null) {
            return;
        }

        sedangMemproses = true;

        table.clearSelection();
        tableModel.setRowCount(0);
        daftarBooking.clear();

        kosongkanPembayaran();

        btnRefresh.setText("Memproses...");
        lblInfo.setText(" ");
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

                                FormatIndonesia.tanggalSingkat(
                                        booking.getTanggal()
                                ),

                                FormatIndonesia.rentangJam(
                                        booking.getJamMulai(),
                                        booking.getJamSelesai()
                                ),

                                booking.getDurasi() + " jam",

                                FormatIndonesia.rupiah(
                                        booking.getTotal()
                                )
                            });
                        }
                    }

                    lblInfo.setText(
                            daftarBooking.isEmpty()
                                    ? "Tidak ada booking yang menunggu bayar pada tanggal ini."
                                    : "Pilih booking, isi uang diterima, lalu simpan pembayaran."
                    );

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

                    btnRefresh.setText("Muat ulang");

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

        kosongkanPembayaran();

        if (booking != null) {

            lblTotal.setText(
                    FormatIndonesia.rupiah(booking.getTotal())
            );
        }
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

        return Double.parseDouble(input);
    }

    /**
     * Memeriksa uang diterima terhadap total booking dan menampilkan
     * kembalian. Kesalahan ditulis tepat di bawah kolom uang.
     */
    private OptionalDouble periksaUang(Booking booking) {

        lblError.setText(" ");
        txtUangDiterima.putClientProperty("JComponent.outline", null);
        lblKembalian.setText("-");

        double uang;

        try {

            uang = ambilUangDiterima();

        } catch (NumberFormatException ex) {

            tampilkanError("Masukkan nominal uang yang valid, contoh: 250000");

            return OptionalDouble.empty();
        }

        double total = booking.getTotal();

        if (uang < total) {

            tampilkanError(
                    "Uang kurang "
                    + FormatIndonesia.rupiah(total - uang)
            );

            return OptionalDouble.empty();
        }

        lblKembalian.setText(
                FormatIndonesia.rupiah(uang - total)
        );

        return OptionalDouble.of(uang);
    }

    private void tampilkanError(String pesan) {

        lblError.setText(pesan);
        txtUangDiterima.putClientProperty("JComponent.outline", "error");
        txtUangDiterima.requestFocusInWindow();
    }

    /**
     * Menghitung kembalian pembayaran tunai.
     */
    private void hitungKembalian() {

        Booking booking = getBookingTerpilih();

        if (sedangMemproses || booking == null) {
            return;
        }

        periksaUang(booking);
    }

    /**
     * Menyimpan pembayaran tunai.
     */
    private void simpanPembayaran() {

        Booking booking = getBookingTerpilih();

        if (sedangMemproses || booking == null) {
            return;
        }

        OptionalDouble hasil = periksaUang(booking);

        if (hasil.isEmpty()) {
            return;
        }

        double uang = hasil.getAsDouble();
        double total = booking.getTotal();

        // Konfirmasi sebelum pembayaran disimpan
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Total pembayaran: "
                + FormatIndonesia.rupiah(total)
                + "\nUang diterima: "
                + FormatIndonesia.rupiah(uang)
                + "\nKembalian: "
                + FormatIndonesia.rupiah(uang - total)
                + "\n\nSimpan pembayaran ini?",
                "Konfirmasi Pembayaran",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        sedangMemproses = true;

        btnSimpan.setText("Memproses...");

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

                        new StrukDialog(
                                SwingUtilities.getWindowAncestor(
                                        KasirTunaiPanel.this
                                ),
                                booking,
                                booking.getPembayaran()
                        ).setVisible(true);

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

                    btnSimpan.setText(TOMBOL_SIMPAN);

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
        txtUangDiterima.putClientProperty("JComponent.outline", null);
        lblTotal.setText("Rp0");
        lblKembalian.setText("-");
        lblError.setText(" ");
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