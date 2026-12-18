<?php
// GET booking/riwayat.php?user_id=2
// Menampilkan semua booking milik penyewa beserta informasi lapangan
// Urutan terbaru terlebih dahulu
// Pemilik: Nisrina (F3)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('GET');

// 1. Ambil user_id dari parameter URL
$userId = $_GET['user_id'] ?? null;

// 2. Validasi user_id
if (
    $userId === null ||
    !is_string($userId) ||
    filter_var($userId, FILTER_VALIDATE_INT) === false ||
    (int) $userId < 1
) {
    kirimResponse('error', 'user_id wajib diisi dan harus berupa angka positif', null, 400);
}

$userId = (int) $userId;

try {
    // 3. Ambil riwayat booking beserta informasi lapangan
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
            l.aktif
        FROM booking b
        JOIN lapangan l ON l.id = b.lapangan_id
        WHERE b.user_id = ?
        ORDER BY b.tanggal DESC, b.jam_mulai DESC
    ";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([$userId]);

    // 4. Ambil seluruh riwayat booking
    $riwayat = $stmt->fetchAll(PDO::FETCH_ASSOC);

    // 5. Kirim respons berhasil
    kirimResponse(
        'success',
        'Riwayat booking berhasil diambil',
        $riwayat
    );

} catch (Throwable $e) {
    error_log($e->getMessage());

    kirimResponse(
        'error',
        'Terjadi kesalahan saat mengambil riwayat booking',
        null,
        500
    );
}
