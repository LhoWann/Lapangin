package com.lapangin.view;

import com.lapangin.model.Booking;
import com.lapangin.model.FormatIndonesia;
import com.lapangin.model.JadwalHarian;
import com.lapangin.model.JadwalHarian.StatusSlot;
import com.lapangin.model.Lapangan;
import com.lapangin.model.LapanganBasket;
import com.lapangin.model.LapanganFutsal;
import com.lapangin.model.Penyewa;
import com.lapangin.service.ApiClient;
import com.lapangin.service.ApiException;
import com.lapangin.service.BookingService;
import com.lapangin.service.LapanganService;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Schedule of one date (PRD F3.1, S3): rows are hours, columns are active courts, optionally narrowed to one sport.
 * Clicking a free slot opens the booking dialog.
 */
public class JadwalPanel extends JPanel {

    private static final String PETUNJUK = "Klik slot \"Tersedia\" untuk booking.";
    private static final String SEMUA = "Semua";
    private static final List<String> JENIS_LAPANGAN = List.of(SEMUA, "Futsal", "Badminton", "Basket");

    private final Penyewa penyewa;
    private final BookingService bookingService;
    private final LapanganService lapanganService;

    private final JComboBox<LocalDate> cmbTanggal = Tema.pilihanTanggal(7);
    private final JButton btnMuatUlang = new JButton("Muat ulang");
    private final JLabel lblInfo = new JLabel(PETUNJUK);
    private final DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model) {
        @Override
        public String getToolTipText(MouseEvent e) {
            return teksTooltip(rowAtPoint(e.getPoint()), columnAtPoint(e.getPoint()));
        }
    };

    private final List<Lapangan> kolomLapangan = new ArrayList<>();
    private LocalDate tanggalTampil;
    private DataJadwal dataTerakhir;
    private String jenisDipilih = SEMUA;
    private int hoverBaris = -1;
    private int hoverKolom = -1;

    public JadwalPanel(Penyewa penyewa) {
        super(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(Tema.JARAK, Tema.JARAK, Tema.JARAK, Tema.JARAK));

        this.penyewa = penyewa;
        ApiClient api = new ApiClient();
        this.bookingService = new BookingService(api);
        this.lapanganService = new LapanganService(api);

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.setOpaque(false);
        kiri.add(new JLabel("Tanggal:"));
        kiri.add(cmbTanggal);
        kiri.add(Box.createHorizontalStrut(16));

        ButtonGroup kelompokJenis = new ButtonGroup();
        for (String jenis : JENIS_LAPANGAN) {
            JToggleButton chip = new JToggleButton(jenis, jenis.equals(jenisDipilih));
            chip.putClientProperty("JButton.buttonType", "roundRect");
            chip.addActionListener(e -> {
                jenisDipilih = jenis;

                if (dataTerakhir != null) {
                    tampilkanJadwal(dataTerakhir);
                }
            });
            kelompokJenis.add(chip);
            kiri.add(chip);
        }

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(kiri, BorderLayout.WEST);
        atas.add(btnMuatUlang, BorderLayout.EAST);

        siapkanTabel();

        lblInfo.setForeground(Tema.MUTED_FOREGROUND);
        JPanel bawah = new JPanel(new BorderLayout(Tema.JARAK, 0));
        bawah.setOpaque(false);
        bawah.add(lblInfo, BorderLayout.CENTER);
        bawah.add(buatLegenda(), BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(Tema.gulir(tabel), BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        btnMuatUlang.addActionListener(e -> muatJadwal());
        cmbTanggal.addActionListener(e -> muatJadwal());

        muatJadwal();
    }

    private void siapkanTabel() {
        Tema.gayaTabel(tabel, SwingConstants.CENTER);
        tabel.setDefaultRenderer(Object.class, new RendererSlot());
        tabel.setRowHeight(26);
        tabel.setCellSelectionEnabled(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setShowVerticalLines(true);

        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                bukaDialogBooking(tabel.rowAtPoint(e.getPoint()), tabel.columnAtPoint(e.getPoint()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                geserHover(-1, -1);
            }
        });
        tabel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                geserHover(tabel.rowAtPoint(e.getPoint()), tabel.columnAtPoint(e.getPoint()));
            }
        });

        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "booking");
        tabel.getActionMap().put("booking", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bukaDialogBooking(tabel.getSelectedRow(), tabel.getSelectedColumn());
            }
        });
    }

    private JPanel buatLegenda() {
        JPanel legenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        legenda.setOpaque(false);

        for (StatusSlot status : StatusSlot.values()) {
            legenda.add(chipLegenda(status.toString(), latar(status), teks(status)));
        }
        legenda.add(chipLegenda("Tarif malam", Tema.TARIF_MALAM, Tema.FOREGROUND));

        return legenda;
    }

    private static JLabel chipLegenda(String isi, Color warnaLatar, Color warnaTeks) {
        JLabel chip = new JLabel(isi, SwingConstants.CENTER);
        chip.setOpaque(true);
        chip.setBackground(warnaLatar);
        chip.setForeground(warnaTeks);
        chip.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Tema.BORDER),
                BorderFactory.createEmptyBorder(2, 10, 2, 10)));

        return chip;
    }

    private boolean slotTersedia(int baris, int kolom) {
        return baris >= 0 && kolom >= 1 && model.getValueAt(baris, kolom) == StatusSlot.TERSEDIA;
    }

    private void geserHover(int baris, int kolom) {
        if (baris == hoverBaris && kolom == hoverKolom) {
            return;
        }

        hoverBaris = baris;
        hoverKolom = kolom;
        tabel.setCursor(Cursor.getPredefinedCursor(slotTersedia(baris, kolom) ? Cursor.HAND_CURSOR
                : Cursor.DEFAULT_CURSOR));
        tabel.repaint();
    }

    /** Tooltip of a free slot with its hour, court detail and price, so the renter sees the price before clicking. */
    private String teksTooltip(int baris, int kolom) {
        if (!slotTersedia(baris, kolom)) {
            return null;
        }

        return rincianSlot(kolomLapangan.get(kolom - 1), JadwalHarian.JAM_BUKA + baris);
    }

    static String rincianSlot(Lapangan lapangan, int jam) {
        String detail = "";

        if (lapangan instanceof LapanganFutsal futsal) {
            detail = " (" + futsal.getJenisRumput() + ")";
        } else if (lapangan instanceof LapanganBasket basket) {
            detail = basket.isFullCourt() ? " (full court)" : " (half court)";
        }

        return FormatIndonesia.rentangJam(jam, jam + 1) + " " + lapangan.getNama() + detail + ": "
                + FormatIndonesia.rupiah(lapangan.hitungHarga(jam, 1)) + "/jam"
                + (tarifMalam(lapangan, jam) ? ", tarif malam" : "");
    }

    private static boolean tarifMalam(Lapangan lapangan, int jam) {
        return lapangan instanceof LapanganFutsal futsal && futsal.memuatTarifMalam(jam, 1);
    }

    private void muatJadwal() {
        LocalDate tanggal = (LocalDate) cmbTanggal.getSelectedItem();

        if (tanggal == null) {
            return;
        }

        btnMuatUlang.setEnabled(false);
        btnMuatUlang.setText("Memproses...");
        lblInfo.setText("Sedang memuat jadwal...");
        lblInfo.setForeground(Tema.MUTED_FOREGROUND);
        model.setRowCount(0);
        kolomLapangan.clear();
        tanggalTampil = null;
        dataTerakhir = null;

        new SwingWorker<DataJadwal, Void>() {
            @Override
            protected DataJadwal doInBackground() throws Exception {
                return new DataJadwal(tanggal, lapanganService.getSemua(false), bookingService.getJadwal(tanggal));
            }

            @Override
            protected void done() {
                btnMuatUlang.setEnabled(true);
                btnMuatUlang.setText("Muat ulang");

                try {
                    DataJadwal data = get();

                    if (data.tanggal().equals(cmbTanggal.getSelectedItem())) {
                        tampilkanJadwal(data);
                    }
                } catch (Exception ex) {
                    lblInfo.setText("Gagal memuat jadwal.");
                    JOptionPane.showMessageDialog(JadwalPanel.this, ApiException.pesanUntuk(ex.getCause()), "Kesalahan",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void tampilkanJadwal(DataJadwal data) {
        dataTerakhir = data;

        JadwalHarian jadwal = new JadwalHarian(data.tanggal(), data.daftarBooking(), penyewa.getId(),
                LocalDateTime.now(JadwalHarian.ZONA_WAKTU));
        List<Lapangan> daftarLapangan = data.daftarLapangan().stream()
                .filter(lapangan -> jenisDipilih.equals(SEMUA) || lapangan.getJenis().equals(jenisDipilih))
                .toList();

        Object[] judulKolom = new Object[daftarLapangan.size() + 1];
        judulKolom[0] = "Jam";
        for (int i = 0; i < daftarLapangan.size(); i++) {
            judulKolom[i + 1] = daftarLapangan.get(i).getNama();
        }

        int jumlahJam = JadwalHarian.JAM_TERAKHIR - JadwalHarian.JAM_BUKA + 1;
        Object[][] isiTabel = new Object[jumlahJam][judulKolom.length];

        for (int baris = 0; baris < jumlahJam; baris++) {
            int jam = JadwalHarian.JAM_BUKA + baris;
            isiTabel[baris][0] = FormatIndonesia.jam(jam);

            for (int i = 0; i < daftarLapangan.size(); i++) {
                isiTabel[baris][i + 1] = jadwal.getStatus(daftarLapangan.get(i), jam);
            }
        }

        model.setDataVector(isiTabel, judulKolom);
        tabel.getColumnModel().getColumn(0).setMaxWidth(80);

        kolomLapangan.clear();
        kolomLapangan.addAll(daftarLapangan);
        tanggalTampil = data.tanggal();

        String kosong = jenisDipilih.equals(SEMUA) ? "Belum ada lapangan aktif."
                : "Belum ada lapangan " + jenisDipilih + " yang aktif.";
        beriInfo(kolomLapangan.isEmpty() ? kosong : PETUNJUK, false);
    }

    /** Opens the booking dialog for a free slot; any other slot only explains itself in the status line. */
    private void bukaDialogBooking(int baris, int kolom) {
        if (baris < 0 || kolom < 1 || tanggalTampil == null) {
            return;
        }

        int jam = JadwalHarian.JAM_BUKA + baris;
        Lapangan lapangan = kolomLapangan.get(kolom - 1);
        StatusSlot status = (StatusSlot) model.getValueAt(baris, kolom);
        String slot = lapangan.getNama() + " " + FormatIndonesia.jam(jam);

        switch (status) {
            case TERISI -> beriInfo(slot + " sudah terisi. Pilih slot Tersedia.", true);
            case MILIK_SENDIRI -> beriInfo(slot + " adalah booking kamu. Lihat detailnya di tab Riwayat.", false);
            case LEWAT -> beriInfo(slot + " sudah lewat. Pilih jam berikutnya.", true);
            case TERSEDIA -> {
                beriInfo(PETUNJUK, false);

                Window pemilik = SwingUtilities.getWindowAncestor(this);
                BookingDialog dialog = new BookingDialog(pemilik, penyewa, lapangan, tanggalTampil, jam);
                dialog.setLocationRelativeTo(this);
                dialog.setVisible(true);

                muatJadwal();
            }
        }
    }

    private void beriInfo(String pesan, boolean peringatan) {
        lblInfo.setText(pesan);
        lblInfo.setForeground(peringatan ? Tema.ERROR_TEKS : Tema.MUTED_FOREGROUND);
    }

    private static Color latar(StatusSlot status) {
        return switch (status) {
            case TERSEDIA -> Tema.CARD;
            case TERISI, LEWAT -> Tema.MUTED;
            case MILIK_SENDIRI -> Tema.PRIMARY;
        };
    }

    private static Color teks(StatusSlot status) {
        return switch (status) {
            case TERSEDIA -> Tema.FOREGROUND;
            case TERISI, LEWAT -> Tema.MUTED_FOREGROUND;
            case MILIK_SENDIRI -> Tema.ON_PRIMARY;
        };
    }

    private record DataJadwal(LocalDate tanggal, List<Lapangan> daftarLapangan, List<Booking> daftarBooking) {
    }

    /**
     * Colors a slot by its status (PRD 12.1); a chosen slot is green, a free slot under the mouse is blue and a free
     * slot with the evening rate is amber and says "malam".
     */
    private final class RendererSlot extends DefaultTableCellRenderer {

        /** Narrower than the default cell margin so "Tersedia (malam)" fits at the smallest window width. */
        private final Border isiSlot = BorderFactory.createEmptyBorder(0, 6, 0, 6);

        RendererSlot() {
            setHorizontalAlignment(CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih, boolean fokus,
                int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, false, false, baris, kolom);
            setBorder(isiSlot);
            setFont(getFont().deriveFont(Font.PLAIN));

            if (!(nilai instanceof StatusSlot status)) {
                setBackground(Tema.MUTED);
                setForeground(Tema.FOREGROUND);
                setFont(getFont().deriveFont(Font.BOLD));

                return this;
            }

            boolean bisaDipesan = status == StatusSlot.TERSEDIA;
            boolean malam = bisaDipesan && tarifMalam(kolomLapangan.get(kolom - 1), JadwalHarian.JAM_BUKA + baris);

            if (malam) {
                setText(status + " (malam)");
            }

            if (dipilih) {
                setBackground(Tema.ACCENT);
                setForeground(Tema.ON_ACCENT);
            } else if (bisaDipesan && baris == hoverBaris && kolom == hoverKolom) {
                setBackground(Tema.SECONDARY);
                setForeground(Tema.ON_PRIMARY);
            } else {
                setBackground(malam ? Tema.TARIF_MALAM : latar(status));
                setForeground(teks(status));
            }

            if (status == StatusSlot.MILIK_SENDIRI) {
                setFont(getFont().deriveFont(Font.BOLD));
            }

            return this;
        }
    }
}