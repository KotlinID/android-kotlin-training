# Android Kotlin Training — Katalog Kursus

Kode praktik **Android with Kotlin Training** (KotlinID). Aplikasi contohnya adalah **Katalog Kursus**,
dibangun bertahap per sesi dengan Kotlin dan Jetpack Compose.

| Branch | Isi |
|---|---|
| `main` / `sesi-1` | Sesi 1 — Setup Kotlin & Jetpack Compose UI |
| `sesi-2` | Sesi 2 — State Management, Navigation & Android Architecture |
| `sesi-3` | Sesi 3 — Networking & REST API |
| `sesi-4` | Sesi 4 — Local Database & Data Persistence |
| `sesi-5` | Sesi 5 — Advanced Android Development & Third-Party SDK |
| `sesi-6` | Sesi 6 — Testing, Debugging, Deployment & Capstone Project |

```bash
git clone https://github.com/KotlinID/android-kotlin-training.git
cd android-kotlin-training
git checkout sesi-4   # pindah ke hasil sesi lain
```

### Materi

| Materi | File |
|---|---|
| Slide Sesi 1 — Setup Kotlin & Jetpack Compose UI | [`docs/sesi-1-setup-kotlin-dan-jetpack-compose-ui.pptx`](docs/sesi-1-setup-kotlin-dan-jetpack-compose-ui.pptx) |
| Slide Sesi 2 — State Management, Navigation & Android Architecture | [`docs/sesi-2-state-management-navigation-dan-android-architecture.pptx`](docs/sesi-2-state-management-navigation-dan-android-architecture.pptx) |
| Slide Sesi 3 — Networking & REST API | [`docs/sesi-3-networking-dan-rest-api.pptx`](docs/sesi-3-networking-dan-rest-api.pptx) |
| Slide Sesi 4 — Local Database & Data Persistence | [`docs/sesi-4-local-database-dan-data-persistence.pptx`](docs/sesi-4-local-database-dan-data-persistence.pptx) |
| Slide Sesi 5 — Advanced Android Development & Third-Party SDK (integrasi Firebase: slide 101–103, App Distribution: 104–106, hasil praktik: 107–108) | [`docs/sesi-5-advanced-android-development-dan-third-party-sdk.pptx`](docs/sesi-5-advanced-android-development-dan-third-party-sdk.pptx) |
| Panduan step-by-step Sesi 1 & 2 (kode kunci, screenshot, troubleshooting) | [`docs/step-by-step-katalog-kursus-sesi-1-2.pdf`](docs/step-by-step-katalog-kursus-sesi-1-2.pdf) |
| Panduan step-by-step Sesi 3 (kode kunci, screenshot, log OkHttp, troubleshooting) | [`docs/step-by-step-katalog-kursus-sesi-3.pdf`](docs/step-by-step-katalog-kursus-sesi-3.pdf) |
| Panduan step-by-step Sesi 4 (kode kunci, screenshot, skema database, Logcat, troubleshooting) | [`docs/step-by-step-katalog-kursus-sesi-4.pdf`](docs/step-by-step-katalog-kursus-sesi-4.pdf) |
| Panduan step-by-step Sesi 5 (integrasi Firebase, notifikasi & FCM, WorkManager, foto profil, Keystore, screenshot) | [`docs/step-by-step-katalog-kursus-sesi-5.pdf`](docs/step-by-step-katalog-kursus-sesi-5.pdf) |
| Panduan step-by-step Sesi 6 (unit/UI/integration test, Kover, Lint/ktlint/detekt, LeakCanary & StrictMode, signing & R8, CI/CD, checklist Capstone) | [`docs/step-by-step-katalog-kursus-sesi-6.pdf`](docs/step-by-step-katalog-kursus-sesi-6.pdf) |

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

## Sesi 3 — Networking & REST API

Data aplikasi kini diambil dari REST API dengan Retrofit + OkHttp + kotlinx.serialization, lengkap dengan
login JWT, refresh token otomatis, penanganan error yang ramah, dan pagination. Branch `sesi-3` dicabang
dari `sesi-2`. Sesuai slide 97: **ViewModel & UI Sesi 2 dipakai ulang** — `FakeKursusRepository` diganti
`KursusRepositoryImpl` hanya dengan mengubah satu `@Binds` di `di/RepositoryModule.kt`.

### Fitur & konsep

- **Retrofit + kotlinx.serialization**: interface `AuthApi`, `ArtikelApi`, `KursusApi` dengan fungsi
  `suspend`; DTO terpisah dari model domain (mapper di `data/remote/mapper`), `@SerialName` untuk field
  snake_case, `Json { ignoreUnknownKeys; coerceInputValues; explicitNulls = false }`.
- **OkHttp**: timeout, cache 20 MB, interceptor berurutan **Header → Auth → Logging**. Logging aktif hanya
  di build debug dan menyamarkan header `Authorization` serta `access_token`/`refresh_token`/`password`.
- **JWT**: `AuthInterceptor` menyisipkan `Bearer` (kecuali `/auth/login` & `/auth/refresh`);
  `TokenAuthenticator` menangani 401 → `POST /auth/refresh` (sekali, dijaga `Mutex`) → request diulang.
  Refresh gagal → token dihapus, `SesiManager` memberi tahu, aplikasi kembali ke **Login** + Snackbar.
  Refresh memakai client `@TanpaAuth` agar tidak berputar-putar.
