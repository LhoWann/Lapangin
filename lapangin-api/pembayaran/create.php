<?php
// POST pembayaran/create.php
// Pembayaran tunai dan transfer
// Pemilik: Auliya Nisa' Nur Rohmah (F4)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('POST');

$input = bacaInput();

// Validasi ID booking
$bookingId = filter_var(
    $input['booking_id'] ?? null,
    FILTER_VALIDATE_INT,
    ['options' => ['min_range' => 1]]
);

$metode = $input['metode'] ?? '';

// Validasi data utama pembayaran
if ($bookingId === false ||
    !in_array($metode, ['tunai', 'transfer'], true)) {

    kirimResponse(
        'error',
        'Data pembayaran tidak lengkap atau tidak valid',
        null,
        400
    );
}

// Inisialisasi atribut pembayaran
$uangDiterima = null;
$namaBank = null;
$noReferensi = null;

// Validasi pembayaran tunai
if ($metode === 'tunai') {

    $inputUang = $input['uang_diterima'] ?? null;

    if (!is_numeric($inputUang)) {

        kirimResponse(
            'error',
            'Nominal uang diterima tidak valid',
            null,
            400
        );
    }

    $uangDiterima = (float) $inputUang;

    // Sesuai kapasitas DECIMAL(10,2) pada database
    if (!is_finite($uangDiterima) ||
        $uangDiterima < 0 ||
        $uangDiterima > 99999999.99 ||
        round($uangDiterima, 2) != $uangDiterima) {

        kirimResponse(
            'error',
            'Nominal uang diterima tidak valid',
            null,
            400
        );
    }

// Validasi pembayaran transfer
} else {

    $inputBank = $input['nama_bank'] ?? '';
    $inputReferensi = $input['no_referensi'] ?? '';

    if (!is_string($inputBank) ||
        !is_string($inputReferensi)) {

        kirimResponse(
            'error',
            'Data transfer tidak valid',
            null,
            400
        );
    }

    $namaBank = trim($inputBank);
    $noReferensi = trim($inputReferensi);

    // Nama bank maksimal 30 karakter
    if (preg_match('/^.{1,30}$/us', $namaBank) !== 1) {

        kirimResponse(
            'error',
            'Nama bank wajib diisi dan maksimal 30 karakter',
            null,
            400
        );
    }

    // Nomor referensi minimal 6 dan maksimal 50 karakter
    if (preg_match('/^.{6,50}$/us', $noReferensi) !== 1) {

        kirimResponse(
            'error',
            'Nomor referensi harus terdiri dari 6-50 karakter',
            null,
            400
        );
    }
}

try {

    // Memulai transaksi database
    $pdo->beginTransaction();

    // Mengunci data booking untuk mencegah pembayaran ganda
    $cek = $pdo->prepare(
        'SELECT total, status
         FROM booking
         WHERE id = ?
         FOR UPDATE'
    );

    $cek->execute([$bookingId]);

    $booking = $cek->fetch();

    // Memastikan booking tersedia
    if (!$booking) {

        $pdo->rollBack();

        kirimResponse(
            'error',
            'Booking tidak ditemukan',
            null,
            404
        );
    }

    // Hanya booking yang belum dibayar dapat diproses
    if ($booking['status'] !== 'MENUNGGU_BAYAR') {

        $pdo->rollBack();

        kirimResponse(
            'error',
            'Booking ini tidak sedang menunggu pembayaran',
            null,
            409
        );
    }

    // Menggunakan total dari database,
    // bukan nominal yang dikirim pengguna
    $total = (float) $booking['total'];

    // Validasi kecukupan uang tunai
    if ($metode === 'tunai' && $uangDiterima < $total) {

        $kekurangan = $total - $uangDiterima;

        $pdo->rollBack();

        kirimResponse(
            'error',
            'Uang kurang Rp' .
            number_format($kekurangan, 0, ',', '.'),
            null,
            400
        );
    }

    // Menentukan status pembayaran
    $statusPembayaran = $metode === 'tunai'
        ? 'DITERIMA'
        : 'MENUNGGU';

    // Menentukan status booking
    $statusBooking = $metode === 'tunai'
        ? 'LUNAS'
        : 'MENUNGGU_KONFIRMASI';

    // Menghitung kembalian pembayaran tunai
    $kembalian = $metode === 'tunai'
        ? round($uangDiterima - $total, 2)
        : null;

    // Menyimpan transaksi ke tabel pembayaran
    $simpan = $pdo->prepare(
        'INSERT INTO pembayaran (
            booking_id,
            metode,
            jumlah,
            uang_diterima,
            nama_bank,
            no_referensi,
            status
        ) VALUES (?, ?, ?, ?, ?, ?, ?)'
    );

    $simpan->execute([
        $bookingId,
        $metode,
        $total,
        $uangDiterima,
        $namaBank,
        $noReferensi,
        $statusPembayaran
    ]);

    // Memperbarui status pada tabel booking
    $ubah = $pdo->prepare(
        'UPDATE booking
         SET status = ?
         WHERE id = ?'
    );

    $ubah->execute([
        $statusBooking,
        $bookingId
    ]);

    // Menyimpan seluruh perubahan
    $pdo->commit();

} catch (PDOException $e) {

    // Membatalkan transaksi jika terjadi kesalahan
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    kirimResponse(
        'error',
        'Gagal menyimpan pembayaran',
        null,
        500
    );
}

// Mengirim respons keberhasilan ke aplikasi Java
kirimResponse(
    'success',
    'Pembayaran berhasil dicatat',
    [
        'booking_id' => $bookingId,
        'metode' => $metode,
        'jumlah' => $total,
        'kembalian' => $kembalian,
        'status_pembayaran' => $statusPembayaran,
        'status_booking' => $statusBooking
    ]
);