package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.Transfer;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.PembayaranService;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/**
 * Transfer payment dialog (PRD F4.1, S5): the renter picks a bank and types the transfer reference number.
 */
public class PembayaranTransferDialog extends JDialog {

    private static final String PILIH_BANK = "Pilih bank";
    private static final int MIN_PANJANG_REFERENSI = 6;

    private final Booking booking;

    private final JComboBox<String> comboBank = new JComboBox<>(new String[]{
        PILIH_BANK, "BCA", "BRI", "BNI", "Mandiri", "BSI", "Lainnya"
    });
    private final JTextField txtNoReferensi = new JTextField(20);
    private final JLabel lblErrorBank = new JLabel(" ");
    private final JLabel lblErrorReferensi = new JLabel(" ");
    private final JButton btnKirim = new JButton("Kirim");
    private final JButton btnBatal = new JButton("Batal");

    public PembayaranTransferDialog(Window owner, Booking booking) {
        super(owner, "Bayar via Transfer", ModalityType.APPLICATION_MODAL);

        this.booking = booking;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel lblTotal = new JLabel(FormatIndonesia.rupiah(booking.getTotal()));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));

        JLabel lblJudul = new JLabel("Ringkasan booking");
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD));

        lblErrorBank.setForeground(Tema.ERROR_TEKS);
        lblErrorReferensi.setForeground(Tema.ERROR_TEKS);
        Tema.utama(btnKirim);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.add(btnBatal);
        panelTombol.add(btnKirim);

        FormPanel form = new FormPanel();
        form.tambahPenuh(lblJudul, 0);
        form.tambahBaris("ID booking", new JLabel(String.valueOf(booking.getId())));
        form.tambahBaris("Lapangan", new JLabel(booking.getLapangan().getNama()));
        form.tambahBaris("Tanggal", new JLabel(FormatIndonesia.tanggal(booking.getTanggal())));
        form.tambahBaris("Jam", new JLabel(FormatIndonesia.rentangJam(booking.getJamMulai(), booking.getJamSelesai())
                + " (" + booking.getDurasi() + " jam)"));
        form.tambahBaris("Total", lblTotal);
        form.tambahPenuh(new JSeparator(), 12);
        form.tambahBaris("Nama bank", comboBank);
        form.tambahError(lblErrorBank);
        form.tambahBaris("No. referensi", txtNoReferensi);
        form.tambahError(lblErrorReferensi);
        form.tambahPenuh(panelTombol, 10);
        setContentPane(form);

        btnKirim.addActionListener(e -> kirimPembayaran());
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnKirim);

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * Memvalidasi input dan mengirim pembayaran melalui PembayaranService.
     */
    private void kirimPembayaran() {

        String bank = (String) comboBank.getSelectedItem();
        String noReferensi = txtNoReferensi.getText().trim();

        boolean bankKosong = bank == null || PILIH_BANK.equals(bank);
        boolean referensiPendek = noReferensi.length() < MIN_PANJANG_REFERENSI;

        tampilkanError(lblErrorBank, comboBank, bankKosong ? "Pilih bank terlebih dahulu" : null);
        tampilkanError(lblErrorReferensi, txtNoReferensi,
                referensiPendek ? "Nomor referensi minimal " + MIN_PANJANG_REFERENSI + " karakter" : null);

        if (bankKosong) {
            comboBank.requestFocusInWindow();
            return;
        }

        if (referensiPendek) {
            txtNoReferensi.requestFocusInWindow();
            return;
        }

        // Konfirmasi pembayaran
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin mengirim pembayaran?",
                "Konfirmasi Pembayaran",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        // Nonaktifkan tombol selama proses berlangsung
        btnKirim.setEnabled(false);
        btnBatal.setEnabled(false);
        btnKirim.setText("Memproses...");

        // Proses pembayaran di background
        SwingWorker<Boolean, Void> worker =
                new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                PembayaranService service =
                        new PembayaranService(new ApiClient());

                Transfer transfer =
                        new Transfer(bank, noReferensi);

                return service.bayar(booking, transfer);
            }

            @Override
            protected void done() {

                try {
                    boolean berhasil = get();

                    if (berhasil) {
                        JOptionPane.showMessageDialog(
                                PembayaranTransferDialog.this,
                                "Pembayaran berhasil dikirim.\n"
                                + "Silakan tunggu konfirmasi admin.",
                                "Pembayaran Berhasil",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dispose();

                    } else {
                        JOptionPane.showMessageDialog(
                                PembayaranTransferDialog.this,
                                "Pembayaran gagal diproses.\n"
                                + "Silakan periksa kembali data pembayaran.",
                                "Pembayaran Gagal",
                                JOptionPane.ERROR_MESSAGE
                        );

                        aktifkanTombol();
                    }

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            PembayaranTransferDialog.this,
                            "Terjadi kesalahan saat mengirim pembayaran:\n"
                            + ApiException.pesanUntuk(ex.getCause()),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );

                    aktifkanTombol();
                }
            }
        };

        worker.execute();
    }

    /**
     * Menulis error tepat di bawah field, atau menghapusnya bila pesan null.
     */
    private void tampilkanError(JLabel label, JComponent field, String pesan) {
        label.setText(pesan == null ? " " : pesan);
        field.putClientProperty("JComponent.outline", pesan == null ? null : "error");
    }

    /**
     * Mengaktifkan kembali tombol jika pembayaran gagal.
     */
    private void aktifkanTombol() {
        btnKirim.setEnabled(true);
        btnBatal.setEnabled(true);
        btnKirim.setText("Kirim");
    }
}