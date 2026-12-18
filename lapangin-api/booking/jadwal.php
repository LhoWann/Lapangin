<?php
// GET booking/jadwal.php?tanggal=2026-12-03
// Menampilkan booking yang tidak dibatalkan pada tanggal tertentu
// Tanpa nama penyewa untuk menjaga privasi; user_id ada agar penyewa mengenali "Booking kamu"
// Pemilik: Nisrina (F3)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('GET');

// 1. Ambil tanggal dari parameter URL
$tanggal = $_GET['tanggal'] ?? '';

// 2. Validasi format tanggal
if (!is_string($tanggal)) {
    kirimResponse('error', 'Format tanggal tidak valid. Gunakan YYYY-MM-DD', null, 400);
}

$zonaWaktu = new DateTimeZone('Asia/Jakarta');

$tanggalValid = DateTimeImmutable::createFromFormat(
    '!Y-m-d',
    $tanggal,
    $zonaWaktu
);

if (
    !$tanggalValid ||
    $tanggalValid->format('Y-m-d') !== $tanggal
) {
    kirimResponse('error', 'Format tanggal tidak valid. Gunakan YYYY-MM-DD', null, 400);
}

try {
    // 3. Ambil data booking dan informasi lapangan
    // Nama penyewa tidak ditampilkan untuk menjaga privasi
    $sql = "
        SELECT
            b.id,
            b.lapangan_id,
            b.user_id,
            b.tanggal,
            b.jam_mulai,
            b.durasi,
            b.total,
            b.status,
            l.nama,
            l.jenis,
            l.harga_per_jam,
            l.jenis_rumput,
            l.nomor_court,
            l.full_court,
            l.aktif
        FROM booking b
        JOIN lapangan l ON l.id = b.lapangan_id
        WHERE b.tanggal = ?
          AND b.status <> 'DIBATALKAN'
        ORDER BY b.jam_mulai ASC, l.nama ASC
    ";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([$tanggal]);

    // 4. Ambil seluruh hasil booking
    $jadwal = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // 5. Kirim respons berhasil
    kirimResponse(
        'success',
        'Jadwal berhasil diambil',
        $jadwal
    );

} catch (Throwable $e) {
    error_log($e->getMessage());

    kirimResponse(
        'error',
        'Terjadi kesalahan saat mengambil jadwal',
        null,
        500
    );
}
