package id.my.jvm.katalogkursus.data.remote.mapper

import id.my.jvm.katalogkursus.data.remote.dto.KursusDto
import id.my.jvm.katalogkursus.data.remote.dto.PendaftaranRequest
import id.my.jvm.katalogkursus.data.remote.dto.PesertaDto
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.model.Peserta
import java.time.Instant

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.31
 */

fun KursusDto.toDomain(): Kursus = Kursus(
    id = id,
    judul = judul,
    kategori = kategori,
    jumlahMateri = jumlahMateri,
    level = level,
    harga = harga,
    // Server lama kadang tidak mengirim harga_normal → anggap tidak ada diskon.
    hargaNormal = maxOf(hargaNormal, harga),
    peserta = peserta,
    deskripsi = deskripsi,
)

fun Pendaftaran.toRequest(): PendaftaranRequest = PendaftaranRequest(nama = nama, email = email, level = level)

fun PesertaDto.toDomain(): Peserta = Peserta(
    id = id,
    nama = nama,
    email = email,
    level = level,
    terdaftarPada = terdaftarPada?.let { runCatching { Instant.parse(it) }.getOrNull() },
)
