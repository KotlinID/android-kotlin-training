# Sesi 6 (slide 76–77): aturan R8 tambahan untuk build release Katalog Kursus.
# Library yang dipakai (Retrofit 3, OkHttp, kotlinx.serialization, Room, Hilt, WorkManager, Coil, Firebase)
# sudah membawa consumer rules sendiri — file ini hanya berisi yang khusus aplikasi.

# Pertahankan nomor baris agar stack trace di Crashlytics/Logcat bisa dibaca setelah retrace (mapping.txt),
# tapi sembunyikan nama file sumber asli.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Tipe generik & anotasi dibutuhkan Retrofit untuk membaca signature fungsi suspend di interface API.
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
