# SIPEKA — Java Swing + MySQL/MariaDB

Project Maven untuk dibuka di Apache NetBeans. Kode dipisah menjadi `model`, `dao`, `service`, `view`, `util`, `config`, dan `database`.

## Teknologi
- Java 17+ dan Java Swing
- Apache NetBeans + Maven
- MySQL/MariaDB melalui JDBC (MySQL Connector/J)
- BCrypt untuk hash kata sandi

## Database dan koneksi

Aplikasi membaca koneksi dari `config/db.properties`. Pertahankan nama database yang memang sudah dipakai di phpMyAdmin; nama database adalah bagian setelah `localhost:3306/` pada `db.url`.

Contoh konfigurasi lokal: 

```properties
db.url=jdbc:mysql://localhost:3306/nama_database_kamu?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true
db.username=root
db.password=
app.seed-demo-resident=true
```

**Penting untuk salinan project ini:** `config/db.properties` yang disertakan tetap mengarah ke database yang digunakan saat project ini diserahkan (`projekpemdeksdb`). Jangan mengganti nama database jika database itu memang yang sudah berisi tabel SIPEKA. File `database/sipeka_bansos.sql` merupakan skrip instalasi baru yang membuat database bernama `sipeka_bansos` dan menghapus/membuat ulang tabel dengan nama yang sama. Jangan impor skrip tersebut ke database aktif yang berisi data penting. Gunakan hanya untuk instalasi database baru atau setelah backup dan memastikan targetnya benar.

## Perubahan perbaikan pada versi ini

- Tombol memakai skin Swing yang menetapkan warna, foreground, background, border, dan status hover secara eksplisit. Tombol menu sidebar sekarang lebih gelap dari latar sidebar, dan menu terpilih memiliki penanda aktif.
- Dashboard per peran memakai kartu ringkasan yang mengambil angka langsung dari tabel MySQL/MariaDB. Tombol **Muat ulang** membaca ulang data.
- DAO membaca baris melalui JDBC `ResultSet` biasa dan tidak lagi meminta fungsi SQL `JSON_ARRAYAGG`/`JSON_OBJECT`. Ini mengatasi keterbatasan server MariaDB/MySQL tertentu yang tidak menyediakan fungsi agregasi JSON tersebut.
- Navigasi mengganti panel aktif tanpa menumpuk panel lama, sehingga perpindahan menu tidak terus menambah komponen di memori.
- Menu **Data Pengajuan** sekarang memuat daftar seluruh pengajuan dengan pencarian dan filter status dari tabel `pengajuan`.
- Menu **Daftar Valid & Kunci** sekarang menampilkan pengajuan berstatus `valid` dan `terkunci`, termasuk skor beku. Tombol penguncian memproses perubahan status, skor beku, riwayat, dan log dalam satu transaksi.
- Menu **Log Aktivitas** sekarang membaca tabel `log_aktivitas`, menyediakan pencarian, dan menampilkan identitas pelaku, aksi, target, rincian, alamat IP, serta waktu.
- Menu **Laporan** sekarang menampilkan data pengajuan dari database, menyediakan filter status, dan ekspor CSV sesuai data yang sedang ditampilkan.
- Jika suatu tabel belum berisi baris, halaman menampilkan informasi bahwa data belum tersedia; jika query gagal, pesan kesalahan database ditampilkan terpisah dari keadaan data kosong.
- Pesan awal koneksi database tidak lagi menyuruh impor SQL secara otomatis; pesan mengarahkan pengguna memeriksa koneksi dan struktur database.

## Akun demo

Akun admin dan desa dibuat otomatis saat aplikasi pertama kali dijalankan, hanya jika username belum ada:

| Peran | Username | Password |
|---|---|---|
| Admin RT | `admin` | `Admin123!` |
| Pemerintahan Desa | `desa` | `Desa123!` |
| Warga uji | `warga.demo` | `WargaDemo123!` |

Akun Warga uji dibuat satu kali saat `app.seed-demo-resident=true`. Data ditandai jelas sebagai **DATA DUMMY**, menggunakan NIK contoh `0000000000000001`, alamat contoh, satu pengajuan berstatus `draft`, dan satu anggota keluarga contoh jika opsi penilaian pada tabel `opsi_kriteria` tersedia. Data ini tidak memiliki foto rumah dan tidak boleh dikirim sebagai pengajuan nyata. Seeder tidak menggandakan data jika username atau NIK contoh sudah ada.

Untuk menonaktifkan pembuatan otomatis setelah data dummy tercipta, ubah menjadi:

```properties
app.seed-demo-resident=false
```

Ganti password akun demo sebelum aplikasi dipakai dengan data sungguhan. Jangan memakai NIK atau data dummy sebagai identitas nyata.

## Cara membuka dan menjalankan
1. Ekstrak ZIP.
2. Buka NetBeans → **File → Open Project**. Pilih folder yang berisi `pom.xml`.
3. Pastikan MySQL/MariaDB aktif dan `config/db.properties` menunjuk database yang benar.
4. Klik kanan project → **Clean and Build**.
5. Jalankan project dengan **Run** atau **F6** (`sipeka.Main`).

Apache hanya diperlukan bila phpMyAdmin lokal kamu bergantung pada Apache; aplikasi Swing berkomunikasi langsung dengan MySQL/MariaDB.

## Struktur kode
- `model/`: model pengguna dan sesi.
- `dao/`: query dan pemetaan hasil JDBC.
- `service/`: autentikasi, akses, penilaian, pengajuan, validasi, laporan, dan data demo.
- `view/`: form login, pendaftaran, dashboard, navigasi, dan panel modul.
- `util/`: konfigurasi tampilan, validasi, keamanan password, CSV, dan sesi.
- `database/`: skrip struktur dan data master untuk instalasi baru.

## Batas implementasi yang harus disampaikan

Perbaikan ini secara khusus membenahi warna tombol, pemuatan data daftar yang sebelumnya memakai `JSON_ARRAYAGG`, dashboard ringkasan, dan seeding satu warga uji. Project masih belum boleh diklaim sebagai produk final yang seluruhnya bebas bug atau memenuhi semua alur PRD. Sejumlah menu lain masih berupa panel informasi/kerangka dan belum seluruhnya tersambung sebagai alur operasional lengkap, termasuk CRUD penuh warga/anggota keluarga, unggah foto, validasi desa, penguncian daftar final, ekspor/cetak laporan, serta log aktivitas end-to-end. Fitur tersebut perlu implementasi dan uji integrasi lanjutan sebelum dipakai dengan data nyata.

### Catatan perbaikan login (4 Desember 2026)
Nilai kolom `pengguna.aktif` dari JDBC dapat diterima sebagai `Boolean` (`true`/`false`) oleh driver tertentu. Normalisasi nilai pada `AuthService` kini menangani Boolean, Number, serta teks `true`/`false`, sehingga login tidak lagi gagal dengan pesan `For input string: "true"`.
