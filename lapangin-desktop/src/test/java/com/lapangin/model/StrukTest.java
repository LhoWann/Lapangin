package com.lapangin.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Receipt text of a paid booking (PRD F4.4): court, date, hours, total and payment method.
 */
class StrukTest {
    private static final Lapangan FUTSAL_A = new LapanganFutsal(1, "Futsal A", 100000, true, "Sintetis");

    private static Booking booking(Penyewa penyewa) {
        return new Booking(12, penyewa, FUTSAL_A, LocalDate.of(2026, 12, 19), 10, 2, 200000, StatusBooking.LUNAS);
    }

    @Test
    void strukTunaiMemuatDataBookingUangDanKembalian() {
        Penyewa andi = new Penyewa(2, "Andi", "andi23", "081234567890");

        String teks = new Struk(booking(andi), new Tunai(250000)).getTeks();

        assertTrue(teks.contains("Andi"));
        assertTrue(teks.contains("Lapangan      : Futsal A"));
        assertTrue(teks.contains("Sabtu, 19 Des 2026"));
        assertTrue(teks.contains("10.00-12.00 (2 jam)"));
        assertTrue(teks.contains("Rp200.000"));
        assertTrue(teks.contains("Tunai"));
        assertTrue(teks.contains("Rp250.000"));
        assertTrue(teks.contains("Rp50.000"));
        assertTrue(teks.contains("LUNAS"));
    }

    @Test
    void strukTransferMemuatBankDanReferensiTanpaUangTunai() {
        String teks = new Struk(booking(null), new Transfer("BCA", "REF123456")).getTeks();

        assertTrue(teks.contains("Transfer"));
        assertTrue(teks.contains("BCA"));
        assertTrue(teks.contains("REF123456"));
        assertFalse(teks.contains("Uang diterima"));
        assertFalse(teks.contains("Kembalian"));
    }

    @Test
    void namaPenyewaKosongTidakDitampilkan() {
        Penyewa tanpaNama = new Penyewa(2, "", "", "");

        assertFalse(new Struk(booking(tanpaNama), new Tunai(200000)).getTeks().contains("Penyewa"));
        assertFalse(new Struk(booking(null), new Tunai(200000)).getTeks().contains("Penyewa"));
    }
}