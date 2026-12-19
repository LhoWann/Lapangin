package com.lapangin.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lapangin.model.Lapangan;
import com.lapangin.model.LapanganBadminton;
import com.lapangin.model.LapanganBasket;
import com.lapangin.model.LapanganFutsal;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The price breakdown of the booking dialog lists every hour and adds up to the total of PRD 8.2.
 */
class BookingDialogTest {

    @Test
    void rincianFutsalMemisahkanJamBiasaDanJamMalam() {
        LapanganFutsal futsal = new LapanganFutsal(1, "Futsal A", 100000, true, "Sintetis");

        assertEquals(List.of("17.00-18.00: Rp100.000", "18.00-19.00: Rp120.000 (tarif malam)"),
                BookingDialog.rincianHarga(futsal, 17, 2));
    }

    @Test
    void rincianBadmintonSamaDiSetiapJam() {
        LapanganBadminton badminton = new LapanganBadminton(3, "Badminton 1", 40000, true, 1);

        assertEquals(List.of("19.00-20.00: Rp40.000", "20.00-21.00: Rp40.000", "21.00-22.00: Rp40.000"),
                BookingDialog.rincianHarga(badminton, 19, 3));
    }

    @Test
    void jumlahHargaPerJamSamaDenganTotalUntukSemuaJenisLapangan() {
        List<Lapangan> semua = List.of(
                new LapanganFutsal(1, "Futsal A", 100000, true, "Sintetis"),
                new LapanganBadminton(3, "Badminton 1", 40000, true, 1),
                new LapanganBasket(5, "Basket Full", 75000, true, true));

        for (Lapangan lapangan : semua) {
            for (int durasi = 1; durasi <= 3; durasi++) {
                double jumlah = 0;

                for (int jam = 17; jam < 17 + durasi; jam++) {
                    jumlah += lapangan.hitungHarga(jam, 1);
                }

                assertEquals(lapangan.hitungHarga(17, durasi), jumlah, lapangan.getNama() + " " + durasi + " jam");
                assertEquals(durasi, BookingDialog.rincianHarga(lapangan, 17, durasi).size());
            }
        }
    }
}