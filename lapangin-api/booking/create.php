<?php
// POST booking/create.php
// body: user_id, lapangan_id, tanggal, jam_mulai, durasi, total
// Pemilik: Nisrina (F3)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../helpers/harga.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('POST');
$input = bacaInput();

// 1. Pastikan semua data tersedia
$wajib = ['user_id', 'lapangan_id', 'tanggal', 'jam_mulai', 'durasi', 'total'];

foreach ($wajib as $field) {
    if (!isset($input[$field]) || $input[$field] === '') {
        kirimResponse('error', "Data $field wajib diisi", null, 400);
    }
}

// 2. Validasi tipe data
$userId = filter_var($input['user_id'], FILTER_VALIDATE_INT);
$lapanganId = filter_var($input['lapangan_id'], FILTER_VALIDATE_INT);
$jamMulai = filter_var($input['jam_mulai'], FILTER_VALIDATE_INT);
$durasi = filter_var($input['durasi'], FILTER_VALIDATE_INT);
$total = filter_var($input['total'], FILTER_VALIDATE_FLOAT);

if (
    !is_string($input['tanggal']) ||
    $userId === false || $userId < 1 ||
    $lapanganId === false || $lapanganId < 1 ||
    $jamMulai === false ||
    $durasi === false ||
    $total === false || !is_finite($total) || $total <= 0
) {
    kirimResponse('error', 'Format data tidak valid', null, 400);
}

// 3. Validasi jam dan durasi
if ($jamMulai < 8 || $jamMulai > 22) {
    kirimResponse('error', 'Jam mulai harus antara 08.00 dan 22.00', null, 400);
}

if ($durasi < 1 || $durasi > 3) {
    kirimResponse('error', 'Durasi booking harus 1 sampai 3 jam', null, 400);
}

$jamSelesai = $jamMulai + $durasi;

if ($jamSelesai > 23) {
    kirimResponse('error', 'Jam selesai tidak boleh melewati 23.00', null, 400);
}

// 4. Validasi tanggal: hari ini sampai 7 hari ke depan
$zonaWaktu = new DateTimeZone('Asia/Jakarta');
$tanggalBooking = DateTimeImmutable::createFromFormat(
    '!Y-m-d',
    (string) $input['tanggal'],
    $zonaWaktu
);

$hariIni = new DateTimeImmutable('today', $zonaWaktu);
$batasTanggal = $hariIni->modify('+7 days');

if (
    !$tanggalBooking ||
    $tanggalBooking->format('Y-m-d') !== $input['tanggal'] ||
    $tanggalBooking < $hariIni ||
    $tanggalBooking > $batasTanggal
) {
    kirimResponse('error', 'Tanggal booking harus hari ini sampai 7 hari ke depan', null, 400);
}

// Jam yang sudah dimulai pada hari ini tidak bisa dipesan
$sekarang = new DateTimeImmutable('now', $zonaWaktu);

if ($tanggalBooking == $hariIni && $jamMulai <= (int) $sekarang->format('G')) {
    kirimResponse('error', 'Jam booking sudah lewat', null, 400);
}

try {
    $pdo->beginTransaction();

    // 5. Pastikan lapangan tersedia dan kunci baris selama pengecekan
    $cekLapangan = $pdo->prepare(
        "SELECT id, jenis, harga_per_jam, full_court FROM lapangan WHERE id = ? AND aktif = 1 FOR UPDATE"
    );
    $cekLapangan->execute([$lapanganId]);
    $lapangan = $cekLapangan->fetch();

    if (!$lapangan) {
        $pdo->rollBack();
        kirimResponse('error', 'Lapangan tidak ditemukan atau tidak aktif', null, 404);
    }

    // Pastikan penyewa terdaftar
    $cekUser = $pdo->prepare("SELECT id FROM users WHERE id = ? AND role = 'penyewa'");
    $cekUser->execute([$userId]);

    if (!$cekUser->fetch()) {
        $pdo->rollBack();
        kirimResponse('error', 'Penyewa tidak ditemukan', null, 404);
    }

    // Harga dihitung ulang dari data lapangan; total dari klien hanya dicocokkan
    $totalServer = hitungTotalBooking($lapangan, $jamMulai, $durasi);

    if (abs($totalServer - $total) > 0.005) {
        $pdo->rollBack();
        kirimResponse('error', 'Harga lapangan berubah, muat ulang jadwal', null, 409);
    }

    // 6. Cek apakah jadwal bentrok dengan booking lain
    $cek = $pdo->prepare(
        "SELECT COUNT(*) FROM booking
         WHERE lapangan_id = ?
         AND tanggal = ?
         AND status <> 'DIBATALKAN'
         AND jam_mulai < ?
         AND (jam_mulai + durasi) > ?"
    );

    $cek->execute([
        $lapanganId,
        $input['tanggal'],
        $jamSelesai,
        $jamMulai
    ]);

    if ($cek->fetchColumn() > 0) {
        $pdo->rollBack();
        kirimResponse('error', 'Jadwal bentrok dengan booking lain', null, 409);
    }

    // 7. Simpan booking ke database
    $insert = $pdo->prepare(
        "INSERT INTO booking
         (user_id, lapangan_id, tanggal, jam_mulai, durasi, total)
         VALUES (?, ?, ?, ?, ?, ?)"
    );

    $insert->execute([
        $userId,
        $lapanganId,
        $input['tanggal'],
        $jamMulai,
        $durasi,
        $totalServer
    ]);

    $bookingId = (int) $pdo->lastInsertId();

    $pdo->commit();

    // 8. Kirim respons berhasil
    kirimResponse(
        'success',
        'Booking berhasil dibuat',
        ['id' => $bookingId]
    );

} catch (Throwable $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    error_log($e->getMessage());
    kirimResponse('error', 'Terjadi kesalahan pada server', null, 500);
}
