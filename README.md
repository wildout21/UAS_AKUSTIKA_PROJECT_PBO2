# AKUSTIKA

**Aplikasi Sistem Informasi Penyewaan Perangkat Sound System** (kategori: Sistem Informasi)
Proyek Mandiri PBO II, Prodi D-4 TRPL Politeknik Negeri Medan, Semester Ganjil 2026/2027.

Pembuat: *(isi nama dan NIM)*

## 1. Deskripsi

AKUSTIKA membantu usaha penyewaan sound system mencatat perangkat, pelanggan, dan transaksi sewa.
Stok perangkat berkurang otomatis saat disewa dan kembali saat penyewaan ditandai selesai.
Tarif dihitung berbeda menurut jenis perangkat (speaker, mixer, mikrofon) dan jenis pelanggan.
Pengguna: pemilik atau petugas usaha rental sound system.

## 2. Fitur

- CRUD **Perangkat**, **Pelanggan**, dan **Penyewaan** lengkap dengan pencarian dan penyaringan.
- Keranjang sewa dengan perhitungan total langsung, termasuk diskon pelanggan.
- Transaksi sewa mengubah stok (satu transaksi database; gagal berarti dibatalkan seluruhnya).
- Tarif polimorfik: speaker + biaya teknisi, mixer diskon >= 3 hari, mikrofon diskon paket >= 4 unit.
- Ekspor CSV (perangkat, pelanggan, rekap penyewaan) di thread latar belakang, dapat dibatalkan.

## 3. Cara Menjalankan

Prasyarat: JDK 17, Maven (sudah termasuk di NetBeans/IntelliJ), MySQL 8.
Di NetBeans: File > Open Project, pilih folder yang berisi `pom.xml`, lalu Run Project (F6).

1. Nyalakan MySQL (Laragon: Start All). Database dibuat otomatis saat aplikasi pertama kali dijalankan;
   atau impor manual `sql/akustika.sql` lewat HeidiSQL/Workbench.
2. Salin `akustika.properties.example` menjadi `akustika.properties`, lalu isi `db.password` bila
   MySQL Anda memakai kata sandi (bawaan Laragon: kosong) (berkas ini diabaikan Git). Alternatif: environment variable
   `AKUSTIKA_DB_URL`, `AKUSTIKA_DB_USER`, `AKUSTIKA_DB_PASSWORD`.
3. Jalankan uji dan bangun JAR: `mvn clean package`
4. Jalankan: `java -jar target/akustika-1.0.0-jar-with-dependencies.jar`

JAR siap pakai tersedia di halaman **Releases** repositori ini.

## 4. Struktur Paket

```
akustika
├── Main
├── model        Perangkat (abstract), SpeakerAktif, Mixer, Mikrofon, PerangkatFactory,
│                Pelanggan, Penyewaan, DetailPenyewaan, DapatDiekspor (interface), enum
├── exception    AkustikaException + Validasi/StokTidakCukup/DataTidakDitemukan/Database/Berkas
├── dao          CrudDao<T>, PerangkatDao, PelangganDao, PenyewaanDao (JDBC, PreparedStatement)
├── controller   PerangkatController, PelangganController, PenyewaanController
├── view         MainFrame, PerangkatPanel, PelangganPanel, PenyewaanPanel, EksporWorker
└── util         DatabaseConnection, Validator, CsvExporter
```

Class diagram: lihat `docs/class-diagram.md`. Design pattern: **Factory** (`PerangkatFactory`).

## 5. Atribusi AI

Proyek ini dikerjakan dengan bantuan Claude (Anthropic). *(Perbarui bagian ini sesuai kenyataan.)*

| Bagian | Bantuan AI | Yang saya lakukan sendiri |
|---|---|---|
| Kerangka seluruh kelas model, DAO, controller, view | Pembuatan kerangka awal | *(isi: apa yang Anda ubah/tambah)* |
| PerangkatFactory + komentar alasan | Draf struktur dan alasan | *(isi)* |
| Transaksi JDBC di PenyewaanDao | Pola commit/rollback | *(isi)* |
| EksporWorker (SwingWorker) | Pola dialog batal | *(isi)* |
| Kasus uji JUnit | Draf kasus dan nilai batas | *(isi)* |

Setiap berkas yang dibantu AI memiliki komentar `ATRIBUSI AI` tepat di atas kelasnya.
