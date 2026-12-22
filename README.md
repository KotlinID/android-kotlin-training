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

Slide Sesi 2 dan PDF step-by-step Sesi 1 & 2 ada di branch [`sesi-2`](https://github.com/KotlinID/android-kotlin-training/tree/sesi-2/docs).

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

### Struktur package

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

## Menjalankan

Kebutuhan: Android Studio terbaru, JDK 25 (dipakai Gradle daemon), Android SDK 37.

```bash
./gradlew assembleDebug        # build APK debug
./gradlew lintDebug            # lint
```

Atau buka folder ini di Android Studio, tunggu Gradle sync, lalu **Run** ke emulator/HP.
Cek mode gelap (Settings › Display › Dark theme) dan putar layar ke landscape untuk melihat
layout list-detail.

## Lisensi

[MIT](LICENSE)
