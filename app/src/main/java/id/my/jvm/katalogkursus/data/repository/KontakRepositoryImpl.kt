package id.my.jvm.katalogkursus.data.repository

import android.database.sqlite.SQLiteConstraintException
import id.my.jvm.katalogkursus.data.local.dao.KontakDao
import id.my.jvm.katalogkursus.data.local.mapper.toDomain
import id.my.jvm.katalogkursus.data.local.mapper.toEntity
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import id.my.jvm.katalogkursus.domain.repository.KontakRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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
/** Log hanya berisi id & jumlah — nama dan nomor kontak adalah data pribadi. */
@Singleton
class KontakRepositoryImpl @Inject constructor(
    private val dao: KontakDao,
) : KontakRepository {

    override fun daftar(query: String, hanyaFavorit: Boolean, urutan: UrutanKontak): Flow<List<Kontak>> =
        dao.daftar(query.trim(), hanyaFavorit, urutan.kolom).map { list -> list.map { it.toDomain() } }

    override fun observe(id: Long): Flow<Kontak?> = dao.byId(id).map { it?.toDomain() }

    override suspend fun simpan(kontak: Kontak): AppResult<Long> {
        val entity = kontak.toEntity()
        val pemilik = dao.idDenganTelepon(entity.telepon)
        if (pemilik != null && pemilik != entity.id) {
            KatalogLog.info(FITUR, "Nomor sudah dipakai kontak id=$pemilik")
            return nomorGanda()
        }
        return try {
            val rowId = dao.upsert(entity)
            val id = if (entity.id == 0L) rowId else entity.id
            KatalogLog.berhasil(FITUR, "Kontak ${if (entity.id == 0L) "ditambah" else "diubah"}: id=$id")
            AppResult.Ok(id)
        } catch (e: SQLiteConstraintException) {
            // Jaga-jaga bila dua simpan berjalan bersamaan: UNIQUE INDEX tetap jadi penjaga terakhir.
            KatalogLog.gagal(FITUR, "Constraint ditolak database", e)
            nomorGanda()
        }
    }

    override suspend fun hapus(kontak: Kontak) {
        dao.delete(kontak.toEntity())
        KatalogLog.berhasil(FITUR, "Kontak dihapus: id=${kontak.id}")
    }

    override suspend fun setFavorit(id: Long, favorit: Boolean) {
        dao.setFavorit(id, favorit)
        KatalogLog.info(FITUR, "Favorit id=$id = $favorit")
    }

    private fun nomorGanda() =
        AppResult.Err(AppError.DATA_TIDAK_VALID, fields = mapOf(FIELD_TELEPON to "Nomor sudah terdaftar"))

    companion object {
        const val FITUR = "Kontak"
        const val FIELD_TELEPON = "telepon"
    }
}

/** Nilai yang dikenali query KontakDao.daftar. */
private val UrutanKontak.kolom: String
    get() = when (this) {
        UrutanKontak.NAMA -> "nama"
        UrutanKontak.TERBARU -> "terbaru"
    }
