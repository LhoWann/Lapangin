<?php
// POST pembayaran/create.php
// body tunai   : booking_id, metode = "tunai", jumlah, uang_diterima
// body transfer: booking_id, metode = "transfer", jumlah, nama_bank, no_referensi
// Pemilik: Auliya (F4)
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('POST');
$input = bacaInput();

$bookingId = (int) ($input['booking_id'] ?? 0);
$metode = $input['metode'] ?? '';

if ($bookingId <= 0 || !in_array($metode, ['tunai', 'transfer'], true)) {
    kirimResponse('error', 'Data pembayaran tidak lengkap', null, 400);
}

$uangDiterima = null;
$namaBank = null;
$noReferensi = null;
if ($metode === 'tunai') {
    $uangDiterima = (float) ($input['uang_diterima'] ?? 0);
} else {
    $namaBank = trim($input['nama_bank'] ?? '');
    $noReferensi = trim($input['no_referensi'] ?? '');
    if ($namaBank === '' || strlen($noReferensi) < 6) {
        kirimResponse('error', 'Nama bank wajib diisi dan nomor referensi minimal 6 karakter', null, 400);
    }
}

try {
    $pdo->beginTransaction();

    $cek = $pdo->prepare('SELECT total, status FROM booking WHERE id = ? FOR UPDATE');
    $cek->execute([$bookingId]);
    $booking = $cek->fetch();

    if (!$booking) {
        $pdo->rollBack();
        kirimResponse('error', 'Booking tidak ditemukan', null, 404);
    }
    if ($booking['status'] !== 'MENUNGGU_BAYAR') {
        $pdo->rollBack();
        kirimResponse('error', 'Booking ini tidak sedang menunggu pembayaran', null, 409);
    }

    $total = (float) $booking['total'];
    if ($metode === 'tunai' && $uangDiterima < $total) {
        $pdo->rollBack();
        kirimResponse('error', 'Uang kurang Rp' . number_format($total - $uangDiterima, 0, ',', '.'), null, 400);
    }

    $statusPembayaran = $metode === 'tunai' ? 'DITERIMA' : 'MENUNGGU';
    $statusBooking = $metode === 'tunai' ? 'LUNAS' : 'MENUNGGU_KONFIRMASI';

    $simpan = $pdo->prepare('INSERT INTO pembayaran (booking_id, metode, jumlah, uang_diterima, nama_bank, no_referensi, status) VALUES (?, ?, ?, ?, ?, ?, ?)');
    $simpan->execute([$bookingId, $metode, $total, $uangDiterima, $namaBank, $noReferensi, $statusPembayaran]);

    $ubah = $pdo->prepare('UPDATE booking SET status = ? WHERE id = ?');
    $ubah->execute([$statusBooking, $bookingId]);

    $pdo->commit();
} catch (PDOException $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    kirimResponse('error', 'Gagal menyimpan pembayaran', null, 500);
}

kirimResponse('success', 'Pembayaran dicatat', ['status_booking' => $statusBooking]);