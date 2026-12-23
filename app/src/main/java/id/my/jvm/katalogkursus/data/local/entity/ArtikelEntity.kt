package id.my.jvm.katalogkursus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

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
/**
 * Cache artikel untuk Paging + RemoteMediator (versi 5, slide 74). [urutan] menyimpan posisi sesuai
 * urutan server, karena PagingSource dari Room harus membaca dengan urutan yang sama.
 */
@Entity(tableName = "artikel")
data class ArtikelEntity(
    @PrimaryKey val id: Int,
    val judul: String,
    val ringkasan: String,
    val isi: String,
    val kategori: String,
    val penulis: String,
    val tags: List<String>,
    val terbit: Instant?,
    val urutan: Int,
)

/** Halaman berikutnya per daftar (slide 75); null = sudah habis. */
@Entity(tableName = "remote_key")
data class RemoteKey(@PrimaryKey val label: String, val nextPage: Int?)
