# Android Kotlin Training — Katalog Kursus

Kode praktik **Android with Kotlin Training** (KotlinID). Aplikasi contohnya adalah **Katalog Kursus**,
dibangun bertahap per sesi dengan Kotlin dan Jetpack Compose.

| Branch | Isi |
|---|---|
| `main` / `sesi-1` | Sesi 1 — Setup Kotlin & Jetpack Compose UI |
| `sesi-2` | Sesi 2 — State Management, Navigation & Android Architecture |

```bash
git clone https://github.com/KotlinID/android-kotlin-training.git
cd android-kotlin-training
git checkout sesi-2   # pindah ke hasil sesi lain
```

### Materi

| Materi | File |
|---|---|
| Slide Sesi 1 — Setup Kotlin & Jetpack Compose UI | [`docs/sesi-1-setup-kotlin-dan-jetpack-compose-ui.pptx`](docs/sesi-1-setup-kotlin-dan-jetpack-compose-ui.pptx) |
| Slide Sesi 2 — State Management, Navigation & Android Architecture | [`docs/sesi-2-state-management-navigation-dan-android-architecture.pptx`](docs/sesi-2-state-management-navigation-dan-android-architecture.pptx) |
| Panduan step-by-step Sesi 1 & 2 (kode kunci, screenshot, troubleshooting) | [`docs/step-by-step-katalog-kursus-sesi-1-2.pdf`](docs/step-by-step-katalog-kursus-sesi-1-2.pdf) |

## Sesi 1 — Setup Kotlin & Jetpack Compose UI

Hasil praktik "Step-by-step: Aplikasi Katalog Kursus" (slide 105–107).

### Fitur

- **Beranda**: `Scaffold` + `TopAppBar` (ikon urutkan & cari), kategori di `LazyRow` berisi `FilterChip`,
  daftar kursus di `LazyColumn`, pencarian judul.
- **Urutan daftar**: `ModalBottomSheet` (Judul, Termurah, Terpopuler).
- **Detail Kursus**: gambar kursus (vector drawable), harga coret dengan `AnnotatedString`,
  ikon favorit beranimasi (`animateColorAsState`), deskripsi "Selengkapnya" (`animateContentSize`).
- **Form Pendaftaran**: `OutlinedTextField` nama & email dengan validasi, `RadioButton` level,
  `Checkbox` persetujuan, tombol **Daftar** aktif hanya bila form valid, `Snackbar` setelah daftar,
  `AlertDialog` konfirmasi "Batalkan pendaftaran".
- **Tablet**: `BoxWithConstraints` menampilkan daftar & detail berdampingan bila lebar ≥ 600dp.
- **Tema**: Material 3 light/dark (palet ala Material Theme Builder) di `ui/theme`; tidak ada warna
  atau ukuran huruf hardcode di luar tema. Semua teks UI ada di `strings.xml`.

### Struktur package (branch `sesi-1`)

```
id.my.jvm.katalogkursus
├── MainActivity.kt          // setContent { KatalogKursusTheme { KatalogApp() } }
├── data/Kursus.kt           // data class Kursus, enum Urutan, DataKursus (10 data dummy)
├── util/Format.kt           // Long.toRupiah()
└── ui/
    ├── KatalogApp.kt        // shell: pilih layar dari state + layout tablet
    ├── theme/               // Color.kt, Type.kt, Theme.kt
    ├── components/          // KartuKursus, KursusGambar
    ├── beranda/             // BerandaScreen, FilterKategori, DaftarKursus, PilihUrutan
    ├── detail/              // DetailKursusScreen, Harga, DeskripsiSelengkapnya, TombolFavorit
    └── form/                // FormPendaftaranScreen
```

> Sesi 1 sengaja **belum** memakai Navigation Compose maupun ViewModel: layar yang tampil dipilih
> dari state sederhana (`rememberSaveable`) di `KatalogApp`. Sesi 2 merapikannya dengan ViewModel,
> Navigation type-safe, dan Hilt.

### Langkah praktik → commit

| Langkah (slide) | Issue |
|---|---|
| Setup project dari template Empty Activity (slide 48) | #1 |
| Tema `Color.kt` & `Type.kt`, ikon Vector Asset (105, 107) | #2 |
| Data `Kursus`, `KartuKursus`, Beranda + `FilterChip` + `LazyColumn` (105) | #3 |
| Form Pendaftaran, Snackbar, dialog batal (106, 107) | #4 |
| Detail: harga coret, favorit, Selengkapnya, `ModalBottomSheet` (107) | #5 |
| Layout tablet `BoxWithConstraints` (106) | #6 |
| Perbaikan warna `Card` (surfaceContainer roles) | #7 |

## Sesi 2 — State Management, Navigation & Android Architecture

Aplikasi yang sama dirapikan dengan ViewModel, Navigation Compose type-safe, Hilt, Repository, Use Case,
build variant, dan unit test. Branch `sesi-2` dicabang dari `sesi-1`.

### Fitur & konsep

- **State di ViewModel**: setiap layar punya satu `UiState` immutable yang diekspos sebagai `StateFlow`
  (`stateIn(WhileSubscribed(5_000))`) dan dikumpulkan dengan `collectAsStateWithLifecycle()`.
  Input pengguna disimpan di `SavedStateHandle` sehingga selamat dari rotasi dan process death.
