package com.lapangin.service;

import com.lapangin.model.Booking;
import com.lapangin.model.Lapangan;
import com.lapangin.model.Pembayaran;
import com.lapangin.model.Penyewa;
import com.lapangin.model.StatusBooking;
import com.lapangin.model.Transfer;
import com.lapangin.model.Tunai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Payments and admin confirmation.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class PembayaranService {

    private final ApiClient api;

    // Hubungan ID booking dengan ID pembayaran
    private final Map<Integer, Integer> pembayaranIdByBookingId =
            new HashMap<>();

    // Data transfer berdasarkan ID booking
    private final Map<Integer, Transfer> transferByBookingId =
            new HashMap<>();

    public PembayaranService(ApiClient api) {
        this.api = api;
    }

    /**
     * Memeriksa keberhasilan respons API.
     */
    private boolean responsBerhasil(JsonObject response) {

        return response != null
                && response.has("status")
                && !response.get("status").isJsonNull()
                && "success".equalsIgnoreCase(
                        response.get("status").getAsString()
                );
    }

    /**
     * Memproses pembayaran tunai maupun transfer.
     */
    public boolean bayar(
            Booking booking,
            Pembayaran metode
    ) throws IOException, InterruptedException {

        if (booking == null || metode == null) {
            return false;
        }

        // Memastikan booking masih dapat dibayar
        if (booking.getStatus()
                != StatusBooking.MENUNGGU_BAYAR) {
            return false;
        }

        // Memastikan metode pembayaran dikenali
        if (!(metode instanceof Tunai)
                && !(metode instanceof Transfer)) {

            throw new IllegalArgumentException(
                    "Jenis pembayaran tidak dikenali."
            );
        }

        // Membuat objek sementara untuk validasi pembayaran
        Booking bookingSementara = new Booking(
                booking.getId(),
                booking.getPenyewa(),
                booking.getLapangan(),
                booking.getTanggal(),
                booking.getJamMulai(),
                booking.getDurasi(),
                booking.getTotal(),
                booking.getStatus()
        );

        // Validasi menggunakan konsep polymorphism
        // tanpa mengubah status booking asli
        if (!bookingSementara.bayar(metode)) {
            return false;
        }

        // Membuat JSON untuk dikirim ke API
        JsonObject body = new JsonObject();

        body.addProperty(
                "booking_id", booking.getId()
        );

        body.addProperty(
                "metode", metode.getMetode()
        );

        body.addProperty(
                "jumlah", booking.getTotal()
        );

        // Atribut tambahan untuk pembayaran tunai
        if (metode instanceof Tunai) {

            Tunai tunai = (Tunai) metode;

            body.addProperty(
                    "uang_diterima",
                    tunai.getUangDiterima()
            );

        // Atribut tambahan untuk pembayaran transfer
        } else if (metode instanceof Transfer) {

            Transfer transfer = (Transfer) metode;

            body.addProperty(
                    "nama_bank",
                    transfer.getNamaBank()
            );

            body.addProperty(
                    "no_referensi",
                    transfer.getNoReferensi()
            );
        }

        // Mengirim pembayaran ke REST API
        JsonObject response = api.post(
                "pembayaran/create.php",
                body
        );

        // Status booking asli hanya diperbarui
        // apabila pembayaran berhasil disimpan
        if (!responsBerhasil(response)) {
            return false;
        }

        booking.bayar(metode);

        return true;
    }

    /**
     * Mengambil daftar pembayaran transfer
     * yang menunggu konfirmasi admin.
     */
    public List<Booking> getMenungguKonfirmasi()
            throws IOException, InterruptedException {

        List<Booking> daftarBooking = new ArrayList<>();

        JsonObject response = api.get(
                "pembayaran/menunggu.php"
        );

        // Memeriksa respons API
        if (!responsBerhasil(response)) {

            throw new IOException(
                    "Gagal mengambil data pembayaran."
            );
        }

        // Mengosongkan pemetaan sebelumnya
        pembayaranIdByBookingId.clear();
        transferByBookingId.clear();

        // Memeriksa keberadaan data
        if (!response.has("data")
                || response.get("data").isJsonNull()) {

            return daftarBooking;
        }

        JsonArray data = response.getAsJsonArray("data");

        if (data == null) {
            return daftarBooking;
        }

        // Mengubah setiap data JSON menjadi objek Booking
        for (JsonElement element : data) {

            JsonObject item = element.getAsJsonObject();

            // Mengambil ID pembayaran dan booking
            int pembayaranId =
                    item.get("pembayaran_id").getAsInt();

            int bookingId =
                    item.get("id").getAsInt();

            // Mengambil data booking
            LocalDate tanggal = LocalDate.parse(
                    item.get("tanggal").getAsString()
            );

            int jamMulai =
                    item.get("jam_mulai").getAsInt();

            int durasi =
                    item.get("durasi").getAsInt();

            double total =
                    item.get("total").getAsDouble();

            StatusBooking status = StatusBooking.valueOf(
                    item.get("status")
                            .getAsString()
                            .toUpperCase()
            );

            // Membuat objek Lapangan
            JsonObject dataLapangan = item.deepCopy();

            dataLapangan.addProperty(
                    "id",
                    item.get("lapangan_id").getAsInt()
            );

            Lapangan lapangan =
                    LapanganService.buatDariJson(
                            dataLapangan
                    );

            // Membuat objek Penyewa
            Penyewa penyewa = new Penyewa(
                    item.get("user_id").getAsInt(),
                    item.get("nama_penyewa").getAsString(),
                    "",
                    ""
            );

            // Membuat objek Booking
            Booking booking = new Booking(
                    bookingId,
                    penyewa,
                    lapangan,
                    tanggal,
                    jamMulai,
                    durasi,
                    total,
                    status
            );

            daftarBooking.add(booking);

            // Menyimpan hubungan ID pembayaran
            pembayaranIdByBookingId.put(
                    bookingId,
                    pembayaranId
            );

            // Menyimpan informasi transfer
            Transfer transfer = new Transfer(
                    item.get("nama_bank").getAsString(),
                    item.get("no_referensi").getAsString()
            );

            transferByBookingId.put(
                    bookingId,
                    transfer
            );
        }

        return daftarBooking;
    }

    /**
     * Mengambil informasi transfer berdasarkan booking.
     */
    public Transfer getTransfer(Booking booking) {

        if (booking == null) {
            return null;
        }

        return transferByBookingId.get(
                booking.getId()
        );
    }

    /**
     * Menerima atau menolak pembayaran transfer.
     */
    public boolean konfirmasi(
            Booking booking,
            boolean terima
    ) throws IOException, InterruptedException {

        if (booking == null) {
            return false;
        }

        // Hanya pembayaran yang menunggu konfirmasi
        // yang dapat diproses oleh admin
        if (booking.getStatus()
                != StatusBooking.MENUNGGU_KONFIRMASI) {

            return false;
        }

        // Mengambil ID pembayaran
        Integer pembayaranId =
                pembayaranIdByBookingId.get(
                        booking.getId()
                );

        if (pembayaranId == null) {

            throw new IllegalArgumentException(
                    "ID pembayaran tidak ditemukan "
                    + "untuk booking ini."
            );
        }

        // Membuat JSON request
        JsonObject body = new JsonObject();

        body.addProperty(
                "pembayaran_id",
                pembayaranId
        );

        body.addProperty(
                "aksi",
                terima ? "terima" : "tolak"
        );

        // Mengirim konfirmasi ke REST API
        JsonObject response = api.post(
                "pembayaran/konfirmasi.php",
                body
        );

        // Memastikan konfirmasi berhasil
        if (!responsBerhasil(response)) {
            return false;
        }

        // Menghapus pemetaan setelah transaksi
        // berhasil dikonfirmasi
        pembayaranIdByBookingId.remove(
                booking.getId()
        );

        transferByBookingId.remove(
                booking.getId()
        );

        return true;
    }
}