package com.lapangin.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Display formats of PRD 12.5: money {@code Rp220.000}, dates {@code Kamis, 05 Nov 2026} and hours
 * {@code 17.00-19.00}.
 */
public final class FormatIndonesia {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter PANJANG = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", INDONESIA);
    private static final DateTimeFormatter SINGKAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private FormatIndonesia() {
    }

    public static String rupiah(double nilai) {
        return String.format(INDONESIA, "Rp%,.0f", nilai);
    }

    /** Long date with weekday, e.g. {@code Kamis, 05 Nov 2026}. */
    public static String tanggal(LocalDate tanggal) {
        return tanggal.format(PANJANG);
    }

    /** Compact date for table columns, e.g. {@code 05/11/2026}. */
    public static String tanggalSingkat(LocalDate tanggal) {
        return tanggal.format(SINGKAT);
    }

    public static String jam(int jam) {
        return String.format("%02d.00", jam);
    }

    public static String rentangJam(int jamMulai, int jamSelesai) {
        return jam(jamMulai) + "-" + jam(jamSelesai);
    }
}