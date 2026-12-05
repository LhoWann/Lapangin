<?php
// GET pembayaran/menunggu.php -> transfer berstatus MENUNGGU beserta data booking, lapangan, dan nama penyewa
// Pemilik: Auliya (F4)
require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('GET');

$sql = "SELECT p.id AS pembayaran_id, p.nama_bank, p.no_referensi, p.jumlah,
               b.id, b.user_id, b.tanggal, b.jam_mulai, b.durasi, b.total, b.status, u.nama AS nama_penyewa,
               l.id AS lapangan_id, l.nama, l.jenis, l.harga_per_jam, l.jenis_rumput, l.nomor_court, l.full_court, l.aktif
        FROM pembayaran p
        JOIN booking b ON b.id = p.booking_id
        JOIN lapangan l ON l.id = b.lapangan_id
        JOIN users u ON u.id = b.user_id
        WHERE p.status = 'MENUNGGU' AND p.metode = 'transfer'
        ORDER BY p.created_at";

$rows = $pdo->query($sql)->fetchAll();

foreach ($rows as &$row) {
    foreach (['pembayaran_id', 'id', 'user_id', 'jam_mulai', 'durasi', 'lapangan_id', 'aktif'] as $kolom) {
        $row[$kolom] = (int) $row[$kolom];
    }
    foreach (['jumlah', 'total', 'harga_per_jam'] as $kolom) {
        $row[$kolom] = (float) $row[$kolom];
    }
    $row['nomor_court'] = $row['nomor_court'] === null ? null : (int) $row['nomor_court'];
    $row['full_court'] = $row['full_court'] === null ? null : (int) $row['full_court'];
}
unset($row);

kirimResponse('success', 'Transfer menunggu konfirmasi', $rows);