- **Error handling**: `safeCall {}` memetakan exception ke `AppResult.Err(AppError)` — `IOException` →
  jaringan, `SocketTimeoutException` → timeout, `HttpException` per kode (401/403/404/409/422/5xx),
  `SerializationException` → parsing — dan **tidak menelan** `CancellationException`. Body 422 dibaca
  sebagai `ErrorDto` sehingga pesan per field tampil di bawah input (mis. "Email belum terdaftar").
  Pesan ke pengguna lewat `AppError.pesanRes()` / `UiText`.
- **Login & sesi**: layar Login (validasi, toggle password, loading di tombol), start destination Login atau
  Beranda sesuai sesi, profil dari `GET /profil`, tombol **Keluar** dengan dialog konfirmasi.
- **Artikel (Paging 3)**: `ArtikelPagingSource` (`page`/`size`, `meta.total_pages`), `cachedIn(viewModelScope)`,
  pencarian dengan `debounce(400)` + `distinctUntilChanged` + `flatMapLatest` (query di `SavedStateHandle`),
  skeleton shimmer saat memuat awal, `PullToRefreshBox`, error layar penuh dengan **Coba lagi**,
  error di ujung daftar dengan `retry()`, dan layar detail artikel.
- **Offline**: `NetworkMonitor` (`ConnectivityManager` → `callbackFlow`) menampilkan banner offline dan
  memuat ulang daftar otomatis saat koneksi kembali; data lama tetap tampil saat refresh gagal.
- **Kursus dari API**: katalog dimuat sekali (`Mutex`) dan di-cache di memori, `retryWhen` dengan
  exponential backoff untuk error jaringan; pendaftaran `POST /kursus/{id}/pendaftaran`
  (409 → "Email ini sudah terdaftar").
- **Peserta kursus**: tombol **Lihat peserta** di Detail kursus membuka layar Peserta dari
  `GET /kursus/{id}/pendaftaran` (Bearer, `PesertaPagingSource`), terbaru lebih dulu dengan jumlah total
  dari `meta.total`. Logcat `KatalogKursus` hanya mencatat id kursus, halaman & jumlah item.
- **Keamanan**: HTTPS di `prod`; cleartext hanya diizinkan di flavor `dev` untuk `10.0.2.2`/`localhost`
  (`src/dev/res/xml/network_security_config.xml`). Token disimpan di memori (Sesi 5: penyimpanan terenkripsi).
- **Unit test**: `safeCall` & redaksi log, `AuthInterceptor` + `TokenAuthenticator` dengan **MockWebServer**,
  `ArtikelPagingSource` & `PesertaPagingSource` dengan `TestPager`, `KursusRepositoryImpl`, dan `LoginViewModel` dengan fake repository.

### Endpoint (slide 98)

| Method | Path | Auth | Keterangan |
|---|---|---|---|
| POST | `/auth/login` | – | `{email, password}` → `{access_token, refresh_token}` |
| POST | `/auth/refresh` | – | `{refresh_token}` → token baru |
| POST | `/auth/logout` | Bearer | 204 |
| GET | `/profil` | Bearer | profil pengguna |
| GET | `/artikel?page=&size=&q=` | Bearer | `{data, meta: {page, total_pages, total}}` |
| GET | `/artikel/{id}` | Bearer | detail artikel |
| GET | `/kursus` | – | katalog kursus |
| POST | `/kursus/{id}/pendaftaran` | – | 201, 404, 409 |
| GET | `/kursus/{id}/pendaftaran?page=&size=` | Bearer | peserta kursus, `{data, meta}`; 404 |

### Server tiruan (flavor `dev`)

Agar bisa dicoba tanpa backend, flavor `dev` menjalankan **MockWebServer di dalam aplikasi**
(`src/dev/.../data/remote/mock`) dan Retrofit diarahkan ke sana (`BuildConfig.MOCK_API = true`).
Semua request tetap lewat OkHttp sungguhan sehingga terlihat di Logcat (tag `OkHttp`) dan
**App Inspection › Network Inspector**.

| Skenario | Cara mencoba |
|---|---|
| Login sukses | `peserta@contoh.id` / `rahasia123` (ditampilkan sebagai petunjuk di layar Login) |
| Akun latihan lain | `kenny`, `mawan`, `arafit`, `agil`, `hendi` `@yopmail.com` / `0nePiece2026!` — sama dengan backend Ktor |
| 401 email/password salah | password lain |
| 422 error per field | email lain, mis. `baru@contoh.id` |
| Refresh token otomatis | access token tiruan kedaluwarsa setelah **120 detik**; buka Artikel/Profil setelahnya |
| 500 server error | cari artikel `error500` |
| Timeout | cari artikel `timeout` (respons ditahan 25 detik) |
| Offline | matikan Wi-Fi & data seluler, lalu tarik untuk refresh |
| 409 sudah terdaftar | daftar kursus yang sama dua kali dengan email yang sama |

### Backend sungguhan (Ktor)

