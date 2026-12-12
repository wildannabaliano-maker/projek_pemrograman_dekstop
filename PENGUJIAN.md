# Checklist Pengujian SIPEKA

Status pada dokumen ini adalah **skenario pengujian yang harus dijalankan di komputer pengguna**. Koneksi ke server MySQL/MariaDB dan klik GUI pada mesin pengguna tidak dapat diverifikasi dari lingkungan pembuatan ZIP.

| No. | Pengujian | Langkah | Hasil yang diharapkan |
|---:|---|---|---|
| 1 | Build project | NetBeans → Clean and Build | Maven menampilkan `BUILD SUCCESS`. |
| 2 | Login admin | Masuk dengan `admin` / `Admin123!` | Dashboard Admin terbuka tanpa pesan error. |
| 3 | Kontras tombol | Periksa tombol Masuk, Daftar, menu sidebar, Cari, Tambah Akun, Keluar, dan Muat Ulang | Teks terbaca jelas; tombol tidak menyatu dengan background; menu aktif terlihat. |
| 4 | Dashboard Admin | Buka Dashboard dan tekan Muat ulang | Kartu jumlah warga, akun aktif, draf, menunggu, valid, ditolak, foto ulang, dan terkunci tampil dari database. |
| 5 | Data Pengguna | Buka Data Pengguna | Tabel akun tampil; tidak muncul error `JSON_ARRAYAGG does not exist`. |
| 6 | Data Warga dummy | Buka Data Warga atau cari `warga.demo` | Terlihat satu baris `Budi Santoso (DATA DUMMY)` dengan NIK tersamar, jika seeder aktif. |
| 7 | Login Warga dummy | Masuk dengan `warga.demo` / `WargaDemo123!` | Dashboard Warga terbuka dan menampilkan status Draf bila opsi master tersedia saat seeding. |
| 8 | Idempotensi seeder | Tutup dan jalankan ulang aplikasi | Akun/data dummy tidak dibuat berulang. |
| 9 | Dashboard Desa | Masuk dengan `desa` / `Desa123!` | Kartu antrean, valid, ditolak, dan foto ulang tampil dari database. |
| 10 | Navigasi | Pindah Dashboard → Data Pengguna → Dashboard beberapa kali | Panel lama tidak menumpuk; tampilan tetap responsif. |

## Catatan
- Seed dummy tidak mengunggah file foto dan tidak mengirim pengajuan menjadi `menunggu`; status contoh tetap `draft`.
- Bila data master opsi belum tersedia, seeder tetap membuat akun dan data Warga, tetapi tidak membuat pengajuan draf/anggota karena relasi opsi wajib belum tersedia.
- Jangan jalankan `database/sipeka_bansos.sql` pada database aktif tanpa backup. Skrip instalasi tersebut menjalankan `DROP TABLE` dan menggunakan nama database tetap `sipeka_bansos`.
- Pengujian tombol/dashboard di atas belum diklaim lulus sebelum dijalankan di NetBeans dan database lokal pengguna.


## Pemeriksaan modul pengajuan, final, log, dan laporan

| Menu | Pemeriksaan | Hasil yang diharapkan |
|---|---|---|
| Data Pengajuan | Buka menu, cari nama/NIK/alamat, lalu ubah filter status | Baris dari tabel `pengajuan` tampil; pencarian dan filter mengubah hasil. Jika belum ada pengajuan, muncul pesan data kosong, bukan panel placeholder. |
| Daftar Valid & Kunci | Buka menu sebagai Admin, lalu gunakan Muat Ulang. Bila ada pengajuan `valid`, lakukan penguncian setelah konfirmasi. | Daftar `valid`/`terkunci` tampil; penguncian mengisi `skor_beku`, mengubah status menjadi `terkunci`, serta mencatat riwayat dan log dalam satu transaksi. |
| Log Aktivitas | Buka menu dan cari aksi/nama pengguna | Data dari `log_aktivitas` tampil dengan pelaku, peran, aksi, target, rincian, IP, dan waktu. |
| Laporan | Buka menu, pilih filter status, lalu Ekspor CSV | Tabel mengikuti data pengajuan dan filter; CSV berisi baris yang tampil pada tabel. |

**Batas verifikasi:** kompilasi source Java diperiksa dengan Java 17; koneksi ke MySQL lokal, hasil query pada database pengguna, operasi penguncian, dan ekspor dari GUI tetap harus diuji di komputer pengguna.
