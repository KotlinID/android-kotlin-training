package id.my.jvm.katalogkursus.data.local.mapper

import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.domain.model.Kontak

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.52
 */
fun KontakEntity.toDomain(): Kontak = Kontak(
    id = id,
    nama = nama,
    telepon = telepon,
    email = email,
    alamat = alamat,
    favorit = favorit,
    fotoPath = fotoPath,
    dibuat = dibuat,
)

/** [dibuat] 0 berarti kontak baru → isi dengan waktu sekarang. */
fun Kontak.toEntity(sekarang: Long = System.currentTimeMillis()): KontakEntity = KontakEntity(
    id = id,
    nama = nama.trim(),
    telepon = telepon.trim(),
    email = email?.trim()?.ifBlank { null },
    alamat = alamat?.trim()?.ifBlank { null },
    favorit = favorit,
    fotoPath = fotoPath,
    dibuat = if (dibuat == 0L) sekarang else dibuat,
)
