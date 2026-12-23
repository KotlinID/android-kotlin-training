package id.my.jvm.katalogkursus.data.repository

import id.my.jvm.katalogkursus.data.local.dao.KursusDao
import id.my.jvm.katalogkursus.data.local.dao.SinkronMetaDao
import id.my.jvm.katalogkursus.data.local.entity.SinkronMeta
import id.my.jvm.katalogkursus.data.local.mapper.toDomain
import id.my.jvm.katalogkursus.data.local.mapper.toEntity
import id.my.jvm.katalogkursus.data.remote.api.KursusApi
import id.my.jvm.katalogkursus.data.remote.mapper.toDomain
import id.my.jvm.katalogkursus.data.remote.mapper.toRequest
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.di.ApplicationScope
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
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
 * Time: 07.21
 */
/**
 * Sesi 4 — offline-first (slide 62–69). Room adalah single source of truth:
 * - UI selalu membaca dari Room → katalog tetap tampil saat offline.
 * - Jaringan hanya memperbarui Room (stale-while-revalidate); Flow Room lalu memperbarui UI.
 * - Refresh otomatis hanya bila cache kosong atau lebih tua dari [TTL_MS]; pull-to-refresh memaksa.
 *
 * Antarmuka KursusRepository tetap sama, sehingga BerandaViewModel, DetailViewModel & FormViewModel tidak berubah.
 */
@Singleton
class KursusRepositoryImpl(
    private val api: KursusApi,
    private val dao: KursusDao,
    private val meta: SinkronMetaDao,
    private val scope: CoroutineScope,
    private val sekarang: () -> Long,
) : KursusRepository {

    @Inject
    constructor(api: KursusApi, dao: KursusDao, meta: SinkronMetaDao, @ApplicationScope scope: CoroutineScope) :
        this(api, dao, meta, scope, System::currentTimeMillis)

    private val mutex = Mutex()
    private val _menyegarkan = MutableStateFlow(false)
    override val menyegarkan: StateFlow<Boolean> = _menyegarkan.asStateFlow()

    /** Pancarkan data lokal segera, lalu revalidasi di latar (scope aplikasi, tidak batal saat layar ditutup). */
    override fun observeAll(): Flow<List<Kursus>> = dao.observeAll()
        .map { list -> list.map { it.toDomain() } }
        .onStart { scope.launch { refresh(paksa = false) } }

    override fun observe(id: Int): Flow<Kursus?> = dao.observe(id).map { it?.toDomain() }.distinctUntilChanged()

    override fun observeFavorit(): Flow<Set<Int>> = dao.observeFavorit().map { it.toSet() }

    override suspend fun toggleFavorit(id: Int) {
        dao.toggleFavorit(id)
        KatalogLog.info(TAG, "Favorit kursus id=$id diubah (tersimpan di Room)")
    }

    override fun terakhirSinkron(): Flow<Long?> = meta.observeWaktu(KUNCI)

    /**
     * Mutex: beberapa layar yang berlangganan bersamaan tidak memicu request ganda — pemanggil kedua
     * menunggu lalu melihat cache sudah segar.
     */
    override suspend fun refresh(paksa: Boolean): AppResult<Unit> = mutex.withLock {
        val terakhir = meta.waktu(KUNCI)
        val segar = terakhir != null && sekarang() - terakhir < TTL_MS
        if (!paksa && segar) {
            KatalogLog.info(TAG, "Katalog dari cache Room (sinkron ${(sekarang() - terakhir) / 1000} dtk lalu, tanpa request)")
            return@withLock AppResult.Ok(Unit)
        }
        _menyegarkan.value = true
        val hasil = safeCall(TAG) {
            val remote = api.daftar().data.orEmpty().map { it.toDomain() }
            dao.gantiSemua(remote.map { it.toEntity() })
            meta.simpan(SinkronMeta(KUNCI, sekarang()))
            KatalogLog.berhasil(TAG, "Katalog disinkronkan dari API: ${remote.size} kursus → Room")
        }
        if (hasil is AppResult.Err) KatalogLog.info(TAG, "Sinkron gagal (${hasil.error}), data lama di Room tetap tampil")
        _menyegarkan.value = false
        hasil
    }

    override suspend fun daftar(pendaftaran: Pendaftaran): AppResult<Unit> =
        safeCall(TAG) { api.daftarPeserta(pendaftaran.kursusId, pendaftaran.toRequest()) }

    companion object {
        private const val TAG = "Kursus"
        const val KUNCI = "kursus"

        /** Katalog jarang berubah: anggap segar selama 15 menit (slide 64). */
        const val TTL_MS = 15 * 60 * 1000L
    }
}
