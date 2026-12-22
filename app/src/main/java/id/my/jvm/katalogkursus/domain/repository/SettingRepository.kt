package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.Pengaturan
import id.my.jvm.katalogkursus.domain.model.Tema
import id.my.jvm.katalogkursus.domain.model.UrutanKontak
import kotlinx.coroutines.flow.Flow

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
/** Preferensi pengguna. Dibaca sebagai Flow sehingga UI otomatis berubah saat nilainya diganti. */
interface SettingRepository {
    val pengaturan: Flow<Pengaturan>

    suspend fun setTema(tema: Tema)

    suspend fun setUrutanKontak(urutan: UrutanKontak)
}
