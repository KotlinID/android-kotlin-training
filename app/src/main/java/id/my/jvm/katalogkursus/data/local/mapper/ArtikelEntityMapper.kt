package id.my.jvm.katalogkursus.data.local.mapper

import id.my.jvm.katalogkursus.data.local.entity.ArtikelEntity
import id.my.jvm.katalogkursus.domain.model.Artikel

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.26
 */
fun ArtikelEntity.toDomain(): Artikel = Artikel(
    id = id,
    judul = judul,
    ringkasan = ringkasan,
    isi = isi,
    kategori = kategori,
    penulis = penulis,
    tags = tags,
    terbit = terbit,
)

fun Artikel.toEntity(urutan: Int): ArtikelEntity = ArtikelEntity(
    id = id,
    judul = judul,
    ringkasan = ringkasan,
    isi = isi,
    kategori = kategori,
    penulis = penulis,
    tags = tags,
    terbit = terbit,
    urutan = urutan,
)