- **Unidirectional data flow**: Screen stateless menerima state + callback; event sekali jalan
  (mis. sukses daftar) disimpan sebagai state lalu direset setelah ditangani.
- **Route vs Screen**: `*Route` mengambil ViewModel (`hiltViewModel()`) dan meneruskan navigasi;
  `*Screen` murni UI dan bisa di-preview.
- **Navigation Compose type-safe**: route `@Serializable` (`Beranda`, `Detail(kursusId)`,
  `FormPendaftaran(kursusId)`, `Profil`), argumen dibaca di ViewModel dengan `toRoute()`.
  Bottom bar Beranda/Profil memakai `saveState`/`restoreState`; setelah daftar sukses kembali ke Beranda
  dengan `popUpTo<Beranda>` dan Snackbar di level aplikasi.
- **Tablet**: `BerandaRoute` tetap menampilkan daftar + detail berdampingan bila lebar ≥ 600dp.
- **Layer**: `presentation` → `domain` ← `data`, disambungkan oleh Hilt (`di/RepositoryModule`).
  `FakeKursusRepository` mensimulasikan latensi jaringan dan error (`AppResult` / `AppError`).
- **Use case**: `GetKursusAktifUseCase` (filter kategori, cari, urutan) dan `DaftarKursusUseCase`
  (validasi `ValidasiPendaftaran` + simpan).
- **Build variant**: flavor `dev` (`.dev`, nama "Kursus DEV", badge DEV) dan `prod`, masing-masing dengan
  `BuildConfig.BASE_URL` sendiri, sehingga keduanya bisa terpasang bersamaan.
- **Unit test**: use case, repository, dan `BerandaViewModel` dengan fake repository + `kotlinx-coroutines-test`.

### Struktur package (branch `sesi-2`)

```
id.my.jvm.katalogkursus
├── App.kt                       // @HiltAndroidApp
├── MainActivity.kt              // @AndroidEntryPoint
├── domain/                      // Kotlin murni, tanpa Android
│   ├── model/                   // Kursus, Urutan, FilterKursus, Pendaftaran, AppResult, AppError
│   ├── repository/              // interface KursusRepository
│   ├── usecase/                 // GetKursusAktifUseCase, DaftarKursusUseCase
│   └── validation/              // ValidasiPendaftaran
├── data/repository/             // FakeKursusRepository
├── di/RepositoryModule.kt       // @Binds KursusRepository -> FakeKursusRepository
└── presentation/
    ├── KatalogApp.kt            // Scaffold + NavHost + bottom bar
    ├── navigation/Routes.kt     // route @Serializable
    ├── beranda/                 // BerandaRoute, BerandaScreen, BerandaUiState, BerandaViewModel
    ├── detail/                  // DetailRoute/Screen, DetailViewModel (sealed DetailUiState)
    ├── form/                    // FormPendaftaranRoute/Screen, FormUiState, FormViewModel
    ├── profil/                  // ProfilRoute/Screen, ProfilViewModel
    ├── components/              // KartuKursus, KursusGambar, EnvironmentBadge
    └── theme/
```

```
UI (Screen) --event--> ViewModel --> UseCase --> Repository (interface) <-- FakeKursusRepository
     ^                     |
     +----- UiState -------+   (StateFlow, satu arah)
```

### Langkah praktik → commit

| Langkah | Issue |
|---|---|
| Dependency Hilt + KSP, Navigation, serialization, lifecycle-compose | #9 |
| Layer `presentation`/`domain`/`data`/`di`, `KursusRepository`, `FakeKursusRepository` | #10 |
| `BerandaViewModel` + `BerandaUiState` + `SavedStateHandle`, Screen stateless | #11 |
| Navigation type-safe, bottom bar, ViewModel Detail/Form/Profil via `toRoute` | #12 |
| `GetKursusAktifUseCase`, `DaftarKursusUseCase`, `ValidasiPendaftaran` | #13 |
| Flavor `dev` & `prod`, `BuildConfig.BASE_URL`, badge DEV | #14 |
| Unit test use case, repository & ViewModel | #15 |
| Lint: `LocalResources` menggantikan `LocalContext` untuk `getString` | #16 |
| PDF step-by-step di `docs/` | #17 |
| README Sesi 2 | #18 |
| Slide Sesi 1 & 2 di `docs/`, tautan di README | #19, #20, #21 |

## Menjalankan

Kebutuhan: Android Studio terbaru, JDK 25 (dipakai Gradle daemon), Android SDK 37.

```bash
./gradlew assembleDebug                                  # build APK debug (dev & prod)
./gradlew assembleDevDebug                               # hanya flavor dev
./gradlew lintDevDebug lintProdDebug                     # lint per flavor
./gradlew testDevDebugUnitTest testProdDebugUnitTest     # unit test
```

> Di branch `sesi-1` belum ada flavor: pakai `./gradlew assembleDebug` dan `./gradlew lintDebug`.

Atau buka folder ini di Android Studio, tunggu Gradle sync, pilih build variant (`devDebug`/`prodDebug`)
di panel **Build Variants**, lalu **Run** ke emulator/HP.
Cek mode gelap (Settings › Display › Dark theme) dan putar layar ke landscape untuk melihat
layout list-detail.

## Lisensi

[MIT](LICENSE)
