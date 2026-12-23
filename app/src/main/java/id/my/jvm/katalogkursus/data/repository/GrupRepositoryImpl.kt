package id.my.jvm.katalogkursus.data.repository

import id.my.jvm.katalogkursus.data.local.dao.GrupDao
import id.my.jvm.katalogkursus.data.local.entity.GrupEntity
import id.my.jvm.katalogkursus.data.local.mapper.toDomain
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Grup
import id.my.jvm.katalogkursus.domain.model.Kontak
import id.my.jvm.katalogkursus.domain.repository.GrupRepository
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
 * Time: 07.10
 */
@Singleton
class GrupRepositoryImpl @Inject constructor(
    private val dao: GrupDao,
) : GrupRepository {

    override fun ringkasan(): Flow<List<Grup>> = dao.ringkasan().map { list -> list.map { it.toDomain() } }

    override fun anggota(grupId: Long): Flow<Pair<Grup, List<Kontak>>?> =
        dao.grupDenganKontak(grupId).map { relasi ->
            relasi?.let { r ->
                r.grup.toDomain(jumlah = r.kontak.size) to r.kontak.map { it.toDomain() }.sortedBy { it.nama.lowercase() }
            }
        }

    override suspend fun tambah(nama: String): AppResult<Long> {
        val bersih = nama.trim()
        if (bersih.isEmpty()) return AppResult.Err(AppError.DATA_TIDAK_VALID, mapOf(FIELD_NAMA to "Nama grup wajib diisi"))
        if (dao.idDenganNama(bersih) != null) {
            return AppResult.Err(AppError.DATA_TIDAK_VALID, mapOf(FIELD_NAMA to "Grup \"$bersih\" sudah ada"))
        }
        val id = dao.insert(GrupEntity(nama = bersih))
        KatalogLog.berhasil(FITUR, "Grup ditambah: id=$id")
        return AppResult.Ok(id)
    }

    override suspend fun hapus(grupId: Long) {
        dao.hapus(grupId)
        KatalogLog.berhasil(FITUR, "Grup dihapus: id=$grupId (anggota → tanpa grup)")
    }

    companion object {
        const val FITUR = "Grup"
        const val FIELD_NAMA = "nama"
    }
}
