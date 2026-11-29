package com.lapangin.service;

import com.lapangin.model.Booking;
import com.lapangin.model.Penyewa;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import com.google.gson.JsonObject;
import com.lapangin.model.StatusBooking;

/**
 * Schedule and bookings. Owner: Nisrina Hibatullah (F3).
 *
 * <p>Booking rows from the API carry the court's columns too (JOIN), so build the court with
 * {@code LapanganService.buatDariJson(row)} (from Adhinda) and the status with {@code StatusBooking.valueOf(...)}.
 */
public class BookingService {
    private final ApiClient api;

    public BookingService(ApiClient api) {
        this.api = api;
    }

    /** Active (not cancelled) bookings on one date, without renter names: {@code booking/jadwal.php?tanggal=YYYY-MM-DD}. */
    public List<Booking> getJadwal(LocalDate tanggal) throws IOException, InterruptedException {
        // TODO Nisrina
        throw new UnsupportedOperationException("Belum dibuat: BookingService.getJadwal");
    }

    /**
     * Saves a new booking through {@code booking/create.php}.
     *
     * @throws ApiException code 409 when PHP finds a clash (someone booked the same slot first)
     */
    public boolean simpan(Booking booking) throws IOException, InterruptedException {
    	JsonObject body = new JsonObject();

    	body.addProperty("user_id", booking.getPenyewa().getId());
    	body.addProperty("lapangan_id", booking.getLapangan().getId());
        body.addProperty("tanggal", booking.getTanggal().toString());
    	body.addProperty("jam_mulai", booking.getJamMulai());
    	body.addProperty("durasi", booking.getDurasi());
    	body.addProperty("total", booking.getTotal());

    	api.post("booking/create.php", body);

    	return true;
    }

    /** Loads the renter's history from {@code booking/riwayat.php} into {@code penyewa.setDaftarBooking(...)}. */
    public void muatRiwayat(Penyewa penyewa) throws IOException, InterruptedException {
        // TODO Nisrina
        throw new UnsupportedOperationException("Belum dibuat: BookingService.muatRiwayat");
    }

    /** All bookings on one date with renter names, for the admin: {@code booking/semua.php}. */
    public List<Booking> getSemua(LocalDate tanggal) throws IOException, InterruptedException {
        // TODO Nisrina
        throw new UnsupportedOperationException("Belum dibuat: BookingService.getSemua");
    }

    /** Cancels through {@code booking/batal.php}; call {@code booking.batalkan()} first to check the status rule. */
    public boolean batalkan(Booking booking) throws IOException, InterruptedException {
        if (booking == null) {
            return false;
        }

        if (booking.getStatus() != StatusBooking.MENUNGGU_BAYAR) {
            return false;
        }

        JsonObject body = new JsonObject();
        body.addProperty("id", booking.getId());

        api.post("booking/batal.php", body);

        return booking.batalkan();
    }
}