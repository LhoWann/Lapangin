package com.lapangin.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Cash and transfer rules from PRD section 8.
 * Unit testing fitur pembayaran (F4).
 */
class PembayaranTest {

    // ==========================================
    // PENGUJIAN PEMBAYARAN TUNAI
    // ==========================================

    @Test
    void tunaiKurangDitolak() {

        Tunai tunai = new Tunai(200000);

        assertFalse(tunai.prosesBayar(220000));
        assertEquals(0, tunai.getKembalian());
    }

    @Test
    void tunaiPasKembalianNol() {

        Tunai tunai = new Tunai(220000);

        assertTrue(tunai.prosesBayar(220000));
        assertEquals(0, tunai.getKembalian());
    }

    @Test
    void tunaiLebihMenghitungKembalian() {

        Tunai tunai = new Tunai(250000);

        assertTrue(tunai.prosesBayar(220000));
        assertEquals(30000, tunai.getKembalian());
    }

    @Test
    void tunaiNominalNegatifDitolak() {

        assertFalse(
                new Tunai(-50000).prosesBayar(220000)
        );
    }

    @Test
    void tunaiNominalTidakValidDitolak() {

        assertFalse(
                new Tunai(Double.NaN)
                        .prosesBayar(220000)
        );

        assertFalse(
                new Tunai(Double.POSITIVE_INFINITY)
                        .prosesBayar(220000)
        );
    }

    @Test
    void tunaiTotalTidakValidDitolak() {

        assertFalse(
                new Tunai(250000).prosesBayar(-220000)
        );

        assertFalse(
                new Tunai(250000).prosesBayar(Double.NaN)
        );
    }

    @Test
    void tunaiLangsungLunas() {

        Tunai tunai = new Tunai(250000);

        assertEquals("tunai", tunai.getMetode());

        assertEquals(
                StatusBooking.LUNAS,
                tunai.getStatusSetelahBayar()
        );
    }

    // ==========================================
    // PENGUJIAN PEMBAYARAN TRANSFER
    // ==========================================

    @Test
    void transferLengkapDiterima() {

        assertTrue(
                new Transfer("BCA", "TRX88120931")
                        .prosesBayar(220000)
        );
    }

    @Test
    void transferTidakLengkapDitolak() {

        assertFalse(
                new Transfer("", "TRX88120931")
                        .prosesBayar(220000)
        );

        assertFalse(
                new Transfer("BCA", "12345")
                        .prosesBayar(220000)
        );

        assertFalse(
                new Transfer("BCA", "   123   ")
                        .prosesBayar(220000)
        );
    }

    @Test
    void transferDataNullDitolak() {

        assertFalse(
                new Transfer(null, "TRX88120931")
                        .prosesBayar(220000)
        );

        assertFalse(
                new Transfer("BCA", null)
                        .prosesBayar(220000)
        );
    }

    @Test
    void transferSpasiDihapus() {

        Transfer transfer =
                new Transfer("  BCA  ", "  TRX88120931  ");

        assertEquals("BCA", transfer.getNamaBank());

        assertEquals(
                "TRX88120931",
                transfer.getNoReferensi()
        );

        assertTrue(transfer.prosesBayar(220000));
    }

    @Test
    void transferMelebihiBatasKarakterDitolak() {

        String bankPanjang =
                "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDE";

        String referensiPanjang =
                "123456789012345678901234567890"
                + "123456789012345678901";

        assertFalse(
                new Transfer(bankPanjang, "TRX88120931")
                        .prosesBayar(220000)
        );

        assertFalse(
                new Transfer("BCA", referensiPanjang)
                        .prosesBayar(220000)
        );
    }

    @Test
    void transferMenungguKonfirmasiAdmin() {

        Transfer transfer =
                new Transfer("BCA", "TRX88120931");

        assertEquals(
                "transfer",
                transfer.getMetode()
        );

        assertEquals(
                StatusBooking.MENUNGGU_KONFIRMASI,
                transfer.getStatusSetelahBayar()
        );
    }

    // ==========================================
    // PENGUJIAN PERUBAHAN STATUS BOOKING
    // ==========================================

