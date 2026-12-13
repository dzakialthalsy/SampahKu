# SampahKu

SampahKu adalah aplikasi bank sampah digital untuk Android yang dibuat sebagai tugas akhir mata kuliah Pemrograman Aplikasi Mobile.

Antarmukanya dibuat dengan Kotlin dan Jetpack Compose. ViewModel mengelola data dan status layar, sementara Supabase menangani akun pengguna, database, dan penyimpanan foto.

## Fitur

- **Setor Sampah**. Catat jenis dan berat sampah, lalu lihat riwayat setoran dan poin yang terkumpul.
- **Lapor Sampah Liar**. Kirim laporan dengan foto dan lokasi, lalu lihat laporan yang sudah masuk.
- **Jemput Sampah**. Pesan jadwal penjemputan dan lihat status pesanan.
- **Tukar Poin**. Lihat katalog hadiah, tukarkan poin, dan cek riwayat penukaran.

Pengguna juga bisa mendaftar, masuk, dan mengubah foto profil.

## Struktur kode

```text
app/src/main/java/com/example/sampahku/
├── MainActivity.kt           Titik masuk aplikasi Android
├── SampahKuApp.kt            Memeriksa sesi dan menentukan halaman awal
├── navigation/               Rute dan navigasi utama
├── core/
│   ├── data/                 Klien Supabase, pengolahan foto, dan pesan kesalahan
│   └── ui/                   Komponen antarmuka yang dipakai bersama
├── ui/theme/                 Warna, tipografi, dan tema aplikasi
└── feature/
    ├── auth/                 Pendaftaran, login, dan sesi pengguna
    ├── home/                 Halaman utama
    ├── profil/               Profil pengguna dan foto profil
    ├── setoran/              Setor Sampah
    ├── laporan/              Lapor Sampah Liar
    ├── jemput/               Jemput Sampah
    └── tukarpoin/            Katalog hadiah dan penukaran poin
```

[schema.sql](supabase/schema.sql) berisi definisi tabel, kebijakan akses, dan konfigurasi penyimpanan foto. Aturan penukaran poin dan stok hadiah ada di [tukar_poin.sql](supabase/tukar_poin.sql).

## Anggota kelompok

1. Alfiah Nur Fadillah Amalia
2. Dzaki Althalsyah
3. Arva Zeliq Pradyatma
4. Ihsan Ramadhan
