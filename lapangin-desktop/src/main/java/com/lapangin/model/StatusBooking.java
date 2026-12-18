package com.lapangin.model;

/**
 * Booking states. Values match the {@code status} column of the {@code booking} table, so
 * {@code StatusBooking.valueOf(json.get("status").getAsString())} works directly.
 */
public enum StatusBooking {
    MENUNGGU_BAYAR("Menunggu bayar"),
    MENUNGGU_KONFIRMASI("Menunggu konfirmasi"),
    LUNAS("LUNAS"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    StatusBooking(String label) {
        this.label = label;
    }

    /** Text for the screens; {@link #name()} stays the database value. */
    public String getLabel() {
        return label;
    }
}