    /**
     * Membuat booking khusus untuk unit testing.
     * Tidak terhubung dengan database.
     */
    private Booking buatBookingTesting() {

        return new Booking(
                1,
                null,
                null,
                LocalDate.now(),
                20,
                2,
                220000,
                StatusBooking.MENUNGGU_BAYAR
        );
    }

    @Test
    void bookingTunaiKurangStatusTidakBerubah() {

        Booking booking = buatBookingTesting();

        assertFalse(
                booking.bayar(new Tunai(200000))
        );

        assertEquals(
                StatusBooking.MENUNGGU_BAYAR,
                booking.getStatus()
        );

        assertNull(booking.getPembayaran());
    }

    @Test
    void bookingTunaiBerhasilMenjadiLunas() {

        Booking booking = buatBookingTesting();

        Tunai tunai = new Tunai(250000);

        assertTrue(booking.bayar(tunai));

        assertEquals(
                StatusBooking.LUNAS,
                booking.getStatus()
        );

        assertEquals(30000, tunai.getKembalian());
    }

    @Test
    void bookingTransferMenungguKonfirmasi() {

        Booking booking = buatBookingTesting();

        assertTrue(
                booking.bayar(
                        new Transfer("BCA", "TRX88120931")
                )
        );

        assertEquals(
                StatusBooking.MENUNGGU_KONFIRMASI,
                booking.getStatus()
        );
    }

    @Test
    void bookingTransferDiterimaMenjadiLunas() {

        Booking booking = buatBookingTesting();

        assertTrue(
                booking.bayar(
                        new Transfer("BCA", "TRX88120931")
                )
        );

        assertTrue(booking.konfirmasi());

        assertEquals(
                StatusBooking.LUNAS,
                booking.getStatus()
        );
    }

    @Test
    void bookingTransferDitolakDanBayarUlang() {

        Booking booking = buatBookingTesting();

        // Pengajuan transfer pertama
        assertTrue(
                booking.bayar(
                        new Transfer("BCA", "TRX88120931")
                )
        );

        assertEquals(
                StatusBooking.MENUNGGU_KONFIRMASI,
                booking.getStatus()
        );

        // Admin menolak pembayaran
        assertTrue(booking.tolakPembayaran());

        assertEquals(
                StatusBooking.MENUNGGU_BAYAR,
                booking.getStatus()
        );

        assertNull(booking.getPembayaran());

        // Penyewa melakukan pembayaran ulang
        assertTrue(
                booking.bayar(
                        new Transfer("BRI", "TRX88120932")
                )
        );

        assertEquals(
                StatusBooking.MENUNGGU_KONFIRMASI,
                booking.getStatus()
        );

        // Admin menerima pembayaran kedua
        assertTrue(booking.konfirmasi());

        assertEquals(
                StatusBooking.LUNAS,
                booking.getStatus()
        );
    }

    @Test
    void bookingLunasTidakBisaDibayarUlang() {

        Booking booking = buatBookingTesting();

        assertTrue(
                booking.bayar(new Tunai(250000))
        );

        assertFalse(
                booking.bayar(new Tunai(250000))
        );

        assertEquals(
                StatusBooking.LUNAS,
                booking.getStatus()
        );
    }

    @Test
    void bookingLunasTidakBisaDibatalkan() {

        Booking booking = buatBookingTesting();

        assertTrue(
                booking.bayar(new Tunai(250000))
        );

        assertFalse(booking.batalkan());

        assertEquals(
                StatusBooking.LUNAS,
                booking.getStatus()
        );
    }

    @Test
    void bookingMenungguKonfirmasiTidakBisaDibayarUlang() {

        Booking booking = buatBookingTesting();

        assertTrue(
                booking.bayar(
                        new Transfer("BCA", "TRX88120931")
                )
        );

        assertFalse(
                booking.bayar(
                        new Transfer("BRI", "TRX88120932")
                )
        );

        assertEquals(
                StatusBooking.MENUNGGU_KONFIRMASI,
                booking.getStatus()
        );
    }
}