package com.lapangin.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lapangin.model.JadwalHarian.StatusSlot;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Slot states of the schedule grid (PRD F3.1): Tersedia, Terisi, Booking kamu, and hours that have passed.
 */
class JadwalHarianTest {
    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 3);
    private static final LocalDateTime SEBELUM_TANGGAL = LocalDateTime.of(2026, 12, 2, 9, 0);
    private static final LocalDateTime SIANG_HARI_ITU = LocalDateTime.of(2026, 12, 3, 14, 30);
    private static final Penyewa SAYA = new Penyewa(2, "Andi", "andi23", "081234567890");
    private static final Penyewa LAIN = new Penyewa(3, "Budi", "budi23", "081234567891");
    private static final Lapangan LAPANGAN_1 = new LapanganBadminton(1, "Badminton 1", 40000, true, 1);
    private static final Lapangan LAPANGAN_2 = new LapanganBadminton(2, "Badminton 2", 40000, true, 2);

    private static Booking booking(Penyewa penyewa, Lapangan lapangan, int jamMulai, int durasi, StatusBooking status) {
        return new Booking(1, penyewa, lapangan, TANGGAL, jamMulai, durasi, 40000.0 * durasi, status);
    }

    private static JadwalHarian jadwal(LocalDateTime sekarang, Booking... daftar) {
        return new JadwalHarian(TANGGAL, List.of(daftar), SAYA.getId(), sekarang);
    }

    @Test
    void slotTanpaBookingTersedia() {
        assertEquals(StatusSlot.TERSEDIA, jadwal(SEBELUM_TANGGAL).getStatus(LAPANGAN_1, 10));
    }

    @Test
    void bookingMenutupiSemuaJamnyaSajaDenganJamSelesaiBebas() {
        JadwalHarian jadwal = jadwal(SEBELUM_TANGGAL, booking(LAIN, LAPANGAN_1, 10, 2, StatusBooking.MENUNGGU_BAYAR));

        assertEquals(StatusSlot.TERSEDIA, jadwal.getStatus(LAPANGAN_1, 9));
        assertEquals(StatusSlot.TERISI, jadwal.getStatus(LAPANGAN_1, 10));
        assertEquals(StatusSlot.TERISI, jadwal.getStatus(LAPANGAN_1, 11));
        assertEquals(StatusSlot.TERSEDIA, jadwal.getStatus(LAPANGAN_1, 12));
    }

    @Test
    void bookingSendiriBerlabelBookingKamu() {
        JadwalHarian jadwal = jadwal(SEBELUM_TANGGAL, booking(SAYA, LAPANGAN_1, 10, 1, StatusBooking.LUNAS));

        assertEquals(StatusSlot.MILIK_SENDIRI, jadwal.getStatus(LAPANGAN_1, 10));
        assertEquals("Booking kamu", StatusSlot.MILIK_SENDIRI.toString());
    }

    @Test
    void bookingLapanganLainTidakMempengaruhi() {
        JadwalHarian jadwal = jadwal(SEBELUM_TANGGAL, booking(LAIN, LAPANGAN_1, 10, 1, StatusBooking.LUNAS));

        assertEquals(StatusSlot.TERSEDIA, jadwal.getStatus(LAPANGAN_2, 10));
    }

    @Test
    void bookingDibatalkanDiabaikan() {
        JadwalHarian jadwal = jadwal(SEBELUM_TANGGAL, booking(LAIN, LAPANGAN_1, 10, 1, StatusBooking.DIBATALKAN));

        assertEquals(StatusSlot.TERSEDIA, jadwal.getStatus(LAPANGAN_1, 10));
    }

    @Test
    void bookingTanpaDataPenyewaDianggapTerisi() {
        JadwalHarian jadwal = jadwal(SEBELUM_TANGGAL, booking(null, LAPANGAN_1, 10, 1, StatusBooking.LUNAS));

        assertEquals(StatusSlot.TERISI, jadwal.getStatus(LAPANGAN_1, 10));
    }

    @Test
    void bookingTanggalLainDiabaikan() {
        Booking besok = new Booking(1, LAIN, LAPANGAN_1, TANGGAL.plusDays(1), 10, 1, 40000, StatusBooking.LUNAS);

        assertEquals(StatusSlot.TERSEDIA, jadwal(SEBELUM_TANGGAL, besok).getStatus(LAPANGAN_1, 10));
    }

    @Test
    void jamYangSudahMulaiHariIniBerlabelLewat() {
        JadwalHarian jadwal = jadwal(SIANG_HARI_ITU);

        assertEquals(StatusSlot.LEWAT, jadwal.getStatus(LAPANGAN_1, 8));
        assertEquals(StatusSlot.LEWAT, jadwal.getStatus(LAPANGAN_1, 14));
        assertEquals(StatusSlot.TERSEDIA, jadwal.getStatus(LAPANGAN_1, 15));
    }

    @Test
    void bookingMengalahkanJamLewat() {
        JadwalHarian jadwal = jadwal(SIANG_HARI_ITU, booking(SAYA, LAPANGAN_1, 10, 1, StatusBooking.LUNAS),
                booking(LAIN, LAPANGAN_1, 11, 1, StatusBooking.LUNAS));

        assertEquals(StatusSlot.MILIK_SENDIRI, jadwal.getStatus(LAPANGAN_1, 10));
        assertEquals(StatusSlot.TERISI, jadwal.getStatus(LAPANGAN_1, 11));
    }
}