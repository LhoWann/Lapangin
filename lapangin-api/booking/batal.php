<?php
// POST booking/batal.php
// body: id
// Pemilik: Nisrina (F3)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('POST');
$input = bacaInput();

// 1. Validasi ID booking
$id = filter_var($input['id'] ?? null, FILTER_VALIDATE_INT);

if ($id === false || $id === null || $id < 1) {
    kirimResponse('error', 'ID booking tidak valid', null, 400);
}

try {
    // 2. Batalkan booking yang masih menunggu pembayaran
    $stmt = $pdo->prepare(
        "UPDATE booking
         SET status = 'DIBATALKAN'
         WHERE id = ?
         AND status = 'MENUNGGU_BAYAR'"
    );

    $stmt->execute([$id]);

    // 3. Periksa apakah ada booking yang berhasil dibatalkan
    if ($stmt->rowCount() === 0) {
        kirimResponse(
            'error',
            'Booking tidak bisa dibatalkan',
            null,
            409
        );
    }

    // 4. Kirim respons berhasil
    kirimResponse(
        'success',
        'Booking berhasil dibatalkan'
    );

} catch (Throwable $e) {
    error_log($e->getMessage());

    kirimResponse(
        'error',
        'Terjadi kesalahan saat membatalkan booking',
        null,
        500
    );
}
