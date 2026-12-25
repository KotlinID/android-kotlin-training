package id.my.jvm.katalogkursus.data.repository

import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.domain.model.Kursus
import id.my.jvm.katalogkursus.domain.model.Pendaftaran
import id.my.jvm.katalogkursus.domain.repository.KursusRepository
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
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
 * Date: 22/12/26
 * Time: 06.10
 */

/**
 * Repository palsu berisi data dummy di memori. Sejak Sesi 3 diganti KursusRepositoryImpl (Retrofit);
 * tetap dipakai untuk unit test dan sebagai data server tiruan flavor dev.
 */
class FakeKursusRepository(seed: List<Kursus>, private val latencyMs: Long) : KursusRepository {

    @Inject
    constructor() : this(seed = DUMMY, latencyMs = 1_000)

    private val kursus = MutableStateFlow(seed)
    private val favorit = MutableStateFlow(emptySet<Int>())
    private val mutex = Mutex()
    private val pendaftaran = mutableListOf<Pendaftaran>()

    override fun observeAll(): Flow<List<Kursus>> = kursus.asStateFlow()

    override fun observe(id: Int): Flow<Kursus?> = kursus.map { list -> list.firstOrNull { it.id == id } }

    override fun observeFavorit(): Flow<Set<Int>> = favorit.asStateFlow()

    override suspend fun toggleFavorit(id: Int) {
        favorit.update { if (id in it) it - id else it + id }
    }

    override suspend fun daftar(pendaftaran: Pendaftaran): AppResult<Unit> {
        delay(latencyMs) // simulasi latensi jaringan
        return mutex.withLock {
            when {
                kursus.value.none { it.id == pendaftaran.kursusId } -> AppResult.Err(AppError.TIDAK_DITEMUKAN)

                this.pendaftaran.any {
                    it.kursusId == pendaftaran.kursusId && it.email.equals(pendaftaran.email, ignoreCase = true)
                } -> AppResult.Err(AppError.SUDAH_TERDAFTAR)

                else -> {
                    this.pendaftaran += pendaftaran
                    AppResult.Ok(Unit)
                }
            }
        }
    }

    companion object {
        val DUMMY: List<Kursus> = listOf(
            Kursus(
                1, "Dasar Pemrograman Kotlin", "Kotlin", 24, "Pemula", 0, 0, 1250,
                "Mulai dari variabel, fungsi, null safety, hingga collection. Cocok untuk developer Java yang ingin beralih ke Kotlin dengan cepat dan idiomatis.",
            ),
            Kursus(
                2, "Kotlin Coroutines & Flow", "Kotlin", 18, "Menengah", 249_000, 399_000, 640,
                "Pelajari suspend function, structured concurrency, Flow, StateFlow, dan penanganan error pada kode asinkron modern.",
            ),
            Kursus(
                3, "Jetpack Compose untuk Pemula", "Android", 30, "Pemula", 199_000, 299_000, 980,
                "Bangun UI deklaratif dengan composable, modifier, layout, state, dan Material 3 langkah demi langkah.",
            ),
            Kursus(
                4, "Arsitektur Aplikasi Android", "Android", 22, "Menengah", 349_000, 349_000, 410,
                "MVVM, Clean Architecture, Repository, Use Case, dan Dependency Injection dengan Hilt untuk aplikasi yang mudah dirawat.",
            ),
            Kursus(
                5, "Room & DataStore", "Android", 14, "Menengah", 179_000, 249_000, 305,
                "Simpan data lokal dengan Room, migrasi skema, relasi tabel, serta preferensi dengan DataStore.",
            ),
            Kursus(
                6, "Testing Aplikasi Android", "Android", 16, "Mahir", 299_000, 449_000, 190,
                "Unit test ViewModel, fake repository, UI test Compose, dan integrasi CI untuk menjaga kualitas aplikasi.",
            ),
            Kursus(
                7, "Prinsip Desain UI Mobile", "UI/UX", 12, "Pemula", 0, 0, 870,
                "Hierarki visual, tipografi, warna, spacing, dan aksesibilitas untuk antarmuka mobile yang nyaman dipakai.",
            ),
            Kursus(
                8, "Figma untuk Developer", "UI/UX", 10, "Pemula", 99_000, 149_000, 520,
                "Membaca desain, inspect ukuran & warna, serta menerjemahkan komponen Figma ke Compose.",
            ),
            Kursus(
                9, "REST API dengan Ktor", "Backend", 20, "Menengah", 279_000, 279_000, 260,
                "Membuat REST API dengan Ktor: routing, serialization, autentikasi JWT, dan koneksi database.",
            ),
            Kursus(
                10, "Spring Boot dengan Kotlin", "Backend", 26, "Mahir", 399_000, 599_000, 345,
                "Bangun backend production-ready dengan Spring Boot, Spring Data JPA, validasi, dan testing memakai Kotlin.",
            ),
        )
    }
}
