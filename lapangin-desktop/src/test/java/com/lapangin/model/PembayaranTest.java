package com.lapangin.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Cash and transfer rules from PRD section 8. All of these must pass when F4 is done.
 */
class PembayaranTest {

    @Test
    void tunaiKurangDitolak() {
        assertFalse(new Tunai(200000).prosesBayar(220000));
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
    void tunaiLangsungLunas() {
        assertEquals("tunai", new Tunai(0).getMetode());
        assertEquals(StatusBooking.LUNAS, new Tunai(0).getStatusSetelahBayar());
    }

    @Test
    void transferLengkapDiterima() {
        assertTrue(new Transfer("BCA", "TRX88120931").prosesBayar(220000));
    }

    @Test
    void transferTidakLengkapDitolak() {
        assertFalse(new Transfer("", "TRX88120931").prosesBayar(220000));
        assertFalse(new Transfer("BCA", "12345").prosesBayar(220000));
        assertFalse(new Transfer("BCA", "   123   ").prosesBayar(220000));
    }

    @Test
    void transferMenungguKonfirmasiAdmin() {
        assertEquals("transfer", new Transfer("BCA", "TRX88120931").getMetode());
        assertEquals(StatusBooking.MENUNGGU_KONFIRMASI, new Transfer("BCA", "TRX88120931").getStatusSetelahBayar());
    }
}