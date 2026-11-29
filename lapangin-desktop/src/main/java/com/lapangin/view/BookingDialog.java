package com.lapangin.view;

import com.lapangin.model.Lapangan;
import com.lapangin.model.Penyewa;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.JDialog;

/**
 * Booking form opened from a free slot. Owner: Nisrina Hibatullah (F3).
 */
public class BookingDialog extends JDialog {

    public BookingDialog(Window owner, Penyewa penyewa, Lapangan lapangan, LocalDate tanggal, int jamMulai) {
        super(owner, "Booking Lapangan", ModalityType.APPLICATION_MODAL);
        // TODO Nisrina:
        // 1. Tampilkan lapangan.getInfo(), tanggal, jam mulai (pakai FormPanel, contoh: RegisterFrame)
        // 2. JComboBox durasi 1-3 jam; sembunyikan pilihan yang lewat dari jam 23.00
        // 3. Tiap durasi berubah: new Booking(penyewa, lapangan, tanggal, jamMulai, durasi).getTotal() -> label total
        // 4. Tombol Booking: cek bentrokDengan() ke jadwal yang sudah dimuat, lalu BookingService.simpan() di SwingWorker
    }
}