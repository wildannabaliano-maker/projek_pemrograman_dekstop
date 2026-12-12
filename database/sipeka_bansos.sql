-- SIPEKA database schema + seed master data
-- Jalankan/import berkas ini melalui phpMyAdmin.
CREATE DATABASE IF NOT EXISTS sipeka_bansos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sipeka_bansos;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS kondisi_khusus_pengajuan;
DROP TABLE IF EXISTS foto_rumah;
DROP TABLE IF EXISTS anggota_keluarga;
DROP TABLE IF EXISTS riwayat_pengajuan;
DROP TABLE IF EXISTS log_aktivitas;
DROP TABLE IF EXISTS percobaan_masuk;
DROP TABLE IF EXISTS pengajuan;
DROP TABLE IF EXISTS opsi_kriteria;
DROP TABLE IF EXISTS kriteria;
DROP TABLE IF EXISTS pengaturan_rt;
DROP TABLE IF EXISTS warga;
DROP TABLE IF EXISTS pengguna;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE pengguna (
  id_pengguna INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  nama_lengkap VARCHAR(100) NOT NULL,
  username VARCHAR(32) NOT NULL UNIQUE,
  password_hash VARCHAR(60) NOT NULL,
  peran ENUM('admin','pemerintah desa','warga') NOT NULL,
  aktif TINYINT(1) NOT NULL DEFAULT 1,
  waktu_dibuat DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  terakhir_login DATETIME NULL
) ENGINE=InnoDB;

