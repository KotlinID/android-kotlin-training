package id.my.jvm.katalogkursus.data.file

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.data.local.AppDatabase
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.entity.KontakEntity
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.repository.CsvRepository
import id.my.jvm.katalogkursus.domain.repository.HasilImpor
import id.my.jvm.katalogkursus.util.KatalogLog
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.17
 */
/**
 * Export & import CSV (slide 22, 97). File dibaca/ditulis lewat ContentResolver di Dispatchers.IO;
 * aplikasi tidak butuh izin penyimpanan karena pengguna sendiri yang memilih file lewat SAF.
 */
@Singleton
class CsvRepositoryImpl(
    private val context: Context,
    private val db: AppDatabase,
    private val io: CoroutineDispatcher,
) : CsvRepository {

    @Inject
    constructor(@ApplicationContext context: Context, db: AppDatabase) : this(context, db, Dispatchers.IO)

    override suspend fun ekspor(uri: String): AppResult<Int> = aman("Export") {
        val output = context.contentResolver.openOutputStream(Uri.parse(uri), "wt") ?: error("File tidak bisa dibuka")
        output.use { tulis(it) }
    }

    override suspend fun impor(uri: String): AppResult<HasilImpor> = aman("Import") {
        val input = context.contentResolver.openInputStream(Uri.parse(uri)) ?: error("File tidak bisa dibuka")
        input.use { baca(it) }
    }

    /** Ditulis terpisah dari Uri agar bisa diuji dengan stream biasa. */
    suspend fun tulis(output: OutputStream): Int = withContext(io) {
        val kontak = db.kontakDao().semua()
        val namaGrup = db.grupDao().semuaSekali().associate { it.id to it.nama }
        output.bufferedWriter().use { w ->
            w.appendLine(KontakCsv.baris(KontakCsv.HEADER))
            kontak.forEach { k ->
                w.appendLine(
                    KontakCsv.baris(
                        listOf(k.nama, k.telepon, k.email, k.alamat, if (k.favorit) "1" else "0", k.grupId?.let(namaGrup::get)),
                    ),
                )
            }
        }
        KatalogLog.berhasil(FITUR, "Export ${kontak.size} kontak")
        kontak.size
    }

    /**
     * Semua baris valid dimasukkan dalam SATU transaksi (slide 97): cepat, dan bila gagal di tengah tidak ada
     * data setengah jadi. Nomor yang sudah ada diabaikan (OnConflict IGNORE) dan dihitung "dilewati".
     */
    suspend fun baca(input: InputStream): HasilImpor = withContext(io) {
        val hasil = input.bufferedReader().useLines { KontakCsv.baca(it) }
        val sekarang = System.currentTimeMillis()
        val diimpor = db.withTransaction {
            val grupDao = db.grupDao()
            val idGrup = mutableMapOf<String, Long>()
            // Buat grup yang belum ada lebih dulu.
            hasil.valid.mapNotNull { it.grup }.distinctBy { it.lowercase() }.forEach { nama ->
                val id = grupDao.idDenganNama(nama) ?: grupDao.insert(GrupEntity(nama = nama))
                idGrup[nama.lowercase()] = id
            }
            val entity = hasil.valid.mapIndexed { i, b ->
                KontakEntity(
                    nama = b.nama,
                    telepon = b.telepon,
                    email = b.email,
                    alamat = b.alamat,
                    favorit = b.favorit,
                    grupId = b.grup?.let { idGrup[it.lowercase()] },
                    dibuat = sekarang + i,
                )
            }
            db.kontakDao().insertSemua(entity).count { it != -1L }
        }
        val ringkas = HasilImpor(diimpor = diimpor, dilewati = hasil.dilewati + (hasil.valid.size - diimpor))
        KatalogLog.berhasil(FITUR, "Import: ${ringkas.diimpor} diimpor, ${ringkas.dilewati} dilewati")
        ringkas
    }

    private suspend fun <T> aman(aksi: String, blok: suspend () -> T): AppResult<T> = try {
        AppResult.Ok(blok())
    } catch (e: Exception) {
        if (e is kotlinx.coroutines.CancellationException) throw e
        KatalogLog.gagal(FITUR, "$aksi gagal", e)
        AppResult.Err(AppError.LAIN)
    }

    private companion object {
        const val FITUR = "CSV"
    }
}
