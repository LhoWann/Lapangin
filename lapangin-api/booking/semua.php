<?php
// GET booking/semua.php?tanggal=2026-12-03
// Semua booking pada tanggal tersebut + informasi lapangan dan nama penyewa
// Pemilik: Nisrina (F3)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('GET');

// 1. Ambil dan validasi tanggal
$tanggal = $_GET['tanggal'] ?? '';

if (!is_string($tanggal)) {
    kirimResponse('error', 'Format tanggal harus YYYY-MM-DD', null, 400);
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
    kirimResponse('error', 'Format tanggal harus YYYY-MM-DD', null, 400);
}

try {
    // 2. Ambil seluruh booking beserta data lapangan dan penyewa
    $sql = "
        SELECT
            b.id,
            b.user_id,
            b.lapangan_id,
            b.tanggal,
            b.jam_mulai,
            b.durasi,
            b.total,
            b.status,
            b.created_at,
            l.nama AS nama_lapangan,
            l.jenis AS jenis_lapangan,
            l.harga_per_jam,
            l.jenis_rumput,
            l.nomor_court,
            l.full_court,
            l.aktif,
            u.nama AS nama_penyewa
        FROM booking b
        JOIN lapangan l ON l.id = b.lapangan_id
        JOIN users u ON u.id = b.user_id
        WHERE b.tanggal = ?
        ORDER BY b.jam_mulai ASC, l.nama ASC
    ";

    // 3. Jalankan query
    $stmt = $pdo->prepare($sql);
    $stmt->execute([$tanggal]);

    // 4. Ambil seluruh hasil
    $semuaBooking = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // 5. Kirim respons berhasil
    kirimResponse(
        'success',
        'Semua booking berhasil diambil',
        $semuaBooking
    );

} catch (Throwable $e) {
    error_log($e->getMessage());

    kirimResponse(
        'error',
        'Terjadi kesalahan saat mengambil semua booking',
        null,
        500
    );
}