Backend latihan dengan kontrak yang sama tersedia di repo terpisah
[KotlinID/android-kotlin-training-api](https://github.com/KotlinID/android-kotlin-training-api)
(Ktor, JWT HS256 sungguhan, refresh token dengan rotasi). Jalankan di laptop, lalu pasang aplikasi
flavor `dev` yang mengarah ke backend tersebut — **tanpa mengedit file build**:

```bash
# Terminal 1: backend di http://localhost:8080
git clone https://github.com/KotlinID/android-kotlin-training-api.git
cd android-kotlin-training-api && ./gradlew run

# Terminal 2: aplikasi ke backend (emulator melihat laptop sebagai 10.0.2.2)
./gradlew installDevDebug -Pkatalog.mockApi=false

# HP fisik via USB: teruskan port 8080 lalu pakai localhost
adb reverse tcp:8080 tcp:8080
./gradlew installDevDebug -Pkatalog.mockApi=false -Pkatalog.baseUrl=http://localhost:8080/
```

| Properti Gradle | Bawaan | Fungsi |
|---|---|---|
| `katalog.mockApi` | `true` | `true` = server tiruan di dalam aplikasi, `false` = backend di `katalog.baseUrl` |
| `katalog.baseUrl` | `http://10.0.2.2:8080/` | Alamat backend untuk flavor `dev` (wajib diakhiri `/`) |

Properti bisa juga ditulis di `~/.gradle/gradle.properties` agar tidak perlu diketik ulang, atau di
Android Studio lewat **Settings › Build Tools › Gradle › Gradle properties**. Akun, kata kunci
simulasi (`error500`, `timeout`), dan masa berlaku token (120 detik) sama dengan server tiruan; log
setiap request tampil di terminal backend, mis. `401 Unauthorized: GET /artikel` →
`200 OK: POST /auth/refresh` → `200 OK: GET /artikel`. Flavor `prod` selalu memakai
API asli `https://training.jvm.my.id/` (`./gradlew installProdDebug`).

### Struktur package (branch `sesi-3`, yang baru/berubah)

```
id.my.jvm.katalogkursus
├── domain/
│   ├── model/                   // + Artikel, Profil; AppResult.Err(error, fields), AppException
│   ├── repository/              // + AuthRepository, ArtikelRepository
│   ├── network/NetworkMonitor.kt
│   └── validation/ValidasiLogin.kt
├── data/
│   ├── remote/
│   │   ├── api/                 // AuthApi, RefreshApi, ArtikelApi, KursusApi
│   │   ├── dto/                 // ApiResponse<T>, Meta, ErrorDto, AuthDto, ArtikelDto, KursusDto
│   │   ├── interceptor/         // HeaderInterceptor, AuthInterceptor, TokenAuthenticator, Logging
│   │   ├── mapper/              // Dto -> domain
│   │   ├── paging/              // ArtikelPagingSource
│   │   └── NetworkJson.kt
│   ├── auth/                    // TokenStore, SesiManager
│   ├── repository/              // KursusRepositoryImpl, AuthRepositoryImpl, ArtikelRepositoryImpl
│   └── util/                    // safeCall, ConnectivityNetworkMonitor
├── di/                          // NetworkModule, AuthModule, MonitorModule, Qualifiers,
│                                // RepositoryModule (@Binds Fake -> Impl)
└── presentation/
    ├── login/                   // LoginRoute/Screen, LoginViewModel
    ├── artikel/                 // ArtikelRoute/Screen, ArtikelViewModel, DetailArtikel*
    ├── profil/                  // + profil dari API, tombol Keluar
    └── components/              // PesanError, UiText, StatusKomponen (shimmer, banner offline, error)

src/dev/  di/BaseUrlModule.kt (server tiruan), data/remote/mock/, res/xml/network_security_config.xml
src/prod/ di/BaseUrlModule.kt (BuildConfig.BASE_URL)
```

```
ViewModel --> Repository (interface) <-- *RepositoryImpl --safeCall--> Retrofit Api
                                                                          |
                         OkHttp: Header -> Auth -> Logging  +  TokenAuthenticator (401 -> refresh)
```

### Langkah praktik → commit

| Langkah | Issue |
|---|---|
| Dependency Retrofit, OkHttp, Paging 3, desugaring, izin INTERNET, network security config | #22 |
| `AppError`, `safeCall`, `ErrorDto`, `NetworkMonitor`, pesan error ramah | #23 |
| `NetworkModule` (Retrofit, interceptor, `TokenAuthenticator`) & server tiruan flavor `dev` | #24 |
| Login JWT, logout, profil dari API, redirect saat sesi berakhir | #25 |
| Daftar artikel Paging 3, pencarian debounce, skeleton, pull-to-refresh, banner offline, detail | #26 |
| `KursusRepositoryImpl` menggantikan `FakeKursusRepository` lewat binding Hilt | #27 |
| Unit test networking (MockWebServer, `TestPager`, ViewModel) | #28 |
| Slide Sesi 3 di `docs/` | #29 |
| README Sesi 3 | #30 |
| PDF step-by-step Sesi 3 di `docs/` | #31 |
| Properti `katalog.mockApi` / `katalog.baseUrl` untuk backend Ktor sungguhan | #32 |

## Sesi 4 — Local Database & Data Persistence

Data kini disimpan di perangkat dengan **Room** dan **DataStore**. Use case praktik slide 86–98
(**Contact Management**) dibangun sebagai tab **Kontak** di aplikasi Katalog Kursus, dan katalog kursus
serta artikel dari Sesi 3 dijadikan **offline-first**. Branch `sesi-4` dicabang dari `sesi-3`.

### Fitur & konsep

- **DataStore Preferences** (slide 13–18): `SettingRepository` menyimpan tema (Sistem/Terang/Gelap) dan urutan
  kontak sebagai `Flow`; satu instance per file lewat Hilt (`DataStoreModule`), `IOException` → nilai bawaan,
  `ReplaceFileCorruptionHandler`. Tema diterapkan langsung di `MainActivity` (termasuk ikon status bar).
- **Room** (slide 25–37): `KontakEntity` (nomor telepon `UNIQUE INDEX`), `KontakDao` dengan satu query
  pencarian + filter favorit + urutan (`CASE` di `ORDER BY`), `@Upsert`, `@Delete`, fungsi `suspend` &
  `Flow`; satu `AppDatabase` (`katalog.db`) dari `DatabaseModule`, `exportSchema = true` → `app/schemas/`.
- **Contact Management** (slide 86–94): daftar kontak dengan pencarian `debounce(300)` + `flatMapLatest`,
  filter favorit, menu urutan (tersimpan di DataStore), **geser untuk hapus + Snackbar "Batal"** (undo),
  form tambah/edit dengan validasi (nama wajib, telepon `^\+?[0-9]{8,15}$`, email opsional) & isian di
  `SavedStateHandle` (bertahan saat rotasi), nomor ganda → "Nomor sudah terdaftar", detail dengan Intent
  **Telepon / WhatsApp / Email**.
- **Migrasi** (slide 38–46): v1 `kontak` → v2 kolom `alamat` (**`MIGRATION_1_2` manual**) → v3 tabel `grup`,
  `kontak.grup_id` (**AutoMigration**) → v4 cache kursus → v5 cache artikel. Tanpa
  `fallbackToDestructiveMigration`: data pengguna tidak pernah dihapus diam-diam.
- **Relasi & view** (slide 50–55, bonus 96): grup kontak one-to-many (`@Relation` + `@Transaction`),
  foreign key `onDelete = SET_NULL` (hapus grup → anggota menjadi tanpa grup), `@DatabaseView RingkasanGrup`
  (jumlah anggota per grup), dropdown grup (`ExposedDropdownMenuBox`) di form.
- **Export/Import CSV** (slide 22, bonus 97): Storage Access Framework (`CreateDocument`/`OpenDocument`,
  tanpa izin storage), tulis/baca di `Dispatchers.IO`, header & baris tidak valid dilewati, satu transaksi
  `withTransaction` + `OnConflictStrategy.IGNORE` → "12 kontak diimpor, 3 dilewati"; grup ikut dibuat.
- **Offline-first katalog** (slide 62–69): Room sebagai single source of truth, `KursusRepositoryImpl`
  memancarkan data lokal lalu revalidasi di latar (stale-while-revalidate) dengan **TTL 15 menit**
  (`sinkron_meta`), pull-to-refresh memaksa sinkron, "Diperbarui 5 menit lalu", gagal → Snackbar dan data
  lama tetap tampil. **Favorit kursus** tersimpan di tabel `kursus_favorit` (bertahan setelah restart).
- **Artikel offline** (slide 56, 74–75): Paging 3 **`RemoteMediator`** + tabel `remote_key`; daftar dibaca dari
  Room (`room-paging`), `initialize()` melewati refresh awal bila cache segar, `TypeConverter` untuk
  `Instant` & `List<String>`; detail artikel network-first dengan fallback ke Room. Pencarian tetap
  network-only (`ArtikelPagingSource` Sesi 3).
- **Backup & privasi** (slide 80–85): `data_extraction_rules.xml` & `backup_rules.xml` hanya mencadangkan
  `katalog.db` dan DataStore pengaturan; password tidak pernah disimpan, token masih di memori (Sesi 5).
  Pengaturan › **Hapus semua data lokal** (`clearAllTables()` + DataStore + cache).
- **Logcat**: tag `KatalogKursus` juga untuk `[Kontak]`, `[Grup]`, `[CSV]`, `[Pengaturan]`, `[Kursus]`,
  `[Artikel]` — hanya id & jumlah, **tanpa** nama/nomor/email kontak (data pribadi).
- **Unit test** (Robolectric, database in-memory): `KontakDaoTest` (CRUD + Flow, cari, favorit, urutan,
  nomor unik), `GrupDaoTest` (relasi, view, SET_NULL), `MigrasiTest` (`MigrationTestHelper` 1→2, 2→3,
  1→terbaru), `KursusRepositoryImplTest` (TTL, paksa, error tidak menghapus cache, favorit),
  `ArtikelMediatorTest`, `CsvRepositoryImplTest`, `KontakCsvTest`, `SettingRepositoryImplTest`, `ValidasiKontakTest`.

### Skema database (`app/schemas/`)

| Versi | Perubahan | Migrasi |
|---|---|---|
| 1 | `kontak` (id, nama, telepon unik, email, is_favorit, foto_path, dibuat) | – |
| 2 | `kontak.alamat` | `MIGRATION_1_2` (manual, `ALTER TABLE`) |
| 3 | `grup`, `kontak.grup_id` → `grup.id` (SET_NULL), view `RingkasanGrup` | `AutoMigration(2, 3)` |
| 4 | `kursus`, `kursus_favorit`, `sinkron_meta` | `AutoMigration(3, 4)` |
| 5 | `artikel`, `remote_key` | `AutoMigration(4, 5)` |

### Struktur package (branch `sesi-4`, yang baru/berubah)

```
id.my.jvm.katalogkursus
├── domain/
│   ├── model/                   // + Kontak, Grup, Pengaturan (Tema, UrutanKontak)
│   ├── repository/              // + KontakRepository, GrupRepository, SettingRepository,
│   │                            //   CsvRepository, DataLokalRepository; KursusRepository.refresh()
│   └── validation/ValidasiKontak.kt
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt       // v5, autoMigrations, @TypeConverters
│   │   ├── Migrations.kt        // MIGRATION_1_2
│   │   ├── Converters.kt        // Instant, List<String>
│   │   ├── entity/              // Kontak, Grup (+ GrupDenganKontak, RingkasanGrup), Kursus, Artikel, RemoteKey
│   │   ├── dao/                 // KontakDao, GrupDao, KursusDao, SinkronMetaDao, ArtikelDao, RemoteKeyDao
│   │   ├── mapper/              // Entity <-> domain
│   │   └── DataLokalRepositoryImpl.kt
│   ├── setting/                 // SettingRepositoryImpl (DataStore)
│   ├── file/                    // KontakCsv, CsvRepositoryImpl (SAF)
│   ├── remote/paging/           // + ArtikelMediator (RemoteMediator)
│   └── repository/              // + KontakRepositoryImpl, GrupRepositoryImpl;
│                                //   KursusRepositoryImpl & ArtikelRepositoryImpl kini offline-first
├── di/                          // + DatabaseModule, DataStoreModule, CoroutineModule (@ApplicationScope)
└── presentation/
    ├── kontak/                  // DaftarKontak*, FormKontak*, DetailKontak*
    ├── grup/                    // GrupRoute, DetailGrupRoute, ViewModel
    ├── pengaturan/              // tema, urutan, export/import CSV, hapus data lokal
    └── beranda/                 // + pull-to-refresh, "Diperbarui x menit lalu"
```

```
UI --observe--> Repository --Flow--> Room (single source of truth) <--tulis-- API (Retrofit)
                     └── DataStore (pengaturan)          RemoteMediator / refresh(TTL)
```

### Langkah praktik → commit

| Langkah | Issue |
|---|---|
| Dependency Room 2.8.5, DataStore 1.3.0, Robolectric + export skema Room | #43 |
| DataStore pengaturan: tema gelap & urutan kontak, layar Pengaturan | #44 |
| Room Kontak v1: entity, DAO, `DatabaseModule`, repository, test DAO | #45 |
| UI Contact Management: daftar, cari, favorit, swipe-hapus + undo, form, detail + Intent | #46 |
| Migrasi v2 `alamat` (`MIGRATION_1_2`) + test migrasi | #47 |
| Bonus grup: AutoMigration v3, `@Relation`, foreign key SET_NULL, `RingkasanGrup` | #48 |
| Bonus export/import CSV lewat SAF dalam satu transaksi | #49 |
| Katalog offline-first: Room SSOT, TTL, favorit tersimpan, pull-to-refresh | #50 |
| Artikel offline: Paging 3 `RemoteMediator` + `remote_key` | #51 |
| Aturan Auto Backup & hapus semua data lokal | #52 |
| Slide & README Sesi 4 | #53 |
| PDF step-by-step Sesi 4 di `docs/` | #54 |
| Slide Sesi 4 diperbarui sesuai implementasi | #55 |
| Fix tombol aksi Detail kontak terlipat (`FlowRow`) | #56 |
| Fix kontak terhapus lagi setelah Batal (state geser tidak saveable) | #57 |

### Mencoba fitur Sesi 4

1. Jalankan `devDebug`, login, buka tab **Kontak** → tambah beberapa kontak, cari "hen", tandai favorit,
   geser ke kiri untuk hapus lalu tekan **Batal**.
2. Profil › **Pengaturan**: ganti tema & urutan kontak, tutup aplikasi lalu buka lagi → pilihan tetap.
3. Ikon grup di tab Kontak → buat grup, pilih grup di form kontak, hapus grup → anggota menjadi "Tanpa grup".
4. Pengaturan › **Export CSV** / **Import CSV** (format kolom: `nama,telepon,email,alamat,favorit,grup`).
5. **App Inspection › Database Inspector** → buka `katalog.db`, lihat tabel `kontak`, `grup`, view
   `RingkasanGrup`, `kursus`, `artikel`, `remote_key`.
6. Offline: jalankan `prodDebug` (API asli), buka Beranda & Artikel, nyalakan **mode pesawat**, lalu tarik untuk
   refresh → Snackbar gagal, data tetap tampil; detail artikel yang pernah dimuat tetap bisa dibuka.
   (Server tiruan flavor `dev` berjalan di dalam aplikasi, jadi tidak terpengaruh mode pesawat.)
7. Upgrade tanpa kehilangan data: pasang APK versi baru di atas versi lama **tanpa uninstall** → kontak tetap ada.

## Sesi 5 — Advanced Android Development & Third-Party SDK

Branch `sesi-5` melanjutkan `sesi-4` dengan SDK pihak ketiga (Firebase), notifikasi, WorkManager,
foto profil, dan penyimpanan token yang aman.

### Integrasi Firebase

Firebase **opsional**: tanpa `app/google-services.json` aplikasi tetap bisa di-build dan dijalankan, hanya
Analytics dan Crashlytics (dan nanti push notification) menjadi no-op (Pengaturan › Firebase menampilkan statusnya).
File itu tidak di-commit karena repo ini publik; setiap peserta memakai project Firebase-nya sendiri.

1. Buka [Firebase Console](https://console.firebase.google.com/) › **Create a new Firebase project**, beri nama
   (mis. `Katalog Kursus Training`). Gemini boleh dimatikan; **Google Analytics** biarkan aktif dan pilih akun
   Analytics (mis. *Default Account for Firebase*).
2. **Add app › Android** dua kali, satu per flavor:
   - `id.my.jvm.katalogkursus` (flavor `prod`), nickname `Katalog Kursus (prod)`
   - `id.my.jvm.katalogkursus.dev` (flavor `dev`, `applicationIdSuffix = ".dev"`), nickname `Katalog Kursus (dev)`

   SHA-1 tidak wajib untuk FCM/Analytics/Crashlytics (baru perlu untuk Google Sign-In/App Check:
   `./gradlew signingReport`).
3. Project settings › **Your apps** › **Download google-services.json** (satu file berisi kedua app), lalu
   simpan di `app/google-services.json`.
4. Sync Gradle. `app/build.gradle.kts` menerapkan plugin `com.google.gms.google-services` 4.6.0 dan
   `com.google.firebase.crashlytics` 3.0.8 **hanya bila file itu ada**:

   ```kotlin
   val firebaseAktif = file("google-services.json").exists()
   if (firebaseAktif) {
       apply(plugin = libs.plugins.google.services.get().pluginId)
       apply(plugin = libs.plugins.firebase.crashlytics.get().pluginId)
   }
   dependencies {
       implementation(platform(libs.firebase.bom))   // 35.3.0 — versi library mengikuti BoM
       implementation(libs.firebase.analytics)
       implementation(libs.firebase.crashlytics)
   }
   ```
5. Jalankan aplikasi → Logcat `tag:KatalogKursus` menampilkan `[Firebase] • Aktif`, dan Pengaturan › Firebase
   berstatus aktif.
6. Verifikasi:
   - **Analytics**: `adb shell setprop debug.firebase.analytics.app id.my.jvm.katalogkursus.dev`, daftar ke
     sebuah kursus, lalu buka Console › Analytics › **DebugView** → event `daftar_kursus` (`kursus_id`, `level`).
   - **Crashlytics**: Pengaturan › **Uji crash** (hanya build debug) → buka aplikasi lagi → laporan muncul di
     Console › Crashlytics dalam beberapa menit.

Kode aplikasi tidak memanggil Firebase langsung: ViewModel memakai `AnalyticsTracker` / `CrashReporter`
(`domain/monitoring`), dan `FirebaseModule` memilih implementasi Firebase atau no-op saat runtime (slide 14).

### Firebase App Distribution

Bagikan APK ke penguji (teman sekelas, mentor) sebelum rilis ke Play Store, tanpa kirim file manual
(slide 104–106, PDF langkah 50).

1. Console › **DevOps & Engagement › App Distribution** › pilih app `Katalog Kursus (prod)` › **Get started**.
2. Plugin `com.google.firebase.appdistribution` 5.3.1 (`libs.versions.toml`, root `apply false`) diterapkan di
   `app/build.gradle.kts` bersama plugin Firebase lain, **hanya bila** `app/google-services.json` ada.
   Konfigurasi per flavor: `artifactType = "APK"`, `releaseNotes`, dan `groups` (opsional).
3. Login sekali di laptop: `npm install -g firebase-tools` lalu `firebase login` (plugin memakai login CLI).
   Di CI pakai service account (role *Firebase App Distribution Admin*) lewat `GOOGLE_APPLICATION_CREDENTIALS`.
   Token dan file JSON service account **jangan** di-commit.
4. Upload (varian release belum di-sign, dibahas di Sesi 6, jadi yang dibagikan `prodDebug`):

   ```bash
   ./gradlew assembleProdDebug appDistributionUploadProdDebug
   # langsung undang grup penguji + catatan rilis sendiri:
   ./gradlew assembleProdDebug appDistributionUploadProdDebug \
       -Pkatalog.penguji=peserta-training -Pkatalog.catatanRilis="Perbaikan upload foto"
   ```
5. Console › App Distribution › **Testers & Groups**: buat grup `peserta-training` dan tambahkan email penguji
   (email tidak ditulis di repo publik). Penguji menerima email undangan, menerima undangan, lalu mengunduh build
   lewat aplikasi **App Tester** atau browser (izinkan instal dari sumber ini).

### Notifikasi, push FCM & deep link

- **Channel** (`App.onCreate()` → `Notifier.buatChannel()`): `pengingat` (HIGH), `upload` (LOW), `promo` (DEFAULT).
- **Izin `POST_NOTIFICATIONS`** (Android 13+) diminta lewat kartu "Aktifkan notifikasi" di Beranda, bukan saat app
  dibuka. Ditolak sekali → kartu menampilkan alasan; ditolak permanen → tombol ke Pengaturan aplikasi.
- **Push FCM** (`data/notifikasi/PushService`): data payload `judul`, `isi`, `kursus_id`, `channel`. Notification
  payload saat app di background ditampilkan sistem dengan channel default `promo`.
- **Deep link ke Detail**: `katalogkursus://kursus/{id}` dan `https://training.jvm.my.id/kursus/{id}` (`navDeepLink`).
  MainActivity `singleTop`: tap notifikasi saat app terbuka masuk lewat `onNewIntent`, bukan Activity baru.
  Event Analytics `buka_notifikasi` (`kursus_id`) dicatat saat notifikasi dibuka.

Coba tanpa Firebase Console:

```bash
# Pengaturan › "Kirim notifikasi uji" (build debug) → notifikasi kursus id 4 → tap → Detail
adb shell am start -a android.intent.action.VIEW -d "katalogkursus://kursus/4" id.my.jvm.katalogkursus.dev
adb shell am start -a android.intent.action.VIEW -d "https://training.jvm.my.id/kursus/2" id.my.jvm.katalogkursus.dev
```

Dengan Firebase: Console › **Messaging** › *New campaign* › Notifications, target aplikasi
`id.my.jvm.katalogkursus.dev`, *Additional options › Custom data* `kursus_id = 4`. Tutup/minimize aplikasi dulu:
notifikasi ditampilkan sistem, dan tap-nya membuka Detail lewat extra `kursus_id`. Token FCM sengaja tidak dicatat
ke Logcat; token dikirim ke backend lewat WorkManager (lihat di bawah).

### WorkManager: token push ke backend

`KirimTokenWorker` (`@HiltWorker`) mengirim token FCM ke `POST /perangkat`. Dijadwalkan setelah login dan saat
`onNewToken`, sebagai unique work `kirim-token` (REPLACE) dengan constraint `CONNECTED` dan backoff eksponensial
30 detik: offline → menunggu internet; 5xx/timeout → dicoba ulang maksimal 5 kali; 4xx → berhenti.
Logout memanggil `DELETE /perangkat` lebih dulu (best effort, maks. 5 detik) selagi access token masih berlaku.

- `App` mengimplementasikan `Configuration.Provider` dengan `HiltWorkerFactory`; initializer bawaan WorkManager
  dimatikan di manifest (`androidx.work.WorkManagerInitializer` → `tools:node="remove"`).
- Tanpa `google-services.json` tidak ada token push: worker selesai tanpa request.
- Mock API (flavor dev) mendukung kedua endpoint; Logcat menampilkan `[MockApi] • POST /perangkat akun 1, total
  perangkat 1`. Token tidak pernah dicatat ke log.
- Pantau antrean: App Inspection › **Background Task Inspector**.

### Foto profil: Photo Picker, kamera, Coil & upload

- **Pilih dari galeri**: `PickVisualMedia` (Photo Picker), tanpa izin storage; aplikasi hanya mendapat foto yang
  dipilih.
- **Ambil foto**: `TakePicture` ke Uri `FileProvider` (`cache/kamera/`, `res/xml/file_paths.xml`). Manifest tidak
  mendeklarasikan `CAMERA`, jadi tidak perlu izin kamera.
- **Kompres** (`data/foto/KompresFoto`, di `Dispatchers.Default`): sisi terpanjang maks. 1080 px, rotasi EXIF
  diterapkan, JPEG 80%. Foto 4000×3000 dari galeri emulator menjadi ±20 KB.
- **Upload** (`UploadFotoWorker`): multipart `POST /profil/foto` (part `foto`), constraint `CONNECTED`, retry
  dengan backoff. Progres dari `ProgressRequestBody` tampil di layar dan notifikasi channel `upload`. Offline →
  "Menunggu koneksi internet…", lalu terunggah otomatis saat koneksi kembali.
- **Avatar** (Coil 3 `AsyncImage`): `App` menyediakan `ImageLoader` dengan OkHttp aplikasi, jadi `GET /profil/foto`
  membawa Bearer token. `avatar_url` berisi `?v=<versi>`, jadi cache berganti setelah foto diganti.

### Token login terenkripsi (Keystore + DataStore)

`EncryptedTokenStore` menggantikan `InMemoryTokenStore` hanya lewat binding di `di/AuthModule.kt`; interceptor,
authenticator, dan repository tidak berubah.

- Access & refresh token dienkripsi **AES-256/GCM** (`KeystoreTokenCrypto`) dengan kunci di **Android Keystore**
  (alias `katalog_kursus_token`; kunci tidak bisa dibaca aplikasi, hanya dipakai). Disk hanya berisi
  `Base64(IV + ciphertext + tag)` di DataStore terpisah `datastore/sesi.preferences_pb`.
- File sesi tidak ikut backup / pindah HP (tidak di-include di `data_extraction_rules.xml`): kunci Keystore tidak
  ikut, jadi token hasil restore tidak bisa didekripsi.
- Ciphertext rusak atau kunci hilang → dianggap logout dan file dibersihkan. Logout → file dikosongkan.
- Sesi bertahan setelah aplikasi ditutup: buka lagi → langsung Beranda; access token kedaluwarsa ditukar otomatis
  lewat refresh token. Mock API (dev) ikut menyimpan refresh token agar perilakunya sama dengan server.
- Cek isi disk: `adb exec-out run-as id.my.jvm.katalogkursus.dev cat files/datastore/sesi.preferences_pb | strings`
  → hanya teks acak Base64, tidak ada JWT (`eyJ…`).

### Langkah praktik → commit

| Langkah | Issue |
|---|---|
| Firebase opsional (BoM, Analytics, Crashlytics) di balik interface | #61 |
| Notification channel, izin POST_NOTIFICATIONS, PushService FCM, deep link ke Detail | #62 |
| WorkManager + Hilt: token FCM → `POST`/`DELETE /perangkat` | #63 |
| Foto profil: Photo Picker, kamera FileProvider, kompres, Coil, UploadFotoWorker + notifikasi progres | #64 |
| TokenStore terenkripsi: Android Keystore AES-GCM + DataStore `sesi` | #65 |
| PDF step-by-step Sesi 5 (langkah 43–49, termasuk cara integrasi Firebase) | #66 |
| Slide Sesi 5: screenshot slide 22, integrasi Firebase, hasil praktik, peta issue → commit, link repo | #67 |
| Firebase App Distribution: plugin Gradle, upload `prodDebug`, step-by-step di PDF (langkah 50) & slide 104–106 | #68 |

## Sesi 6 — Testing, Debugging, Deployment & Capstone Project

Branch `sesi-6` tidak menambah fitur untuk pengguna; aplikasi dibuat **layak rilis** dan memenuhi kriteria
Capstone (slide 97, 98, 103). Panduan lengkap: [`docs/step-by-step-katalog-kursus-sesi-6.pdf`](docs/step-by-step-katalog-kursus-sesi-6.pdf).

### Testing

| Jenis | Lokasi | Isi |
|---|---|---|
| Unit (JVM, 114 test) | `app/src/test` | ViewModel (MockK, Turbine, `MainDispatcherRule`, `SavedStateHandle`), use case, validator (parameterized), repository (MockWebServer), DAO & migrasi (Robolectric), worker |
| Compose UI | `app/src/androidTest/.../login` | `LoginScreenTest` dengan `testTag` (`presentation/components/TestTag.kt`) |
| Integrasi / E2E | `app/src/androidTest/.../alur` | Hilt (`HiltTestRunner`, `@TestInstallIn`): login → detail → daftar → snackbar + event analytics |
| Coverage | Kover | `koverVerifyDevDebug` minimal 50% (line ±55%) |

```bash
./gradlew testDevDebugUnitTest testProdDebugUnitTest      # unit test
./gradlew connectedDevDebugAndroidTest                     # UI & E2E di emulator/HP (flavor dev, server tiruan)
./gradlew koverHtmlReportDevDebug koverVerifyDevDebug      # app/build/reports/kover/htmlDevDebug/index.html
```

### Kualitas kode & debugging

- **Android Lint** dengan baseline (`app/lint-baseline.xml`), **ktlint** (aturan di `.editorconfig`) dan
  **detekt** (`config/detekt.yml`, `app/detekt-baseline.xml`). Build hanya gagal untuk isu baru.
- **LeakCanary** (debug saja): buka aplikasi *Leaks* di launcher.
- **StrictMode** (debug saja, `util/StrictModeDebug.kt`): filter Logcat `package:mine tag:StrictMode`.

```bash
./gradlew ktlintCheck            # ktlintFormat untuk memperbaiki otomatis
./gradlew detekt
./gradlew lintDevDebug lintProdDebug
```

### Release

- Versi SemVer di `app/build.gradle.kts` (`versiAplikasi = "1.6.0"` → versionCode 10600, atau `BUILD_NUMBER` dari CI).
- Signing dari `keystore.properties` (salin dari `keystore.properties.example`, **tidak di-commit**) atau env
  `KS_FILE`, `KS_PASS`, `KS_ALIAS`, `KEY_PASS`. Tanpa kredensial, release dibuat tanpa signing.
- R8 memproses seluruh kode aplikasi; aturan tambahan di `app/proguard-rules.pro`. Simpan
  `app/build/outputs/mapping/prodRelease/mapping.txt` untuk `retrace`.

```bash
./gradlew bundleProdRelease assembleProdRelease   # AAB + APK + mapping.txt
```

### CI/CD

- `.github/workflows/ci.yml`: ktlint → detekt → unit test → Kover verify → Lint → build debug & release, dan
  laporan diunggah sebagai artifact `laporan-kualitas`.
- `.github/workflows/release.yml`: jalan saat tag `v*.*.*` di-push (`git tag -a v1.6.0 -m "…" && git push origin v1.6.0`).
  Membuat AAB ter-sign + mapping. Secret opsional: `KEYSTORE_BASE64`, `KS_PASS`, `KS_ALIAS`, `KEY_PASS`,
  `GOOGLE_SERVICES_JSON_BASE64`, `FIREBASE_SA_BASE64` (App Distribution).

### Langkah praktik → commit

| Langkah | Issue |
|---|---|
| Unit test: MockK, Turbine, `MainDispatcherRule`, test Detail/Form ViewModel, parameterized test | #69 |
| Compose UI test dengan `testTag` + integration test Hilt (login → detail → daftar) | #70 |
| Code coverage Kover + batas minimum 50% | #71 |
| Android Lint + baseline, ktlint (`.editorconfig`), detekt + baseline | #72 |
| LeakCanary & StrictMode, perbaikan akses disk di main thread | #73 |
| Release signing, SemVer/versionCode, R8 seluruh aplikasi + keep rules | #74 |
| CI quality gate + workflow release (AAB ter-sign, mapping, App Distribution opsional) | #75 |
| PDF step-by-step Sesi 6 (langkah 51–58) & README | #76 |

## Menjalankan

Kebutuhan: Android Studio terbaru, JDK 25 (dipakai Gradle daemon), Android SDK 37.

```bash
./gradlew assembleDebug                                  # build APK debug (dev & prod)
./gradlew assembleDevDebug                               # hanya flavor dev
./gradlew lintDevDebug lintProdDebug                     # lint per flavor
./gradlew testDevDebugUnitTest testProdDebugUnitTest     # unit test
./gradlew assembleProdRelease                            # build release (R8)
./gradlew ktlintCheck detekt koverVerifyDevDebug         # quality gate Sesi 6 (lihat bagian Sesi 6)
```

> Di branch `sesi-1` belum ada flavor: pakai `./gradlew assembleDebug` dan `./gradlew lintDebug`.

Atau buka folder ini di Android Studio, tunggu Gradle sync, pilih build variant (`devDebug`/`prodDebug`)
di panel **Build Variants**, lalu **Run** ke emulator/HP.
Cek mode gelap (Settings › Display › Dark theme) dan putar layar ke landscape untuk melihat
layout list-detail.

Mulai `sesi-3`, jalankan flavor `devDebug` lalu login dengan akun latihan `peserta@contoh.id` /
`rahasia123`. Mulai `sesi-4`, isi database bisa dilihat di **App Inspection › Database Inspector**.
Lihat aksi aplikasi di Logcat dengan filter `package:mine tag:KatalogKursus` (▶ mulai, ✓ berhasil, ✗ gagal),
detail request dengan filter `tag:OkHttp`, atau **App Inspection › Network Inspector**.

## Lisensi

[MIT](LICENSE)
