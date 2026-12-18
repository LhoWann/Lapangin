package com.lapangin.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.lapangin.model.Booking;
import com.lapangin.model.LapanganBadminton;
import com.lapangin.model.StatusBooking;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Reading booking rows the way PHP sends them: DECIMAL columns arrive as strings, TINYINT as numbers.
 */
class BookingServiceTest {
    private static final LocalDate TANGGAL = LocalDate.of(2026, 12, 19);

    private static JsonObject barisJadwal() {
        JsonObject baris = new JsonObject();
        baris.addProperty("id", 5);
        baris.addProperty("lapangan_id", 3);
        baris.addProperty("user_id", 7);
        baris.addProperty("tanggal", "2026-12-19");
        baris.addProperty("jam_mulai", 10);
        baris.addProperty("durasi", 2);
        baris.addProperty("total", "80000.00");
        baris.addProperty("status", "MENUNGGU_BAYAR");
        baris.addProperty("nama", "Badminton 1");
        baris.addProperty("jenis", "badminton");
        baris.addProperty("harga_per_jam", "40000.00");
        baris.add("jenis_rumput", JsonNull.INSTANCE);
        baris.addProperty("nomor_court", 1);
        baris.add("full_court", JsonNull.INSTANCE);
        baris.addProperty("aktif", 1);
        return baris;
    }

    private static BookingService serviceDengan(JsonObject baris) {
        JsonArray data = new JsonArray();
        data.add(baris);

        JsonObject respons = new JsonObject();
        respons.addProperty("status", "success");
        respons.add("data", data);

        return new BookingService(new ApiClient() {
            @Override
            public JsonObject get(String endpoint) {
                return respons;
            }
        });
    }

    @Test
    void jadwalMembawaIdPemilikTanpaNama() throws Exception {
        List<Booking> hasil = serviceDengan(barisJadwal()).getJadwal(TANGGAL);

        Booking booking = hasil.get(0);

        assertEquals(7, booking.getPenyewa().getId());
        assertEquals("", booking.getPenyewa().getNama());
    }

    @Test
    void jadwalMembacaAngkaBerbentukStringDanJenisLapangan() throws Exception {
        Booking booking = serviceDengan(barisJadwal()).getJadwal(TANGGAL).get(0);

        assertEquals(5, booking.getId());
        assertEquals(80000.0, booking.getTotal());
        assertEquals(12, booking.getJamSelesai());
        assertEquals(StatusBooking.MENUNGGU_BAYAR, booking.getStatus());
        assertInstanceOf(LapanganBadminton.class, booking.getLapangan());
        assertEquals(40000.0, booking.getLapangan().getHargaPerJam());
    }

    @Test
    void jadwalTanpaUserIdTetapDibaca() throws Exception {
        JsonObject baris = barisJadwal();
        baris.remove("user_id");

        Booking booking = serviceDengan(baris).getJadwal(TANGGAL).get(0);

        assertNull(booking.getPenyewa());
    }
}