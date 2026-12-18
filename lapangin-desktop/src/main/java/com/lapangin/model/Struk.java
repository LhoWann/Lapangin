package com.lapangin.model;

/**
 * Simple receipt of a paid booking (PRD F4.4): court, date, hours, total and payment method.
 */
public class Struk {

    private final Booking booking;
    private final Pembayaran pembayaran;

    public Struk(Booking booking, Pembayaran pembayaran) {
        this.booking = booking;
        this.pembayaran = pembayaran;
    }

    /** Receipt as plain text, one {@code label : value} line per field. */
    public String getTeks() {
        StringBuilder teks = new StringBuilder();

        teks.append("STRUK PEMBAYARAN LAPANGIN\n");
        teks.append("-------------------------\n");
        baris(teks, "No. Booking", String.valueOf(booking.getId()));

        if (booking.getPenyewa() != null && !booking.getPenyewa().getNama().isBlank()) {
            baris(teks, "Penyewa", booking.getPenyewa().getNama());
        }

        baris(teks, "Lapangan", booking.getLapangan().getNama());
        baris(teks, "Tanggal", FormatIndonesia.tanggal(booking.getTanggal()));
        baris(teks, "Jam", FormatIndonesia.rentangJam(booking.getJamMulai(), booking.getJamSelesai()) + " ("
                + booking.getDurasi() + " jam)");
        baris(teks, "Total", FormatIndonesia.rupiah(booking.getTotal()));

        if (pembayaran instanceof Tunai tunai) {
            baris(teks, "Metode", "Tunai");
            baris(teks, "Uang diterima", FormatIndonesia.rupiah(tunai.getUangDiterima()));
            baris(teks, "Kembalian", FormatIndonesia.rupiah(Math.max(0, tunai.getUangDiterima() - booking.getTotal())));
        } else if (pembayaran instanceof Transfer transfer) {
            baris(teks, "Metode", "Transfer");
            baris(teks, "Bank", transfer.getNamaBank());
            baris(teks, "No. Referensi", transfer.getNoReferensi());
        }

        baris(teks, "Status", StatusBooking.LUNAS.getLabel());

        return teks.toString();
    }

    private static void baris(StringBuilder teks, String label, String nilai) {
        teks.append(String.format("%-14s: %s\n", label, nilai));
    }
}