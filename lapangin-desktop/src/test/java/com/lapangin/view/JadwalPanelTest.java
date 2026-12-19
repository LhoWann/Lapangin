package com.lapangin.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lapangin.model.LapanganBadminton;
import com.lapangin.model.LapanganBasket;
import com.lapangin.model.LapanganFutsal;
import org.junit.jupiter.api.Test;

/**
 * The tooltip of a free slot shows the hour, the court detail and the price of that hour.
 */
class JadwalPanelTest {

    private final LapanganFutsal futsal = new LapanganFutsal(1, "Futsal A", 100000, true, "Sintetis");

    @Test
    void slotFutsalSebelumJam18MemakaiHargaBiasa() {
        assertEquals("17.00-18.00 Futsal A (Sintetis): Rp100.000/jam", JadwalPanel.rincianSlot(futsal, 17));
    }

    @Test
    void slotFutsalMulaiJam18MenyebutTarifMalam() {
        assertEquals("18.00-19.00 Futsal A (Sintetis): Rp120.000/jam, tarif malam",
                JadwalPanel.rincianSlot(futsal, 18));
    }

    @Test
    void slotBasketMenyebutFullCourtDenganHargaDuaKali() {
        LapanganBasket full = new LapanganBasket(5, "Basket Full", 75000, true, true);
        LapanganBasket half = new LapanganBasket(6, "Basket Half", 75000, true, false);

        assertEquals("10.00-11.00 Basket Full (full court): Rp150.000/jam", JadwalPanel.rincianSlot(full, 10));
        assertEquals("10.00-11.00 Basket Half (half court): Rp75.000/jam", JadwalPanel.rincianSlot(half, 10));
    }

    @Test
    void slotBadmintonTanpaDetailTambahan() {
        LapanganBadminton badminton = new LapanganBadminton(3, "Badminton 1", 40000, true, 1);

        assertEquals("09.00-10.00 Badminton 1: Rp40.000/jam", JadwalPanel.rincianSlot(badminton, 9));
    }
}