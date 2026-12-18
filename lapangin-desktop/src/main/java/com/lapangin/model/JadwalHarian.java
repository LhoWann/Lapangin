package com.lapangin.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Availability of every one-hour slot of some courts on one date, seen by one renter (PRD F3.1).
 */
public class JadwalHarian {

    /** Courts are in Indonesia, so "today" and "already past" follow Jakarta time whatever the PC clock zone is. */
    public static final ZoneId ZONA_WAKTU = ZoneId.of("Asia/Jakarta");
    public static final int JAM_BUKA = 8;
    public static final int JAM_TERAKHIR = 22;

    /** State of one slot. {@link #toString()} is the text shown in the schedule table. */
    public enum StatusSlot {
        TERSEDIA("Tersedia"),
        TERISI("Terisi"),
        MILIK_SENDIRI("Booking kamu"),
        LEWAT("Lewat");

        private final String teks;

        StatusSlot(String teks) {
            this.teks = teks;
        }

        @Override
        public String toString() {
            return teks;
        }
    }

    private final LocalDate tanggal;
    private final List<Booking> daftarBooking;
    private final int idPenyewa;
    private final LocalDateTime sekarang;

    /**
     * @param tanggal date of the schedule
     * @param daftarBooking bookings on that date; cancelled ones are ignored
     * @param idPenyewa id of the renter who looks at the schedule
     * @param sekarang current time, used to mark hours that have already started
     */
    public JadwalHarian(LocalDate tanggal, List<Booking> daftarBooking, int idPenyewa, LocalDateTime sekarang) {
        this.tanggal = tanggal;
        this.daftarBooking = daftarBooking;
        this.idPenyewa = idPenyewa;
        this.sekarang = sekarang;
    }

    /**
     * Status of the slot that starts at {@code jam} on {@code lapangan}. A booking wins over an hour that
     * has already started.
     */
    public StatusSlot getStatus(Lapangan lapangan, int jam) {
        for (Booking booking : daftarBooking) {
            boolean menutupiSlot = booking.getStatus() != StatusBooking.DIBATALKAN
                    && booking.getTanggal().equals(tanggal)
                    && booking.getLapangan().getId() == lapangan.getId()
                    && jam >= booking.getJamMulai()
                    && jam < booking.getJamSelesai();

            if (menutupiSlot) {
                boolean milikSendiri = booking.getPenyewa() != null && booking.getPenyewa().getId() == idPenyewa;

                return milikSendiri ? StatusSlot.MILIK_SENDIRI : StatusSlot.TERISI;
            }
        }

        return Booking.jamSudahLewat(tanggal, jam, sekarang) ? StatusSlot.LEWAT : StatusSlot.TERSEDIA;
    }
}