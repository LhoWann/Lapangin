package com.lapangin.model;

/**
 * Bank transfer sent by the renter and checked by the admin.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class Transfer implements Pembayaran {

    private final String namaBank;
    private final String noReferensi;

    public Transfer(String namaBank, String noReferensi) {

        this.namaBank = namaBank == null
                ? "" : namaBank.trim();

        this.noReferensi = noReferensi == null
                ? "" : noReferensi.trim();
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String getNoReferensi() {
        return noReferensi;
    }

    @Override
    public boolean prosesBayar(double total) {

        // Validasi total pembayaran
        if (!Double.isFinite(total) || total < 0) {
            return false;
        }

        // Nama bank wajib diisi, maksimal 30 karakter
        if (namaBank.isEmpty()
                || namaBank.length() > 30) {

            return false;
        }

        // Nomor referensi minimal 6 karakter
        // dan maksimal 50 karakter
        if (noReferensi.length() < 6
                || noReferensi.length() > 50) {

            return false;
        }

        return true;
    }

    @Override
    public String getMetode() {
        return "transfer";
    }

    @Override
    public StatusBooking getStatusSetelahBayar() {

        // Transfer harus menunggu konfirmasi admin
        return StatusBooking.MENUNGGU_KONFIRMASI;
    }
}