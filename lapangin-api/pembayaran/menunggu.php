<?php
// GET pembayaran/menunggu.php
// Menampilkan daftar transfer yang menunggu konfirmasi admin
// Pemilik: Auliya Nisa' Nur Rohmah (F4)

require_once __DIR__ . '/../helpers/response.php';
require_once __DIR__ . '/../config/database.php';

wajibMethod('GET');

try {

    // Mengambil data pembayaran, booking, lapangan,
    // dan informasi penyewa
    $sql = "SELECT
                p.id AS pembayaran_id,
                p.nama_bank,
                p.no_referensi,
                p.jumlah,
                b.id,
                b.user_id,
                b.tanggal,
                b.jam_mulai,
                b.durasi,
                b.total,
                b.status,
                u.nama AS nama_penyewa,
                l.id AS lapangan_id,
                l.nama,
                l.jenis,
                l.harga_per_jam,
                l.jenis_rumput,
                l.nomor_court,
                l.full_court,
                l.aktif
            FROM pembayaran p
            JOIN booking b ON b.id = p.booking_id
            JOIN lapangan l ON l.id = b.lapangan_id
            JOIN users u ON u.id = b.user_id
            WHERE p.status = 'MENUNGGU'
                AND p.metode = 'transfer'
                AND b.status = 'MENUNGGU_KONFIRMASI'
            ORDER BY p.created_at ASC, p.id ASC";

    // Menjalankan query database
    $rows = $pdo->query($sql)->fetchAll();

    // Menyesuaikan tipe data agar kompatibel
    // dengan model Java dan format JSON
    foreach ($rows as &$row) {

        // Konversi kolom bertipe integer
        foreach ([
            'pembayaran_id',
            'id',
            'user_id',
            'jam_mulai',
            'durasi',
            'lapangan_id',
            'aktif'
        ] as $kolom) {

            $row[$kolom] = (int) $row[$kolom];
        }

        // Konversi kolom bertipe numerik
        foreach ([
            'jumlah',
            'total',
            'harga_per_jam'
        ] as $kolom) {

            $row[$kolom] = (float) $row[$kolom];
        }

        // Mempertahankan nilai NULL
        // untuk atribut khusus jenis lapangan
        $row['nomor_court'] =
            $row['nomor_court'] === null
            ? null
            : (int) $row['nomor_court'];

        $row['full_court'] =
            $row['full_court'] === null
            ? null
            : (int) $row['full_court'];
    }

    unset($row);

} catch (PDOException $e) {

    // Menangani kesalahan pengambilan data
    kirimResponse(
        'error',
        'Gagal mengambil daftar pembayaran transfer',
        null,
        500
    );
}

// Mengirim daftar pembayaran ke aplikasi Java
kirimResponse(
    'success',
    'Transfer menunggu konfirmasi',
    $rows
);