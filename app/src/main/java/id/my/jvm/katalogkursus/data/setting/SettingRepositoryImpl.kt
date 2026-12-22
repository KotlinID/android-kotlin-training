package id.my.jvm.katalogkursus.data.setting

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import id.my.jvm.katalogkursus.domain.model.Pengaturan
import id.my.jvm.katalogkursus.domain.model.Tema
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import id.my.jvm.katalogkursus.domain.repository.SettingRepository
import id.my.jvm.katalogkursus.util.KatalogLog
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.48
 */
/**
 * Pengaturan di DataStore Preferences (slide 13–15): asinkron, aman dipanggil dari main thread,
 * dan perubahan langsung terpancar lewat Flow. Enum disimpan sebagai nama (String), bukan ordinal,
 * agar urutan enum boleh berubah tanpa merusak data lama.
 */
@Singleton
class SettingRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingRepository {

    override val pengaturan: Flow<Pengaturan> = dataStore.data
        .catch { e ->
            // File tidak terbaca: pakai nilai bawaan, jangan crash (slide 14).
            if (e is IOException) {
                KatalogLog.gagal(FITUR, "Gagal membaca DataStore, memakai nilai bawaan", e)
                emit(emptyPreferences())
            } else {
                throw e
            }
        }
        .map { p ->
            Pengaturan(
                tema = p[KEY_TEMA].keEnum(Tema.SISTEM),
                urutanKontak = p[KEY_URUTAN_KONTAK].keEnum(UrutanKontak.NAMA),
            )
        }
        .distinctUntilChanged()

    override suspend fun setTema(tema: Tema) {
        simpan("tema = $tema") { it[KEY_TEMA] = tema.name }
    }

    override suspend fun setUrutanKontak(urutan: UrutanKontak) {
        simpan("urutan kontak = $urutan") { it[KEY_URUTAN_KONTAK] = urutan.name }
    }

    /** edit() atomik: baca-ubah-tulis dalam satu transaksi, I/O dijalankan DataStore di luar main thread. */
    private suspend fun simpan(keterangan: String, ubah: (MutablePreferences) -> Unit) {
        try {
            dataStore.edit { ubah(it) }
            KatalogLog.berhasil(FITUR, "Disimpan: $keterangan")
        } catch (e: IOException) {
            KatalogLog.gagal(FITUR, "Gagal menyimpan $keterangan", e)
        }
    }

    private companion object {
        const val FITUR = "Pengaturan"
        val KEY_TEMA = stringPreferencesKey("tema")
        val KEY_URUTAN_KONTAK = stringPreferencesKey("urutan_kontak")
    }
}

private inline fun <reified E : Enum<E>> String?.keEnum(bawaan: E): E =
    this?.let { nama -> enumValues<E>().firstOrNull { it.name == nama } } ?: bawaan
