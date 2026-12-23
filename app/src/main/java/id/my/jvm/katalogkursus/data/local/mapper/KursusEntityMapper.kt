package id.my.jvm.katalogkursus.data.local.mapper

import id.my.jvm.katalogkursus.data.local.entity.KursusEntity
import id.my.jvm.katalogkursus.domain.model.Kursus

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.21
 */
fun KursusEntity.toDomain(): Kursus = Kursus(
    id = id,
    judul = judul,
    kategori = kategori,
    jumlahMateri = jumlahMateri,
    level = level,
    harga = harga,
    hargaNormal = hargaNormal,
    peserta = peserta,
    deskripsi = deskripsi,
)

fun Kursus.toEntity(): KursusEntity = KursusEntity(
    id = id,
    judul = judul,
    kategori = kategori,
    jumlahMateri = jumlahMateri,
    level = level,
    harga = harga,
    hargaNormal = hargaNormal,
    peserta = peserta,
    deskripsi = deskripsi,
)