CREATE TABLE warga (
  id_warga INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_pengguna INT UNSIGNED NOT NULL UNIQUE,
  nik CHAR(16) NOT NULL UNIQUE,
  no_kk CHAR(16) NULL,
  status_keluarga VARCHAR(30) NULL,
  CONSTRAINT fk_warga_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE kriteria (
  id_kriteria INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  kode VARCHAR(30) NOT NULL UNIQUE,
  nama VARCHAR(100) NOT NULL,
  bobot TINYINT UNSIGNED NOT NULL,
  aktif TINYINT(1) NOT NULL DEFAULT 1,
  CHECK (bobot <= 100)
) ENGINE=InnoDB;

CREATE TABLE opsi_kriteria (
  id_opsi INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_kriteria INT UNSIGNED NOT NULL,
  kelompok VARCHAR(30) NOT NULL,
  label VARCHAR(150) NOT NULL,
  nilai TINYINT UNSIGNED NOT NULL,
  aktif TINYINT(1) NOT NULL DEFAULT 1,
  UNIQUE KEY uq_opsi_kelompok_label (kelompok,label),
  CONSTRAINT fk_opsi_kriteria FOREIGN KEY (id_kriteria) REFERENCES kriteria(id_kriteria) ON DELETE RESTRICT,
  CHECK (nilai <= 100)
) ENGINE=InnoDB;

CREATE TABLE pengajuan (
  id_pengajuan INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_warga INT UNSIGNED NOT NULL UNIQUE,
  alamat VARCHAR(255) NOT NULL,
  rt VARCHAR(5) NOT NULL,
  rw VARCHAR(5) NOT NULL,
  kontak VARCHAR(20) NOT NULL,
  jumlah_tanggungan TINYINT UNSIGNED NOT NULL,
  id_penghasilan INT UNSIGNED NOT NULL,
  id_pekerjaan INT UNSIGNED NOT NULL,
  id_lantai INT UNSIGNED NOT NULL,
  id_dinding INT UNSIGNED NOT NULL,
  id_atap INT UNSIGNED NOT NULL,
  id_sanitasi INT UNSIGNED NOT NULL,
  nilai_konfirmasi_rumah TINYINT UNSIGNED NULL,
  catatan_warga VARCHAR(400) NULL,
  catatan_petugas VARCHAR(400) NULL,
  skor_total DECIMAL(5,2) NOT NULL DEFAULT 0,
  skor_beku DECIMAL(5,2) NULL,
  id_validator INT UNSIGNED NULL,
  status ENUM('draft','menunggu','foto_ulang','ditolak','valid','terkunci') NOT NULL DEFAULT 'draft',
  waktu_dibuat DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  waktu_kirim DATETIME NULL,
  waktu_validasi DATETIME NULL,
  waktu_kunci DATETIME NULL,
  UNIQUE KEY uq_pengajuan_warga (id_warga),
  CONSTRAINT fk_pengajuan_warga FOREIGN KEY (id_warga) REFERENCES warga(id_warga) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_penghasilan FOREIGN KEY (id_penghasilan) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_pekerjaan FOREIGN KEY (id_pekerjaan) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_lantai FOREIGN KEY (id_lantai) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_dinding FOREIGN KEY (id_dinding) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_atap FOREIGN KEY (id_atap) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_sanitasi FOREIGN KEY (id_sanitasi) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT,
  CONSTRAINT fk_pengajuan_validator FOREIGN KEY (id_validator) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL,
  CHECK (jumlah_tanggungan <= 20),
  CHECK (nilai_konfirmasi_rumah IS NULL OR nilai_konfirmasi_rumah <= 100)
) ENGINE=InnoDB;

CREATE TABLE anggota_keluarga (
  id_anggota INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_pengajuan INT UNSIGNED NOT NULL,
  nama VARCHAR(100) NOT NULL,
  nik CHAR(16) NULL,
  hubungan VARCHAR(40) NOT NULL,
  usia TINYINT UNSIGNED NOT NULL,
  keterangan VARCHAR(150) NULL,
  CONSTRAINT fk_anggota_pengajuan FOREIGN KEY (id_pengajuan) REFERENCES pengajuan(id_pengajuan) ON DELETE CASCADE,
  CHECK (usia <= 120)
) ENGINE=InnoDB;

CREATE TABLE kondisi_khusus_pengajuan (
  id_kondisi INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_pengajuan INT UNSIGNED NOT NULL,
  id_opsi INT UNSIGNED NOT NULL,
  UNIQUE KEY uq_pengajuan_kondisi (id_pengajuan,id_opsi),
  CONSTRAINT fk_kondisi_pengajuan FOREIGN KEY (id_pengajuan) REFERENCES pengajuan(id_pengajuan) ON DELETE CASCADE,
  CONSTRAINT fk_kondisi_opsi FOREIGN KEY (id_opsi) REFERENCES opsi_kriteria(id_opsi) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE foto_rumah (
  id_foto INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_pengajuan INT UNSIGNED NOT NULL,
  kategori ENUM('depan','ruang_utama','dapur','atap') NOT NULL,
  nama_asli VARCHAR(255) NOT NULL,
  nama_file VARCHAR(255) NOT NULL,
  path_file VARCHAR(500) NOT NULL,
  mime_type VARCHAR(80) NOT NULL,
  ukuran_byte INT UNSIGNED NOT NULL,
  waktu_upload DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_foto_kategori (id_pengajuan,kategori),
  CONSTRAINT fk_foto_pengajuan FOREIGN KEY (id_pengajuan) REFERENCES pengajuan(id_pengajuan) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE riwayat_pengajuan (
  id_riwayat INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_pengajuan INT UNSIGNED NOT NULL,
  id_pengguna INT UNSIGNED NULL,
  status_lama VARCHAR(20) NULL,
  status_baru VARCHAR(20) NOT NULL,
  aksi VARCHAR(50) NOT NULL,
  catatan VARCHAR(400) NULL,
  waktu DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_riwayat_pengajuan FOREIGN KEY (id_pengajuan) REFERENCES pengajuan(id_pengajuan) ON DELETE CASCADE,
  CONSTRAINT fk_riwayat_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE log_aktivitas (
  id_log BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  id_pengguna INT UNSIGNED NULL,
  peran VARCHAR(30) NULL,
  aksi VARCHAR(60) NOT NULL,
  target VARCHAR(60) NULL,
  id_target VARCHAR(60) NULL,
  rincian VARCHAR(500) NULL,
  alamat_ip VARCHAR(45) NULL,
  waktu DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_log_pengguna FOREIGN KEY (id_pengguna) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE percobaan_masuk (
  id_percobaan BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(32) NOT NULL,
  alamat_ip VARCHAR(45) NOT NULL,
  waktu_gagal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  diblokir_sampai DATETIME NULL,
  INDEX idx_login_lookup (username,alamat_ip,waktu_gagal),
  INDEX idx_login_block (username,alamat_ip,diblokir_sampai)
) ENGINE=InnoDB;

CREATE TABLE pengaturan_rt (
  id_pengaturan INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  nama_rt VARCHAR(50) NOT NULL DEFAULT 'RT 01',
  nama_rw VARCHAR(50) NOT NULL DEFAULT 'RW 01',
  desa VARCHAR(100) NOT NULL DEFAULT 'Nama Desa',
  kecamatan VARCHAR(100) NOT NULL DEFAULT 'Nama Kecamatan',
  kabupaten VARCHAR(100) NOT NULL DEFAULT 'Nama Kabupaten',
  nama_ketua VARCHAR(100) NOT NULL DEFAULT 'Nama Ketua RT',
  alamat_sekretariat VARCHAR(255) NOT NULL DEFAULT 'Alamat Sekretariat',
  id_pengubah INT UNSIGNED NULL,
  diperbarui DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_rt_pengguna FOREIGN KEY (id_pengubah) REFERENCES pengguna(id_pengguna) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Bobot awal Tahap 1: 30 + 20 + 25 + 15 + 10 = 100.
INSERT INTO kriteria(kode,nama,bobot) VALUES
('penghasilan','Penghasilan rumah tangga',30),
('tanggungan','Jumlah tanggungan',20),
('rumah','Kondisi rumah',25),
('pekerjaan','Pekerjaan kepala keluarga',15),
('khusus','Kondisi khusus',10);

-- 39 opsi penilaian dari PRD Tahap 1.
INSERT INTO opsi_kriteria(id_kriteria,kelompok,label,nilai) VALUES
((SELECT id_kriteria FROM kriteria WHERE kode='penghasilan'),'penghasilan','Kurang dari Rp1.000.000',100),
((SELECT id_kriteria FROM kriteria WHERE kode='penghasilan'),'penghasilan','Rp1.000.000 - Rp1.999.999',85),
((SELECT id_kriteria FROM kriteria WHERE kode='penghasilan'),'penghasilan','Rp2.000.000 - Rp2.999.999',65),
((SELECT id_kriteria FROM kriteria WHERE kode='penghasilan'),'penghasilan','Rp3.000.000 - Rp3.999.999',45),
((SELECT id_kriteria FROM kriteria WHERE kode='penghasilan'),'penghasilan','Rp4.000.000 - Rp4.999.999',25),
((SELECT id_kriteria FROM kriteria WHERE kode='penghasilan'),'penghasilan','Rp5.000.000 atau lebih',10),
((SELECT id_kriteria FROM kriteria WHERE kode='tanggungan'),'tanggungan','0 tanggungan',10),
((SELECT id_kriteria FROM kriteria WHERE kode='tanggungan'),'tanggungan','1 orang',30),
((SELECT id_kriteria FROM kriteria WHERE kode='tanggungan'),'tanggungan','2 orang',50),
((SELECT id_kriteria FROM kriteria WHERE kode='tanggungan'),'tanggungan','3 orang',65),
((SELECT id_kriteria FROM kriteria WHERE kode='tanggungan'),'tanggungan','4 orang',80),
((SELECT id_kriteria FROM kriteria WHERE kode='tanggungan'),'tanggungan','5 orang atau lebih',95),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'lantai','Tanah',100),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'lantai','Semen / plester kasar',70),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'lantai','Ubin / tegel',35),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'lantai','Keramik / marmer',10),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'dinding','Bambu / kayu tidak permanen',100),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'dinding','Kayu / papan',65),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'dinding','Bata tanpa plester',40),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'dinding','Bata berplester',15),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'atap','Daun / rumbia / ilalang',100),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'atap','Seng kondisi tidak layak',70),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'atap','Seng / genteng kondisi layak',30),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'atap','Genteng / beton kondisi baik',10),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'sanitasi','Tidak ada / tidak layak',100),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'sanitasi','Jamban komunal / cubluk',70),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'sanitasi','Jamban sendiri sederhana',40),
((SELECT id_kriteria FROM kriteria WHERE kode='rumah'),'sanitasi','Jamban sehat + septik tank',15),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','Tidak tetap / harian lepas',100),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','Buruh, petani, atau nelayan',85),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','Pedagang kecil / warung',70),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','Wiraswasta / usaha mikro',55),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','Karyawan swasta',40),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','Pensiunan',30),
((SELECT id_kriteria FROM kriteria WHERE kode='pekerjaan'),'pekerjaan','PNS / TNI / Polri',15),
((SELECT id_kriteria FROM kriteria WHERE kode='khusus'),'kondisi_khusus','Ada anggota lansia (60+)',40),
((SELECT id_kriteria FROM kriteria WHERE kode='khusus'),'kondisi_khusus','Ada anggota penyandang disabilitas',40),
((SELECT id_kriteria FROM kriteria WHERE kode='khusus'),'kondisi_khusus','Ada anggota sakit kronis',30),
((SELECT id_kriteria FROM kriteria WHERE kode='khusus'),'kondisi_khusus','Ada anak yatim / piatu',30);

INSERT INTO pengaturan_rt(nama_rt,nama_rw,desa,kecamatan,kabupaten,nama_ketua,alamat_sekretariat)
VALUES('RT 01','RW 01','Nama Desa','Nama Kecamatan','Kabupaten','Nama Ketua RT','Alamat Sekretariat');
