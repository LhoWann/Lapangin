<div align="center">

# Lapangin

**Aplikasi booking lapangan futsal, badminton, dan basket**

Tugas Besar Pemrograman Berorientasi Objek · Kelompok 3<br>
Program Studi Sains Data · Fakultas Informatika · Universitas Telkom · 2026

![Java 17](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Swing dan FlatLaf](https://img.shields.io/badge/Swing-FlatLaf%203.7-2D6CDF)
![PHP 8.2](https://img.shields.io/badge/PHP-8.2-777BB4?logo=php&logoColor=white)
![MariaDB 10.4](https://img.shields.io/badge/MariaDB-10.4-003545?logo=mariadb&logoColor=white)
![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/tests-JUnit%205-25A162?logo=junit5&logoColor=white)

<img src="images/jadwal-penyewa.png" alt="Jadwal lapangan pada dashboard penyewa" width="860">

</div>

## Daftar Isi

- [Tentang](#tentang)
- [Fitur](#fitur)
- [Tampilan](#tampilan)
- [Arsitektur](#arsitektur)
- [Teknologi](#teknologi)
- [Struktur Repositori](#struktur-repositori)
- [Memulai](#memulai)
- [Pengujian](#pengujian)
- [Dokumentasi REST API](#dokumentasi-rest-api)
- [Aturan Bisnis](#aturan-bisnis)
- [Keamanan](#keamanan)
- [Batasan yang Diketahui](#batasan-yang-diketahui)
- [Panduan Pengembangan](#panduan-pengembangan)
- [Dokumentasi Proyek](#dokumentasi-proyek)
- [Tim Pengembang](#tim-pengembang)
- [Atribusi](#atribusi)

## Tentang

Lapangin adalah aplikasi desktop untuk memesan lapangan futsal, badminton, dan basket. Penyewa melihat jadwal per tanggal dalam bentuk grid jam dan lapangan, memesan slot, lalu membayar tunai di kasir atau lewat transfer yang dikonfirmasi admin. Admin mengelola data lapangan, memantau seluruh booking, dan mencatat pembayaran.

Aplikasi terdiri atas klien desktop Java Swing, REST API PHP, dan basis data MySQL/MariaDB. Proyek ini juga menjadi sarana menerapkan konsep pemrograman berorientasi objek: *inheritance*, *abstract class*, *interface*, *encapsulation*, dan *polymorphism*.

## Fitur

| Kode | Fitur | Cakupan | Penanggung jawab | Status |
|---|---|---|---|---|
| F1 | Autentikasi dan fondasi | Registrasi penyewa, login, logout, sesi, tema tampilan bersama, format Rupiah dan tanggal | Muhammad Ridwan | Selesai |
| F2 | Kelola lapangan | Tambah, ubah, dan nonaktifkan lapangan futsal, badminton, dan basket | Adhinda Dwi Rahmadilla | Selesai |
| F3 | Jadwal dan booking | Grid jadwal per tanggal dengan filter olahraga dan penanda tarif malam, booking 1 sampai 3 jam dengan rincian harga per jam, pengecekan bentrok, riwayat, pembatalan, dan daftar semua booking untuk admin | Nisrina Hibatullah | Selesai |
| F4 | Pembayaran | Kasir tunai dengan kembalian, transfer dengan konfirmasi admin, dan struk | Auliya Nisa’ Nur Rohmah | Selesai |
| F5 | Laporan pendapatan | Fitur opsional pada dokumen kebutuhan produk (PRD) | – | Tidak dibuat |

Aturan yang berlaku untuk seluruh fitur ada pada bagian [Aturan Bisnis](#aturan-bisnis).

## Tampilan

Jadwal lapangan pada dashboard penyewa ditampilkan di bagian atas halaman ini. Sel "Booking kamu" menandai booking milik penyewa yang sedang login, sedangkan "Terisi" menandai booking penyewa lain. Pilihan olahraga di atas grid menyempitkan kolom ke satu jenis lapangan. Slot futsal yang masih tersedia dan mulai pukul 18.00 atau lebih berlatar kuning dan bertanda "malam" karena berlaku tarif malam. Harga per jam sebuah slot tersedia muncul saat kursor diarahkan ke slot itu.

### Penyewa

<table>
  <tr>
    <td align="center" valign="top"><img src="images/login.png" alt="Halaman login" width="300"><br><sub>Login</sub></td>
    <td align="center" valign="top"><img src="images/registrasi.png" alt="Halaman registrasi penyewa" width="300"><br><sub>Registrasi penyewa</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" colspan="2"><img src="images/jadwal-filter-futsal.png" alt="Jadwal dengan filter olahraga Futsal" width="560"><br><sub>Jadwal dengan filter olahraga Futsal</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top"><img src="images/dialog-booking.png" alt="Dialog booking lapangan" width="300"><br><sub>Dialog booking</sub></td>
    <td align="center" valign="top"><img src="images/dialog-transfer.png" alt="Dialog pembayaran via transfer" width="350"><br><sub>Pembayaran via transfer</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" colspan="2"><img src="images/riwayat-penyewa.png" alt="Tab riwayat booking penyewa" width="560"><br><sub>Riwayat booking dan statusnya</sub></td>
  </tr>
</table>

### Admin

<table>
  <tr>
    <td align="center" valign="top"><img src="images/admin-lapangan.png" alt="Tab kelola lapangan" width="430"><br><sub>Kelola lapangan</sub></td>
    <td align="center" valign="top"><img src="images/admin-semua-booking.png" alt="Tab semua booking" width="430"><br><sub>Semua booking per tanggal</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top"><img src="images/admin-konfirmasi.png" alt="Tab konfirmasi transfer" width="430"><br><sub>Konfirmasi transfer</sub></td>
    <td align="center" valign="top"><img src="images/admin-kasir.png" alt="Tab kasir tunai" width="430"><br><sub>Kasir tunai dan kembalian</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" colspan="2"><img src="images/struk.png" alt="Dialog struk pembayaran" width="300"><br><sub>Struk setelah pembayaran lunas</sub></td>
  </tr>
</table>

## Arsitektur

Klien desktop tidak mengakses basis data secara langsung. Semua data lewat REST API.

```mermaid
flowchart LR
    A["Klien desktop<br/>Java 17, Swing, FlatLaf<br/>view, service, model"] -- "HTTP + JSON" --> B["REST API<br/>PHP 8.2, PDO<br/>auth, lapangan, booking, pembayaran"]
    B -- "SQL" --> C[("MySQL / MariaDB<br/>database lapangin")]
```

Kode Java berada di paket `com.lapangin` dan dibagi menjadi tiga lapisan.

| Paket | Isi |
|---|---|
| `model` | Kelas domain dan logika bisnis: `User`, `Penyewa`, `Admin`, `Lapangan` beserta turunannya, `Booking`, `StatusBooking`, `Pembayaran`, `Tunai`, `Transfer`, `JadwalHarian`, `Struk`, `FormatIndonesia` |
| `service` | Penghubung ke API dan alur aplikasi: `ApiClient`, `ApiException`, `Sesi`, `AuthService`, `LapanganService`, `BookingService`, `PembayaranService` |
| `view` | Antarmuka Swing: frame, panel, dan dialog, serta `Tema` dan `FormPanel` yang dipakai bersama |

Penerapan konsep PBO:

| Konsep | Penerapan |
|---|---|
| *Inheritance* | `Penyewa` dan `Admin` mewarisi `User`; `LapanganFutsal`, `LapanganBadminton`, dan `LapanganBasket` mewarisi `Lapangan` |
| *Abstract class* | `User` dan `Lapangan` |
| *Interface* | `Pembayaran`, diimplementasikan oleh `Tunai` dan `Transfer` |
| *Encapsulation* | Atribut `private` dengan *getter*; status `Booking` hanya berubah lewat *method* |
| *Polymorphism* | `hitungHarga()` pada tiap jenis lapangan, `bukaDashboard()` pada tiap peran, `prosesBayar()` pada tiap jenis pembayaran |

## Teknologi

| Bagian | Teknologi | Keterangan |
|---|---|---|
| Klien desktop | Java 17, Swing, FlatLaf 3.7 | Dikompilasi dengan `release 17`, diuji pada JDK 23 |
| Pengolah JSON | Gson 2.11.0 | Mengubah data JSON menjadi objek Java dan sebaliknya |
| Font judul | Bebas Neue | Dimuat dari berkas, lisensi SIL OFL 1.1 |
| Build dan pengujian | Maven, JUnit 5.11.0 | Surefire 3.2.5 |
| REST API | PHP 8.2 (native), PDO | Diuji pada PHP 8.2.12 |
| Basis data | MySQL/MariaDB | Diuji pada MariaDB 10.4 bawaan XAMPP |

## Struktur Repositori

```text
Lapangin/
├── lapangin-desktop/              Klien desktop Java (Maven)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/lapangin/
│       │   ├── Main.java
│       │   ├── model/             Kelas domain dan logika bisnis
│       │   ├── service/           Akses API, sesi, dan alur aplikasi
│       │   └── view/              Frame, panel, dialog, dan tema
│       ├── main/resources/fonts/  Font Bebas Neue beserta lisensinya
│       └── test/java/             84 tes JUnit 5
├── lapangin-api/                  REST API PHP
│   ├── auth/  lapangan/  booking/  pembayaran/
│   ├── config/database.php        Koneksi PDO
│   └── helpers/                   response.php, harga.php
├── database/lapangin.sql          Skema, data awal lapangan, dan akun admin
├── images/                        Tangkapan layar untuk README ini
└── README.md
```

## Memulai

### Prasyarat

| Kebutuhan | Keterangan |
|---|---|
| Windows 10 atau 11 | Langkah di bawah memakai `mklink` |
| XAMPP | Apache dan MySQL/MariaDB; diuji dengan PHP 8.2 dan MariaDB 10.4 |
| JDK 17 atau lebih baru | Untuk menjalankan klien desktop |
| NetBeans | Sudah menyertakan Maven; IDE lain yang mendukung Maven juga bisa |
| Git | Untuk mengambil kode |

### Langkah

1. Ambil kode:

   ```bash
   git clone https://github.com/LhoWann/Lapangin.git
   ```

2. Buka XAMPP Control Panel, lalu nyalakan **Apache** dan **MySQL**.

3. Import basis data: buka phpMyAdmin, pilih tab **Import**, lalu pilih `database/lapangin.sql`. Skrip ini membuat database `lapangin` beserta semua tabel, enam lapangan awal, dan satu akun admin.

4. Sambungkan folder API ke XAMPP (cukup sekali). Buka Command Prompt sebagai Administrator, lalu jalankan:

   ```bat
   mklink /J C:\xampp\htdocs\lapangin-api "<lokasi repo>\lapangin-api"
   ```

5. Periksa API: buka `http://localhost/lapangin-api/lapangan/list.php` di browser. Hasilnya JSON dengan `"status":"success"` dan daftar enam lapangan.

6. Jalankan aplikasi: buka folder `lapangin-desktop` di NetBeans (**File → Open Project**), lalu **Run**. Kelas utamanya `com.lapangin.Main`.

Jika API berjalan di komputer lain, tambahkan VM option `-Dlapangin.api=http://<ip-komputer>/lapangin-api/` pada **Project Properties → Run**. Tanpa opsi ini, aplikasi memakai `http://localhost/lapangin-api/`.

Koneksi basis data diatur di `lapangin-api/config/database.php` dan memakai bawaan XAMPP: pengguna `root` tanpa kata sandi.

### Akun Demo

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Penyewa | Daftar lewat tautan **Daftar di sini** pada halaman login | Dibuat saat registrasi |

Akun admin bawaan bersifat publik dan hanya untuk demo lokal.

## Pengujian

Tes JUnit 5 tidak memerlukan API maupun basis data yang menyala. Jalankan dari folder `lapangin-desktop`:

```bash
mvn -B -ntp clean test
```

Di NetBeans, klik kanan project lalu pilih **Test**. Hasil terakhir: 84 tes lulus, tanpa kegagalan.

| Paket | Kelas tes | Jumlah tes |
|---|---|---|
| `model` | `BookingTest`, `FormatIndonesiaTest`, `JadwalHarianTest`, `LapanganTest`, `PembayaranTest`, `StrukTest` | 54 |
| `service` | `AuthServiceTest`, `BookingServiceTest`, `SesiTest` | 11 |
| `view` | `BookingDialogTest`, `FormPanelTest`, `JadwalPanelTest`, `TemaTest` | 19 |

Pengujian tambahan pada API dan antarmuka, yaitu uji alur lengkap, uji tampilan, dan uji dua booking bersamaan, dijalankan secara lokal dan tidak disertakan di repositori.

## Dokumentasi REST API

Alamat dasar: `http://localhost/lapangin-api/`. Endpoint GET menerima parameter lewat *query string*, endpoint POST menerima isi permintaan berupa JSON, dan semua endpoint menjawab dengan JSON berformat sama:

```json
{
  "status": "success",
  "message": "Pesan singkat",
  "data": {}
}
```

Pada kesalahan, `status` bernilai `error` dan `message` berisi penjelasannya. Kode HTTP yang dipakai:

| Kode | Arti |
|---|---|
| 200 | Permintaan berhasil |
| 400 | Data yang dikirim tidak valid |
| 401 | Login gagal |
| 404 | Data tidak ditemukan |
| 405 | *Method* HTTP tidak diizinkan |
| 409 | Konflik, misalnya jadwal bentrok, harga sudah berubah, atau username sudah dipakai |
| 500 | Kesalahan pada server |

| Method | Endpoint | Fitur | Fungsi |
|---|---|---|---|
| POST | `auth/register.php` | F1 | Registrasi akun penyewa |
| POST | `auth/login.php` | F1 | Login dan mengambil data pengguna beserta perannya |
| GET | `lapangan/list.php` | F2, F3 | Daftar lapangan; admin dapat menyertakan lapangan nonaktif |
| POST | `lapangan/create.php` | F2 | Menambah lapangan |
| POST | `lapangan/update.php` | F2 | Mengubah data lapangan |
| POST | `lapangan/nonaktifkan.php` | F2 | Menonaktifkan atau mengaktifkan lapangan |
| GET | `booking/jadwal.php` | F3 | Booking aktif pada tanggal tertentu, tanpa nama penyewa |
| POST | `booking/create.php` | F3 | Menyimpan booking setelah memeriksa jam, tanggal, bentrok, dan harga di server dalam satu transaksi |
| GET | `booking/riwayat.php` | F3 | Riwayat booking milik penyewa |
| GET | `booking/semua.php` | F3 | Semua booking pada tanggal tertentu (admin) |
| POST | `booking/batal.php` | F3 | Membatalkan booking berstatus `MENUNGGU_BAYAR` |
| POST | `pembayaran/create.php` | F4 | Mencatat pembayaran tunai atau transfer |
| GET | `pembayaran/menunggu.php` | F4 | Daftar transfer yang menunggu konfirmasi |
| POST | `pembayaran/konfirmasi.php` | F4 | Menerima atau menolak transfer |

Nama parameter setiap endpoint dapat dilihat langsung pada berkas PHP yang bersangkutan.

## Aturan Bisnis

| Kode | Aturan |
|---|---|
| AB-01 | Jam operasional pukul 08.00 sampai 23.00. Booking dilakukan per jam penuh, sehingga jam mulai berada di antara pukul 08.00 dan 22.00. |
| AB-02 | Durasi booking 1 sampai 3 jam, dan jam mulai ditambah durasi tidak boleh lebih dari pukul 23.00. |
| AB-03 | Booking dapat dilakukan untuk hari ini sampai 7 hari ke depan. Jam yang sudah lewat pada hari ini tidak dapat dipilih. |
| AB-04 | Dua booking bentrok jika lapangan dan tanggalnya sama, booking lain tidak berstatus `DIBATALKAN`, serta rentang jamnya beririsan. |
| AB-05 | Futsal: harga per jam, ditambah Rp20.000 untuk setiap jam yang dimulai pukul 18.00 atau lebih (biaya lampu). |
| AB-06 | Badminton: harga per jam dikali durasi (flat). |
| AB-07 | Basket: lapangan *full court* dikenakan dua kali harga per jam; *half court* satu kali. |
| AB-08 | Harga dikunci saat booking dibuat. Perubahan harga lapangan tidak mengubah booking lama. |
| AB-09 | Slot langsung terpakai sejak booking dibuat dengan status `MENUNGGU_BAYAR`. |
| AB-10 | Penyewa hanya dapat membatalkan booking miliknya yang berstatus `MENUNGGU_BAYAR`. Admin dapat membatalkan booking `MENUNGGU_BAYAR` mana pun, misalnya karena penyewa tidak datang. |
| AB-11 | Booking `LUNAS` tidak dapat dibatalkan karena *refund* tidak termasuk lingkup proyek. |
| AB-12 | Pembayaran tunai hanya dicatat oleh admin di kasir. Pembayaran transfer dikirim oleh penyewa dan diverifikasi manual oleh admin. |
| AB-13 | Lapangan hanya dapat dinonaktifkan jika tidak memiliki booking aktif (`MENUNGGU_BAYAR`, `MENUNGGU_KONFIRMASI`, atau `LUNAS`) mulai hari ini. |
| AB-14 | Hanya akun penyewa yang dapat melakukan registrasi. Akun admin dibuat melalui data awal basis data. |

Contoh perhitungan: Futsal A berharga Rp100.000 per jam. Booking pukul 17.00 sampai 19.00 dihitung Rp100.000 untuk jam 17.00 dan Rp120.000 untuk jam 18.00 (ada biaya lampu Rp20.000), sehingga totalnya Rp220.000.

Status booking berubah sesuai alur berikut.

```mermaid
stateDiagram-v2
    direction LR
    [*] --> MENUNGGU_BAYAR: booking dibuat
    MENUNGGU_BAYAR --> MENUNGGU_KONFIRMASI: transfer dikirim penyewa
    MENUNGGU_KONFIRMASI --> LUNAS: admin menerima
    MENUNGGU_KONFIRMASI --> MENUNGGU_BAYAR: admin menolak
    MENUNGGU_BAYAR --> LUNAS: admin mencatat tunai
    MENUNGGU_BAYAR --> DIBATALKAN: dibatalkan penyewa atau admin
    LUNAS --> [*]
    DIBATALKAN --> [*]
```

## Keamanan

Yang sudah diterapkan:

- Semua query yang memuat masukan pengguna memakai *prepared statement* PDO untuk mencegah SQL injection.
- Kata sandi disimpan sebagai hash (`password_hash`) dan tidak dikembalikan oleh API.
- Server menghitung ulang harga dan menolak booking jika harga yang dikirim klien berbeda.
- Pembuatan booking, pembayaran, dan konfirmasi transfer berjalan dalam transaksi dengan penguncian baris (`FOR UPDATE`), sehingga dua permintaan bersamaan tidak menghasilkan booking ganda atau pembayaran ganda.
- Masukan divalidasi di klien dan di server. Pesan kesalahan internal tidak ditampilkan: `display_errors` dimatikan dan kesalahan tak terduga dijawab dengan kode 500 yang umum.
- Dependensi Maven dipindai dengan OSV-Scanner v2.8.0 dan tidak ada kerentanan yang dilaporkan.

Batas yang diterima sesuai rancangan PRD:

- API tidak memakai token sesi. Endpoint admin dapat dipanggil tanpa login, dan tidak ada pembatasan percobaan login.
- Komunikasi memakai HTTP, bukan HTTPS.
- Akun admin bawaan (`admin` / `admin123`) bersifat publik.

Dengan batas tersebut, Lapangin cocok untuk demo di jaringan lokal. Sebelum dipasang di server yang dapat diakses publik, tambahkan token sesi, pemeriksaan peran dan kepemilikan data pada API, serta HTTPS, dan ganti kata sandi admin.

## Batasan yang Diketahui

- Fitur opsional F5 (laporan pendapatan) tidak dibuat.
- Belum ada uang muka (DP), pembayaran QRIS atau Virtual Account, sewa alat, patungan antarpemain, serta foto dan fasilitas lapangan. QRIS dan *payment gateway* (termasuk Virtual Account) berada di luar lingkup PRD, sedangkan fitur lainnya membutuhkan perubahan skema basis data dan API.
- Skrip pengujian alur lengkap, tampilan, dan konkurensi tidak ada di repositori. Yang ada hanya tes JUnit.
- Waktu respons API belum diukur.
- Antarmuka belum diuji oleh pengguna sebenarnya.
- Pengujian dilakukan di Windows 11; sistem operasi lain belum dicoba.

## Panduan Pengembangan

Bagian ini untuk anggota tim yang menambah atau mengubah fitur.

- **Memanggil API dari Java.** Pakai objek `ApiClient`: `get(endpoint)` dan `post(endpoint, body)` mengembalikan `JsonObject`. Jika API membalas error, keduanya melempar `ApiException`; `getKode()` berisi kode HTTP. Untuk pesan yang aman ditampilkan kepada pengguna, pakai `ApiException.pesanUntuk(Throwable)`.
- **Pengguna yang sedang login.** `Sesi.getUserAktif()`.
- **Endpoint PHP baru.** Muat `helpers/response.php` lalu `config/database.php` dengan `require_once`, panggil `wajibMethod('POST')` atau `wajibMethod('GET')`, dan jawab dengan `kirimResponse('success' atau 'error', pesan, data, kodeHttp)`. Contohnya ada di `lapangin-api/auth/login.php`.
- **Tampilan baru.** Pakai `Tema` (warna, font, dan gaya komponen) dan `FormPanel` (form dua kolom dengan pesan kesalahan di bawah field) agar tampilan tetap seragam. Warna baru dijadikan token di `Tema`, dan pasangan warna teks dan latarnya ditambahkan ke `TemaTest` agar kontrasnya terukur.
- **Tes baru.** Letakkan di `src/test/java` pada paket yang sama dengan kelas yang diuji, lalu jalankan `mvn -B -ntp clean test`.
- **Alur Git.** Kerjakan fitur di branch `fitur/<nama>`, jalankan `git pull` sebelum `git push`, lalu gabungkan ke `main`.

## Dokumentasi Proyek

PRD, proposal, dan diagram perancangan (*use case*, arsitektur, *state*, kelas, dan ERD) disimpan di luar repositori ini. Hubungi tim pengembang untuk mendapatkannya.

## Tim Pengembang

| Nama | Fitur |
|---|---|
| Muhammad Ridwan | F1 Autentikasi dan Fondasi, integrasi akhir, serta penyempurnaan UI dan UX |
| Adhinda Dwi Rahmadilla | F2 Kelola Lapangan |
| Nisrina Hibatullah | F3 Jadwal dan Booking |
| Auliya Nisa’ Nur Rohmah | F4 Pembayaran |

Dosen pengampu: Dr. Eng. Abdullah Iskandar, S.St., M.Eng.

## Atribusi

- Font Bebas Neue © 2010 Dharma Type, memakai SIL Open Font License 1.1. Teks lisensi ada di `lapangin-desktop/src/main/resources/fonts/BebasNeue-OFL.txt`.
- Pustaka pihak ketiga: FlatLaf (Apache-2.0), Gson (Apache-2.0), dan JUnit 5 (EPL-2.0).
- Proyek ini dibuat untuk keperluan akademik dan belum memiliki berkas lisensi perangkat lunak.