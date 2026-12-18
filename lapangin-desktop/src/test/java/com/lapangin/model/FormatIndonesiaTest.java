package com.lapangin.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * The display formats given in PRD 12.5: Rp220.000, Kamis, 05 Nov 2026 and 17.00-19.00.
 */
class FormatIndonesiaTest {

    @Test
    void rupiahMemakaiTitikPemisahRibuanTanpaDesimal() {
        assertEquals("Rp220.000", FormatIndonesia.rupiah(220000));
        assertEquals("Rp1.500.000", FormatIndonesia.rupiah(1500000));
        assertEquals("Rp0", FormatIndonesia.rupiah(0));
    }

    @Test
    void tanggalPanjangMemuatNamaHariDanBulanIndonesia() {
        assertEquals("Kamis, 05 Nov 2026", FormatIndonesia.tanggal(LocalDate.of(2026, 11, 5)));
        assertEquals("Rabu, 05 Agu 2026", FormatIndonesia.tanggal(LocalDate.of(2026, 8, 5)));
    }

    @Test
    void tanggalSingkatUntukKolomTabel() {
        assertEquals("05/11/2026", FormatIndonesia.tanggalSingkat(LocalDate.of(2026, 11, 5)));
    }

    @Test
    void jamDanRentangJamMemakaiTitik() {
        assertEquals("08.00", FormatIndonesia.jam(8));
        assertEquals("17.00-19.00", FormatIndonesia.rentangJam(17, 19));
    }

    @Test
    void labelStatusUntukLayarSedangkanNamaTetapNilaiDatabase() {
        assertEquals("Menunggu bayar", StatusBooking.MENUNGGU_BAYAR.getLabel());
        assertEquals("Menunggu konfirmasi", StatusBooking.MENUNGGU_KONFIRMASI.getLabel());
        assertEquals("LUNAS", StatusBooking.LUNAS.getLabel());
        assertEquals("Dibatalkan", StatusBooking.DIBATALKAN.getLabel());
        assertEquals(StatusBooking.MENUNGGU_BAYAR, StatusBooking.valueOf("MENUNGGU_BAYAR"));
    }
}