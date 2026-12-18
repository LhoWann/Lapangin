
package com.lapangin.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.lapangin.model.Booking;
import com.lapangin.model.Lapangan;
import com.lapangin.model.Penyewa;
import com.lapangin.model.StatusBooking;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Schedule and bookings. Owner: Nisrina Hibatullah (F3).
 */
public class BookingService {

    private final ApiClient api;

    public BookingService(ApiClient api) {
        this.api = api;
    }

    /**
     * Mengambil booking aktif berdasarkan tanggal. Penyewa pada setiap booking hanya berisi id (tanpa nama),
     * cukup untuk mengenali booking milik sendiri.
     */
    public List<Booking> getJadwal(LocalDate tanggal)
            throws IOException, InterruptedException {

        String endpoint = "booking/jadwal.php?tanggal=" + tanggal;

        JsonObject response = api.get(endpoint);
        JsonArray data = response.getAsJsonArray("data");

        List<Booking> daftarBooking = new ArrayList<>();

        for (JsonElement elemen : data) {
            JsonObject row = elemen.getAsJsonObject();

            Penyewa pemilik = row.has("user_id")
                    ? new Penyewa(row.get("user_id").getAsInt(), "", "", "")
                    : null;

            Booking booking = buatBookingDariJson(row, pemilik);
            daftarBooking.add(booking);
        }

        return daftarBooking;
    }

    /**
     * Menyimpan booking baru.
     */
    public boolean simpan(Booking booking)
            throws IOException, InterruptedException {

        if (booking == null) {
            return false;
        }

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

    /**
     * Mengambil riwayat booking milik penyewa.
     */
    public void muatRiwayat(Penyewa penyewa)
            throws IOException, InterruptedException {

        if (penyewa == null) {
            throw new IllegalArgumentException(
                "Data penyewa tidak boleh null"
            );
        }

        String endpoint = "booking/riwayat.php?user_id="
                + penyewa.getId();

        JsonObject response = api.get(endpoint);
        JsonArray data = response.getAsJsonArray("data");

        List<Booking> daftarBooking = new ArrayList<>();

        for (JsonElement elemen : data) {
            JsonObject row = elemen.getAsJsonObject();

            Booking booking = buatBookingDariJson(row, penyewa);
            daftarBooking.add(booking);
        }

        penyewa.setDaftarBooking(daftarBooking);
    }

    /**
     * Mengambil seluruh booking pada tanggal tertentu untuk admin.
     */
    public List<Booking> getSemua(LocalDate tanggal)
            throws IOException, InterruptedException {

        String endpoint = "booking/semua.php?tanggal=" + tanggal;

        JsonObject response = api.get(endpoint);
        JsonArray data = response.getAsJsonArray("data");

        List<Booking> daftarBooking = new ArrayList<>();

        for (JsonElement elemen : data) {
            JsonObject row = elemen.getAsJsonObject();

            Penyewa penyewa = new Penyewa(
                row.get("user_id").getAsInt(),
                row.get("nama_penyewa").getAsString(),
                "",
                ""
            );

            Booking booking = buatBookingDariJson(row, penyewa);
            daftarBooking.add(booking);
        }

        return daftarBooking;
    }

    /**
     * Membatalkan booking yang masih menunggu pembayaran.
     */
    public boolean batalkan(Booking booking)
            throws IOException, InterruptedException {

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

    /**
     * Mengubah satu baris JSON API menjadi objek Booking.
     */
    private Booking buatBookingDariJson(
            JsonObject row,
            Penyewa penyewa
    ) {

        Lapangan lapangan = buatLapanganDariJson(row);

        return new Booking(
            row.get("id").getAsInt(),
            penyewa,
            lapangan,
            LocalDate.parse(row.get("tanggal").getAsString()),
            row.get("jam_mulai").getAsInt(),
            row.get("durasi").getAsInt(),
            row.get("total").getAsDouble(),
            StatusBooking.valueOf(row.get("status").getAsString())
        );
    }

    /**
     * Menyesuaikan struktur JSON booking dengan format
     * yang dibutuhkan LapanganService.buatDariJson().
     */

    private Lapangan buatLapanganDariJson(JsonObject row) {

        JsonObject jsonLapangan = new JsonObject();

        // Atribut umum lapangan
        jsonLapangan.addProperty(
            "id",
            row.get("lapangan_id").getAsInt()
        );

        JsonElement nama = row.has("nama")
                ? row.get("nama")
                : row.get("nama_lapangan");

        JsonElement jenis = row.has("jenis")
                ? row.get("jenis")
                : row.get("jenis_lapangan");

        jsonLapangan.add("nama", nama);
        jsonLapangan.add("jenis", jenis);
        jsonLapangan.add("harga_per_jam", row.get("harga_per_jam"));
        jsonLapangan.add("aktif", row.get("aktif"));

        // Atribut khusus berdasarkan jenis lapangan
        jsonLapangan.add("jenis_rumput", row.get("jenis_rumput"));
        jsonLapangan.add("nomor_court", row.get("nomor_court"));
        jsonLapangan.add("full_court", row.get("full_court"));

        return LapanganService.buatDariJson(jsonLapangan);
    }

}