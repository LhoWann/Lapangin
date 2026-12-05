<?php
// POST pembayaran/konfirmasi.php  body: pembayaran_id, aksi ("terima" atau "tolak")
// Pemilik: Auliya (F4)
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('POST');
$input = bacaInput();

$pembayaranId = (int) ($input['pembayaran_id'] ?? 0);
$aksi = $input['aksi'] ?? '';

if ($pembayaranId <= 0 || !in_array($aksi, ['terima', 'tolak'], true)) {
    kirimResponse('error', 'Data konfirmasi tidak lengkap', null, 400);
}

try {
    $pdo->beginTransaction();

    $cek = $pdo->prepare('SELECT p.status AS status_pembayaran, b.id AS booking_id, b.status AS status_booking
                          FROM pembayaran p JOIN booking b ON b.id = p.booking_id
                          WHERE p.id = ? FOR UPDATE');
    $cek->execute([$pembayaranId]);
    $data = $cek->fetch();

    if (!$data) {
        $pdo->rollBack();
        kirimResponse('error', 'Pembayaran tidak ditemukan', null, 404);
    }
    if ($data['status_pembayaran'] !== 'MENUNGGU' || $data['status_booking'] !== 'MENUNGGU_KONFIRMASI') {
        $pdo->rollBack();
        kirimResponse('error', 'Pembayaran ini sudah diproses', null, 409);
    }

    $terima = $aksi === 'terima';
    $pdo->prepare('UPDATE pembayaran SET status = ? WHERE id = ?')
        ->execute([$terima ? 'DITERIMA' : 'DITOLAK', $pembayaranId]);
    $pdo->prepare('UPDATE booking SET status = ? WHERE id = ?')
        ->execute([$terima ? 'LUNAS' : 'MENUNGGU_BAYAR', $data['booking_id']]);

    $pdo->commit();
} catch (PDOException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    kirimResponse('error', 'Gagal memproses konfirmasi', null, 500);
}

kirimResponse('success', $terima ? 'Transfer diterima' : 'Transfer ditolak');