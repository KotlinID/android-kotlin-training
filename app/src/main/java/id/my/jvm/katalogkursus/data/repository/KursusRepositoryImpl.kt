package id.my.jvm.katalogkursus.data.repository

import android.util.Log
import id.my.jvm.katalogkursus.data.remote.api.KursusApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.mapper.toRequest
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.32
 */

/**
 * Implementasi [KursusRepository] dari REST API. Menggantikan FakeKursusRepository cukup lewat
 * binding Hilt — BerandaViewModel, DetailViewModel, dan FormViewModel tidak berubah (slide 101).
 *
 * Katalog dimuat sekali lalu disimpan di memori; Sesi 4 memindahkannya ke Room agar tersedia offline.
 */
@Singleton
class KursusRepositoryImpl @Inject constructor(
    private val api: KursusApi,
) : KursusRepository {

    private val kursus = MutableStateFlow<List<Kursus>?>(null) // null = belum dimuat
    private val favorit = MutableStateFlow(emptySet<Int>())
    private val mutex = Mutex()

    override fun observeAll(): Flow<List<Kursus>> = flow {
        muatBilaPerlu()
        emitAll(kursus.filterNotNull())
    }.retryWhen { cause, attempt ->
        // Hanya error jaringan yang layak diulang: 1 s, 2 s, 4 s (slide 73).
        val ulang = cause is IOException && attempt < MAKS_PERCOBAAN
        if (ulang) delay(1_000L shl attempt.toInt())
        ulang
    }.catch { e ->
        Log.w(TAG, "Gagal memuat katalog", e)
        emit(emptyList())
    }

    override fun observe(id: Int): Flow<Kursus?> = observeAll().map { list -> list.firstOrNull { it.id == id } }

    override fun observeFavorit(): Flow<Set<Int>> = favorit.asStateFlow()

    override suspend fun toggleFavorit(id: Int) {
        favorit.update { if (id in it) it - id else it + id }
    }

    override suspend fun daftar(pendaftaran: Pendaftaran): AppResult<Unit> =
        safeCall(TAG) { api.daftarPeserta(pendaftaran.kursusId, pendaftaran.toRequest()) }
            .also { hasil ->
                // Nama & email tidak dicatat: data pribadi tidak boleh masuk Logcat.
                if (hasil is AppResult.Ok) {
                    Log.i(TAG, "Pendaftaran berhasil: kursus id=${pendaftaran.kursusId}, level=${pendaftaran.level}")
                }
            }

    /** Mutex: beberapa layar yang berlangganan bersamaan tidak memicu request ganda. */
    private suspend fun muatBilaPerlu() = mutex.withLock {
        if (kursus.value == null) {
            val hasil = api.daftar().data.orEmpty().map { it.toDomain() }
            Log.i(TAG, "Katalog dimuat: ${hasil.size} kursus")
            kursus.value = hasil
        }
    }

    private companion object {
        const val TAG = "KursusRepository"
        const val MAKS_PERCOBAAN = 3L
    }
}
