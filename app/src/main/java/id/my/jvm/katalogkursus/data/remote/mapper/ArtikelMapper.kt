package id.my.jvm.katalogkursus.data.remote.mapper

import id.my.jvm.katalogkursus.data.remote.dto.ArtikelDto
import id.my.jvm.katalogkursus.domain.model.Artikel
import java.time.Instant

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.21
 */

/** DTO → domain di data layer; domain & UI tidak pernah melihat DTO. */
fun ArtikelDto.toDomain(): Artikel = Artikel(
    id = id,
    judul = judul,
    ringkasan = ringkasan,
    isi = isi,
    kategori = kategori,
    penulis = penulis?.nama.orEmpty(),
    tags = tags,
    terbit = publishedAt?.let { runCatching { Instant.parse(it) }.getOrNull() },
)
