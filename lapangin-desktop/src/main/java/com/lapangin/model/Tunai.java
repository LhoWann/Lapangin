package com.lapangin.model;

/**
 * Cash payment recorded by the admin at the counter.
 * Owner: Auliya Nisa' Nur Rohmah (F4).
 */
public class Tunai implements Pembayaran {

    private final double uangDiterima;
    private double kembalian;

    public Tunai(double uangDiterima) {
        this.uangDiterima = uangDiterima;
        this.kembalian = 0;
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    @Override
    public boolean prosesBayar(double total) {

        // Mengatur ulang nilai kembalian
        kembalian = 0;

        // Validasi nominal pembayaran
        if (!Double.isFinite(uangDiterima)
                || !Double.isFinite(total)
                || uangDiterima < 0
                || total < 0) {

            return false;
        }

        // Menolak pembayaran jika uang kurang
        if (uangDiterima < total) {
            return false;
        }

        // Menghitung kembalian jika uang mencukupi
        kembalian = uangDiterima - total;

        return true;
    }

    @Override
    public String getMetode() {
        return "tunai";
    }

    @Override
    public StatusBooking getStatusSetelahBayar() {

        // Pembayaran tunai langsung lunas
        return StatusBooking.LUNAS;
    }
}