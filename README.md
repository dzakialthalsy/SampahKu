# SampahKu

Aplikasi bank sampah digital untuk Tugas Akhir Pemrograman Aplikasi Mobile.
Dibuat dengan Kotlin, Jetpack Compose, ViewModel, dan Supabase
(Auth, Database, Storage).

## Pembagian fitur

| Fitur | Pemilik | Tabel | Folder |
|---|---|---|---|
| Login, Register, Profil + foto | Bersama (fondasi) | `profiles`, bucket `foto-profil` | `feature/auth`, `feature/profil`, `feature/home` |
| Setor Sampah | Anggota 1: Alfiah Nur Fadillah Amalia | `setoran` | `feature/setoran` |
| Lapor Sampah Liar (pakai foto) | Anggota 2 | `laporan`, bucket `foto-laporan` | `feature/laporan` |
| Jemput Sampah | Anggota 3 | `penjemputan` | `feature/jemput` |
| Tukar Poin | Anggota 4 | `hadiah`, `penukaran` | `feature/tukarpoin` |

## Persiapan (sekali saja)

### 1. Supabase (cukup satu orang)

1. Buat project baru di https://supabase.com.
2. Buka **SQL Editor**, tempel seluruh isi `supabase/schema.sql`, lalu **Run**.
   Ini membuat semua tabel, aturan keamanan (RLS), contoh data hadiah, dan dua bucket Storage.
   Setelah itu jalankan juga `supabase/tukar_poin.sql` (trigger cek poin dan stok untuk fitur Tukar Poin).
3. Supaya register bisa langsung login tanpa cek email, buka
   **Authentication > Sign In / Providers > Email** lalu matikan **Confirm email**.
4. Buka **Project Settings > API**, salin **Project URL** dan kunci **anon public**,
   lalu bagikan ke anggota lewat chat pribadi (jangan ditaruh di GitHub).

### 2. Tiap anggota

1. Clone repositori ini dan buka di Android Studio.
2. Tambahkan dua baris ini di paling bawah `local.properties` (berkas ini tidak ikut ke GitHub):

   ```properties
   SUPABASE_URL=https://xxxxxxxx.supabase.co
   SUPABASE_ANON_KEY=eyJhbGciOi...
   ```

3. Klik **Sync Project with Gradle Files**, lalu jalankan aplikasi.
   Kalau muncul layar "Supabase belum diatur", berarti dua baris di atas belum terbaca.

> Kunci `service_role` **tidak boleh** dipakai di aplikasi dan tidak boleh di-commit.
> Kunci `anon` aman dipakai karena data dilindungi aturan RLS.

## Struktur kode

```
app/src/main/java/com/example/sampahku/
├── MainActivity.kt          memanggil SampahKuApp()
├── SampahKuApp.kt           cek sesi login, pilih halaman awal
├── navigation/
│   ├── Routes.kt            route bersama (Login, Register, Home, Profil)
│   └── SampahKuNavHost.kt   NavHost utama, mendaftarkan xxxGraph() tiap fitur
├── core/
│   ├── data/SupabaseProvider.kt   SupabaseClient untuk semua fitur
│   ├── data/PesanError.kt         e.pesanRamah(): pesan error bahasa Indonesia
│   ├── data/GambarUtils.kt        baca dan kecilkan foto sebelum diunggah
│   └── ui/KomponenUmum.kt         TopBarKembali, LayarMemuat, FiturBelumDibuat
└── feature/
    ├── auth/        Login, Register (fondasi)
    ├── home/        menu utama (fondasi)
    ├── profil/      profil + unggah foto (fondasi, contoh pola lengkap)
    ├── setoran/     Anggota 1
    ├── laporan/     Anggota 2
    ├── jemput/      Anggota 3
    └── tukarpoin/   Anggota 4
```

Setiap folder fitur anggota sudah berisi:

- **Model** (`Setoran.kt`, `Laporan.kt`, dst.): data class yang cocok dengan kolom tabel.
  Ada dua jenis: `Setoran` untuk hasil SELECT (Read) dan `SetoranBaru` untuk INSERT (Create).
- **Navigation** (`SetoranNavigation.kt`, dst.): route pintu masuk dari Home dan fungsi
  `setoranGraph()`. Isinya masih layar sementara `FiturBelumDibuat`.

## Aturan kerja supaya tidak bentrok

1. **Kerjakan hanya di folder fiturmu sendiri.** Route baru, ViewModel, Repository,
   dan layar ditaruh di folder itu. `SampahKuNavHost.kt` tidak perlu disentuh, karena
   route baru cukup didaftarkan di fungsi `xxxGraph()` milikmu.
