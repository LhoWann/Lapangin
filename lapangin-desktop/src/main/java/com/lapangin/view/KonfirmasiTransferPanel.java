package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.Transfer;
import com.lapangin.model.StatusBooking;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.PembayaranService;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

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

/**
 * Admin tab Konfirmasi Transfer.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class KonfirmasiTransferPanel extends JPanel {

    private static final int KOLOM_TOTAL = 5;

    private final PembayaranService pembayaranService;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JButton btnTerima;
    private final JButton btnTolak;
    private final JButton btnRefresh;

    private final List<Booking> daftarBooking =
            new ArrayList<>();

    private boolean sedangMemproses = false;

    private final JLabel lblInfo = new JLabel(" ");

    public KonfirmasiTransferPanel() {

        super(new BorderLayout(0, 10));

        setBorder(BorderFactory.createEmptyBorder(Tema.JARAK, Tema.JARAK, Tema.JARAK, Tema.JARAK));

        pembayaranService =
                new PembayaranService(new ApiClient());

        // Membuat model tabel
        tableModel = new DefaultTableModel(
                new Object[]{
                    "ID",
                    "Penyewa",
                    "Lapangan",
                    "Tanggal",
                    "Jam",
                    "Total",
                    "Bank",
                    "No. Referensi"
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

        table.setAutoCreateRowSorter(true);

        Tema.gayaTabel(table);
        Tema.rataKanan(table, KOLOM_TOTAL);
        Tema.aturLebar(table, 50, 140, 120, 110, 130, 110, 80, 200);
        table.getColumnModel().getColumn(0).setMaxWidth(60);

        add(Tema.gulir(table), BorderLayout.CENTER);

        // Panel tombol
        btnRefresh = new JButton("Muat ulang");
        btnTerima = new JButton("Terima");
        btnTolak = new JButton("Tolak");

        Tema.utama(btnTerima);
        Tema.bahaya(btnTolak);
        lblInfo.setForeground(Tema.MUTED_FOREGROUND);

        JPanel panelTombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );

        panelTombol.setOpaque(false);
        panelTombol.add(btnTolak);
        panelTombol.add(btnTerima);

        JPanel atas = new JPanel(new BorderLayout());

        atas.setOpaque(false);
        atas.add(new JLabel("Transfer yang menunggu konfirmasi"), BorderLayout.WEST);
        atas.add(btnRefresh, BorderLayout.EAST);

        JPanel bawah = new JPanel(new BorderLayout(Tema.JARAK, 0));

        bawah.setOpaque(false);
        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(panelTombol, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(bawah, BorderLayout.SOUTH);

        // Event tombol
        btnRefresh.addActionListener(
                e -> muatData()
        );

        btnTerima.addActionListener(
                e -> prosesKonfirmasi(true)
        );

        btnTolak.addActionListener(
                e -> prosesKonfirmasi(false)
        );

        // Memperbarui tombol ketika booking dipilih
        table.getSelectionModel()
                .addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                perbaruiTombol();
            }
        });

        perbaruiTombol();

        // Memuat data ketika panel dibuka
        muatData();
    }

    /**
     * Mengatur kondisi tombol berdasarkan booking
     * yang dipilih dan proses yang sedang berlangsung.
     */
    private void perbaruiTombol() {

        Booking booking = getBookingTerpilih();

        boolean bisaDiproses =
                !sedangMemproses
                && booking != null
                && booking.getStatus()
                == StatusBooking.MENUNGGU_KONFIRMASI;

        btnTerima.setEnabled(bisaDiproses);
        btnTolak.setEnabled(bisaDiproses);

        btnRefresh.setEnabled(!sedangMemproses);
        table.setEnabled(!sedangMemproses);
    }

    /**
     * Mengambil daftar pembayaran transfer
     * yang menunggu konfirmasi admin.
     */
    private void muatData() {

        if (sedangMemproses) {
            return;
        }

        sedangMemproses = true;

        table.clearSelection();
        tableModel.setRowCount(0);
        daftarBooking.clear();

        btnRefresh.setText("Memproses...");
        lblInfo.setText(" ");

        perbaruiTombol();

        new SwingWorker<List<Booking>, Void>() {

            @Override
            protected List<Booking> doInBackground()
                    throws Exception {

                return pembayaranService
                        .getMenungguKonfirmasi();
            }

            @Override
            protected void done() {

                try {

                    List<Booking> hasil = get();

                    for (Booking booking : hasil) {

                        // Hanya menampilkan booking
                        // yang menunggu konfirmasi
                        if (booking.getStatus()
                                != StatusBooking
                                        .MENUNGGU_KONFIRMASI) {

                            continue;
                        }

                        String namaPenyewa =
                                booking.getPenyewa() != null
                                ? booking.getPenyewa()
                                        .getNama()
                                : "-";

                        String namaLapangan =
                                booking.getLapangan() != null
                                ? booking.getLapangan()
                                        .getNama()
                                : "-";

                        String tanggal =
                                booking.getTanggal() != null
                                ? FormatIndonesia.tanggalSingkat(
                                        booking.getTanggal())
                                : "-";

                        String jam = FormatIndonesia.rentangJam(
                                booking.getJamMulai(),
                                booking.getJamSelesai()
                        );

                        Transfer transfer =
                                pembayaranService
                                        .getTransfer(booking);

                        daftarBooking.add(booking);

                        tableModel.addRow(new Object[]{

                            booking.getId(),

                            namaPenyewa,

                            namaLapangan,

                            tanggal,

                            jam,

                            FormatIndonesia.rupiah(
                                    booking.getTotal()
                            ),

                            transfer != null
                            ? transfer.getNamaBank()
                            : "-",

                            transfer != null
                            ? transfer.getNoReferensi()
                            : "-"
                        });
                    }

                    lblInfo.setText(
                            daftarBooking.isEmpty()
                                    ? "Tidak ada transfer yang menunggu konfirmasi."
                                    : "Pilih satu transfer, lalu Terima atau Tolak."
                    );

                } catch (Exception ex) {

                    table.clearSelection();
                    tableModel.setRowCount(0);
                    daftarBooking.clear();

                    JOptionPane.showMessageDialog(
                            KonfirmasiTransferPanel.this,
                            "Gagal mengambil data pembayaran:\n"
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
     * Memproses penerimaan atau penolakan transfer.
     */
    private void prosesKonfirmasi(boolean terima) {

        if (sedangMemproses) {
            return;
        }

        Booking booking = getBookingTerpilih();

        if (booking == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih pembayaran terlebih dahulu."
            );

            return;
        }

        // Validasi status booking
        if (booking.getStatus()
                != StatusBooking.MENUNGGU_KONFIRMASI) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pembayaran ini tidak dapat diproses.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Transfer transfer =
                pembayaranService.getTransfer(booking);

        if (transfer == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Data transfer tidak ditemukan.",
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );

            muatData();
            return;
        }

        String aksi =
                terima ? "menerima" : "menolak";

        String statusBaru = (terima
                ? StatusBooking.LUNAS
                : StatusBooking.MENUNGGU_BAYAR).getLabel();

        // Menampilkan detail sebelum konfirmasi
        int pilihan = JOptionPane.showConfirmDialog(
                this,

                "ID Booking: " + booking.getId()
                + "\nNama Bank: "
                + transfer.getNamaBank()
                + "\nNo. Referensi: "
                + transfer.getNoReferensi()
                + "\nTotal: "
                + FormatIndonesia.rupiah(booking.getTotal())
                + "\n\nApakah kamu yakin ingin "
                + aksi + " pembayaran ini?"
                + "\nStatus booking akan menjadi "
                + statusBaru + ".",

                "Konfirmasi Pembayaran",

                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        sedangMemproses = true;

        if (terima) {
            btnTerima.setText("Memproses...");
        } else {
            btnTolak.setText("Memproses...");
        }

        perbaruiTombol();

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground()
                    throws Exception {

                return pembayaranService.konfirmasi(
                        booking,
                        terima
                );
            }

            @Override
            protected void done() {

                try {

                    boolean berhasil = get();

                    if (berhasil && terima) {

                        new StrukDialog(
                                SwingUtilities.getWindowAncestor(
                                        KonfirmasiTransferPanel.this
                                ),
                                booking,
                                transfer
                        ).setVisible(true);

                    } else if (berhasil) {

                        JOptionPane.showMessageDialog(
                                KonfirmasiTransferPanel.this,
                                "Pembayaran transfer berhasil ditolak."
                                + "\nStatus booking: "
                                + StatusBooking.MENUNGGU_BAYAR.getLabel()
                                + "\nPenyewa dapat melakukan "
                                + "pembayaran ulang.",
                                "Konfirmasi Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                KonfirmasiTransferPanel.this,
                                "Pembayaran gagal diproses.",
                                "Kesalahan",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            KonfirmasiTransferPanel.this,
                            "Terjadi kesalahan:\n"
                            + ApiException.pesanUntuk(ex.getCause()),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    sedangMemproses = false;

                    btnTerima.setText("Terima");
                    btnTolak.setText("Tolak");

                    // Memuat ulang data dari database
                    muatData();
                }
            }

        }.execute();
    }

    /**
     * Mengambil objek booking dari baris yang dipilih.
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