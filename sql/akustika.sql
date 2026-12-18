-- AKUSTIKA: skrip pembuatan basis data dan data contoh (MySQL 8)
-- Cara pakai:  mysql -u root -p < sql/akustika.sql
DROP DATABASE IF EXISTS akustika;
CREATE DATABASE akustika CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE akustika;

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    no_telp      VARCHAR(20)  NOT NULL,
    alamat       VARCHAR(200) NOT NULL,
    jenis        ENUM('UMUM','MEMBER','INSTANSI') NOT NULL DEFAULT 'UMUM'
);

CREATE TABLE perangkat (
    id_perangkat   INT AUTO_INCREMENT PRIMARY KEY,
    nama           VARCHAR(100) NOT NULL,
    merek          VARCHAR(60)  NOT NULL,
    jenis          ENUM('SPEAKER','MIXER','MIKROFON') NOT NULL,
    harga_per_hari DECIMAL(12,2) NOT NULL CHECK (harga_per_hari > 0),
    stok_total     INT NOT NULL CHECK (stok_total >= 0),
    stok_tersedia  INT NOT NULL CHECK (stok_tersedia >= 0),
    CHECK (stok_tersedia <= stok_total)
);

CREATE TABLE penyewaan (
    id_penyewaan INT AUTO_INCREMENT PRIMARY KEY,
    id_pelanggan INT NOT NULL,
    tanggal_sewa DATE NOT NULL,
    lama_hari    INT NOT NULL CHECK (lama_hari >= 1),
    status       ENUM('AKTIF','SELESAI') NOT NULL DEFAULT 'AKTIF',
    total_biaya  DECIMAL(14,2) NOT NULL,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
);

CREATE TABLE detail_penyewaan (
    id_detail    INT AUTO_INCREMENT PRIMARY KEY,
    id_penyewaan INT NOT NULL,
    id_perangkat INT NOT NULL,
    jumlah       INT NOT NULL CHECK (jumlah >= 1),
    subtotal     DECIMAL(14,2) NOT NULL,
    FOREIGN KEY (id_penyewaan) REFERENCES penyewaan(id_penyewaan) ON DELETE CASCADE,
    FOREIGN KEY (id_perangkat) REFERENCES perangkat(id_perangkat)
);

INSERT INTO pelanggan (nama, no_telp, alamat, jenis) VALUES
 ('Budi Santoso',            '081260001111', 'Jl. Setia Budi No. 12, Medan',       'UMUM'),
 ('SMK Negeri 2 Medan',      '061455500',    'Jl. Sutomo No. 4, Medan',            'INSTANSI'),
 ('Sari Wedding Organizer',  '081360002222', 'Jl. Gatot Subroto No. 88, Medan',    'MEMBER'),
 ('Rizky Pratama',           '082160003333', 'Jl. Williem Iskandar No. 7, Deli Serdang', 'UMUM'),
 ('Karang Taruna Sei Putih', '085260004444', 'Jl. Sei Putih Raya, Medan',          'INSTANSI');

INSERT INTO perangkat (nama, merek, jenis, harga_per_hari, stok_total, stok_tersedia) VALUES
 ('PRX815',        'JBL',        'SPEAKER',  350000, 6, 4),
 ('DXR12',         'Yamaha',     'SPEAKER',  300000, 4, 4),
 ('Thump15',       'Mackie',     'SPEAKER',  250000, 5, 5),
 ('X32',           'Behringer',  'MIXER',    400000, 2, 2),
 ('MG16XU',        'Yamaha',     'MIXER',    250000, 3, 3),
 ('SM58',          'Shure',      'MIKROFON',  40000, 10, 6),
 ('e835',          'Sennheiser', 'MIKROFON',  45000, 8, 8),
 ('BLX Wireless',  'Shure',      'MIKROFON',  90000, 6, 4);

-- 1) Budi (UMUM), 2 hari, AKTIF: 2x PRX815 + 4x SM58
INSERT INTO penyewaan VALUES (1, 1, '2026-12-08', 2, 'AKTIF',   1738000);
INSERT INTO detail_penyewaan (id_penyewaan, id_perangkat, jumlah, subtotal) VALUES
 (1, 1, 2, 1450000), (1, 6, 4, 288000);
-- 2) Sari WO (MEMBER, diskon 10%), 3 hari, SELESAI: 1x X32
INSERT INTO penyewaan VALUES (2, 3, '2026-12-01', 3, 'SELESAI',  972000);
INSERT INTO detail_penyewaan (id_penyewaan, id_perangkat, jumlah, subtotal) VALUES
 (2, 4, 1, 1080000);
-- 3) SMK N 2 (INSTANSI, diskon 15%), 1 hari, AKTIF: 2x BLX Wireless
INSERT INTO penyewaan VALUES (3, 2, '2026-12-10', 1, 'AKTIF',    153000);
INSERT INTO detail_penyewaan (id_penyewaan, id_perangkat, jumlah, subtotal) VALUES
 (3, 8, 2, 180000);