2. **Satu branch per orang**, contoh `fitur-setoran`. Gabung ke `main` lewat Pull Request.
3. **Jangan mengubah berkas fondasi** (`core/`, `navigation/`, `feature/auth`,
   `feature/profil`, `feature/home`, `build.gradle.kts`) tanpa bilang di grup dulu.
4. **Mau menambah kolom tabel?** Ubah lewat SQL Editor, lalu tambahkan juga perintahnya
   di `supabase/schema.sql` supaya anggota lain tahu.

## Yang wajib ada di tiap fitur anggota

Diambil dari ketentuan tugas dan template laporan:

- [ ] Terhubung ke tabel Supabase: **Create (insert)** dan **Read (select)**. Update dan Delete opsional.
- [ ] Data hasil select tampil di **LazyColumn / LazyRow / LazyVerticalGrid**.
- [ ] **ViewModel** dengan `MutableStateFlow` + `asStateFlow()`, dibaca di layar dengan `collectAsState()`.
      Pemanggilan database ada di ViewModel/Repository, bukan di Composable.
- [ ] Minimal **dua layar** (misalnya daftar dan form tambah) dengan **data yang dikirim antar route**.
- [ ] Data di list **tidak hilang saat layar diputar** (otomatis bila data disimpan di ViewModel).
- [ ] Screenshot dari emulator/HP untuk laporan, bukan dari Android Studio.

## Pola kode (salin dan sesuaikan)

Contoh lengkap yang sudah jalan ada di `feature/profil/`
(`ProfilRepository.kt`, `ProfilViewModel.kt`, `ProfilScreen.kt`).
Ringkasnya untuk fitur Setor Sampah:

### Repository

```kotlin
class SetoranRepository(
    private val supabase: SupabaseClient = SupabaseProvider.client
) {
    // READ: hanya baris milik pengguna yang login (diatur RLS)
    suspend fun ambilSemua(): List<Setoran> =
        supabase.from("setoran").select {
            order("created_at", Order.DESCENDING)
        }.decodeList<Setoran>()

    // CREATE: user_id dan created_at diisi otomatis oleh database
    suspend fun tambah(data: SetoranBaru) {
        supabase.from("setoran").insert(data)
    }
}
```

### ViewModel

```kotlin
data class SetoranUiState(
    val daftar: List<Setoran> = emptyList(),
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null
)

class SetoranViewModel(
    private val repository: SetoranRepository = SetoranRepository()
) : ViewModel() {
    private val _uiState = MutableStateFlow(SetoranUiState())
    val uiState: StateFlow<SetoranUiState> = _uiState.asStateFlow()

    init { muat() }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val daftar = repository.ambilSemua()
                _uiState.update { it.copy(daftar = daftar, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = e.pesanRamah()) }
            }
        }
    }
}
```

### Layar dengan LazyColumn

```kotlin
@Composable
fun DaftarSetoranScreen(
    adaDataBaru: Boolean,
    onTambah: () -> Unit,
    viewModel: SetoranViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    // Muat ulang list setelah kembali dari halaman tambah
    LaunchedEffect(adaDataBaru) { if (adaDataBaru) viewModel.muat() }
    LazyColumn {
        items(uiState.daftar, key = { it.id }) { setoran ->
            KartuSetoran(setoran)
        }
    }
}
```

### Mengirim data antar route dan mengembalikan hasil

```kotlin
// SetoranNavigation.kt
@Serializable object TambahSetoranRoute

fun NavGraphBuilder.setoranGraph(navController: NavHostController) {
    composable<SetoranRoute> { entry ->
        // Menerima hasil dari halaman tambah
        val adaDataBaru by entry.savedStateHandle
            .getStateFlow("setoran_baru", false).collectAsState()
        DaftarSetoranScreen(
            adaDataBaru = adaDataBaru,
            onTambah = { navController.navigate(TambahSetoranRoute) }
        )
    }
    composable<TambahSetoranRoute> {
        TambahSetoranScreen(
            onTersimpan = {
                // Mengirim hasil kembali ke halaman daftar
                navController.previousBackStackEntry
                    ?.savedStateHandle?.set("setoran_baru", true)
                navController.popBackStack()
            }
        )
    }
}
```

Untuk mengirim id ke halaman detail, pakai route dengan parameter seperti
`@Serializable data class DetailSetoranRoute(val id: Long)`, lalu baca dengan
`entry.toRoute<DetailSetoranRoute>().id` (contohnya di `LoginRoute` pada `SampahKuNavHost.kt`).

### Unggah gambar (Anggota 2)

Lihat `ProfilViewModel.unggahFoto()` dan `ProfilRepository.unggahFoto()`.
Untuk laporan, ganti bucket menjadi `foto-laporan` dan simpan URL-nya di kolom `foto_url`.
Path file wajib diawali id pengguna: `"<id pengguna>/<waktu>.jpg"`.
