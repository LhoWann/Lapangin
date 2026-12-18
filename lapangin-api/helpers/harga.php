<?php
// Booking price rules. Keep identical to hitungHarga() in the Java Lapangan classes (PRD AB-05 to AB-07).

function hitungTotalBooking(array $lapangan, int $jamMulai, int $durasi): float
{
    $hargaPerJam = (float) $lapangan['harga_per_jam'];

    if ($lapangan['jenis'] === 'futsal') {
        $total = 0.0;

        for ($jam = $jamMulai; $jam < $jamMulai + $durasi; $jam++) {
            $total += $jam >= 18 ? $hargaPerJam + 20000 : $hargaPerJam;
        }

        return $total;
    }

    if ($lapangan['jenis'] === 'basket' && (int) $lapangan['full_court'] === 1) {
        return $hargaPerJam * 2 * $durasi;
    }

    return $hargaPerJam * $durasi;
}