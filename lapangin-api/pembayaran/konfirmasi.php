<?php
// POST pembayaran/konfirmasi.php
// Konfirmasi penerimaan atau penolakan transfer
// Pemilik: Auliya Nisa' Nur Rohmah (F4)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('POST');

$input = bacaInput();

// Validasi ID pembayaran
$pembayaranId = filter_var(
    $input['pembayaran_id'] ?? null,
    FILTER_VALIDATE_INT,
    ['options' => ['min_range' => 1]]
);

$aksi = $input['aksi'] ?? '';

// Validasi data konfirmasi
if ($pembayaranId === false ||
    !in_array($aksi, ['terima', 'tolak'], true)) {

    kirimResponse(
        'error',
        'Data konfirmasi tidak lengkap atau tidak valid',
        null,
        400
    );
}

try {

    // Memulai transaksi database
    $pdo->beginTransaction();

    // Mengambil dan mengunci data pembayaran dan booking
    $cek = $pdo->prepare(
        'SELECT
            p.status AS status_pembayaran,
            p.metode,
            b.id AS booking_id,
            b.status AS status_booking
         FROM pembayaran p
         JOIN booking b ON b.id = p.booking_id
         WHERE p.id = ?
         FOR UPDATE'
    );

    $cek->execute([$pembayaranId]);

    $data = $cek->fetch();

    // Memastikan pembayaran tersedia
    if (!$data) {

        $pdo->rollBack();

        kirimResponse(
            'error',
            'Pembayaran tidak ditemukan',
            null,
            404
        );
    }

    // Hanya pembayaran transfer yang dapat dikonfirmasi
    if ($data['metode'] !== 'transfer') {

        $pdo->rollBack();

        kirimResponse(
            'error',
            'Hanya pembayaran transfer yang dapat dikonfirmasi',
            null,
            400
        );
    }

    // Memastikan pembayaran belum pernah diproses
    if ($data['status_pembayaran'] !== 'MENUNGGU' ||
        $data['status_booking'] !== 'MENUNGGU_KONFIRMASI') {

        $pdo->rollBack();

        kirimResponse(
            'error',
            'Pembayaran ini sudah diproses atau tidak dapat dikonfirmasi',
            null,
            409
        );
    }

    // Menentukan hasil konfirmasi admin
    $terima = $aksi === 'terima';

    // Menentukan status pembayaran
    $statusPembayaran = $terima
        ? 'DITERIMA'
        : 'DITOLAK';

    // Menentukan status booking
    $statusBooking = $terima
        ? 'LUNAS'
        : 'MENUNGGU_BAYAR';

    // Memperbarui tabel pembayaran
    $ubahPembayaran = $pdo->prepare(
        'UPDATE pembayaran
         SET status = ?
         WHERE id = ?'
    );

    $ubahPembayaran->execute([
        $statusPembayaran,
        $pembayaranId
    ]);

    // Memperbarui tabel booking
    $ubahBooking = $pdo->prepare(
        'UPDATE booking
         SET status = ?
         WHERE id = ?'
    );

    $ubahBooking->execute([
        $statusBooking,
        $data['booking_id']
    ]);

    // Menyimpan seluruh perubahan database
    $pdo->commit();

} catch (PDOException $e) {

    // Membatalkan transaksi jika terjadi kesalahan
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    kirimResponse(
        'error',
        'Gagal memproses konfirmasi pembayaran',
        null,
        500
    );
}

// Mengirim respons keberhasilan ke aplikasi Java
kirimResponse(
    'success',
    $terima
        ? 'Transfer berhasil diterima'
        : 'Transfer ditolak, penyewa dapat membayar ulang',
    [
        'pembayaran_id' => $pembayaranId,
        'booking_id' => (int) $data['booking_id'],
        'status_pembayaran' => $statusPembayaran,
        'status_booking' => $statusBooking
    ]
);