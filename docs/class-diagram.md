# Class Diagram AKUSTIKA

Render di https://mermaid.live (tempel isi blok di bawah), lalu ekspor PNG/SVG.
**Class diagram akhir harus sama dengan kode.** Bila Anda menambah/mengubah kelas, perbarui berkas ini.

## Diagram kelas domain (untuk unggahan awal Minggu 9)

```mermaid
classDiagram
    direction LR
    class DapatDiekspor {
        <<interface>>
        +judulKolom() String[]
        +barisCsv() String[]
    }
    class Perangkat {
        <<abstract>>
        -int id
        -String nama
        -String merek
        -double hargaPerHari
        -int stokTotal
        -int stokTersedia
        +hitungBiaya(int lamaHari, int jumlah) double*
        +getJenis() String*
        #biayaDasar(int lamaHari, int jumlah) double
    }
    class SpeakerAktif { +hitungBiaya() double }
    class Mixer { +hitungBiaya() double }
    class Mikrofon { +hitungBiaya() double }
    class PerangkatFactory { +buat(...) Perangkat$ }
    class Pelanggan {
        -int id
        -String nama
        -String noTelp
        -String alamat
        -JenisPelanggan jenis
    }
    class JenisPelanggan {
        <<enumeration>>
        UMUM
        MEMBER
        INSTANSI
        +getDiskon() double
    }
    class Penyewaan {
        -int id
        -LocalDate tanggalSewa
        -int lamaHari
        -StatusSewa status
        +hitungTotal() double
        +getTanggalKembali() LocalDate
    }
    class DetailPenyewaan {
        -int jumlah
        +hitungSubtotal(int lamaHari) double
    }
    class StatusSewa {
        <<enumeration>>
        AKTIF
        SELESAI
    }

    Perangkat <|-- SpeakerAktif
    Perangkat <|-- Mixer
    Perangkat <|-- Mikrofon
    DapatDiekspor <|.. Perangkat
    DapatDiekspor <|.. Pelanggan
    DapatDiekspor <|.. Penyewaan
    PerangkatFactory ..> Perangkat : membuat
    Pelanggan --> JenisPelanggan
    Penyewaan --> Pelanggan : disewa oleh
    Penyewaan --> StatusSewa
    Penyewaan *-- "1..*" DetailPenyewaan : komposisi
    DetailPenyewaan --> Perangkat : asosiasi
```

## Diagram lapisan (MVC)

```mermaid
flowchart LR
    V[view<br/>MainFrame, *Panel, EksporWorker] --> C[controller<br/>Perangkat/Pelanggan/PenyewaanController]
    C --> D[dao<br/>CrudDao&lt;T&gt;, *Dao]
    D --> DB[(MySQL akustika)]
    C --> M[model]
    D --> M
    C --> U[util<br/>Validator, CsvExporter]
    D --> X[exception<br/>AkustikaException + 5 turunan]
```

## Hierarki eksepsi

```mermaid
classDiagram
    Exception <|-- AkustikaException
    AkustikaException <|-- ValidasiException
    AkustikaException <|-- StokTidakCukupException
    AkustikaException <|-- DataTidakDitemukanException
    AkustikaException <|-- DatabaseException
    AkustikaException <|-- BerkasException
```
