package id.my.jvm.katalogkursus.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 22/12/26
 * Time: 06.13
 */

// Route type-safe (Navigation 2.8+): argumen dicek compiler, bukan string "detail/{id}".

@Serializable
object Login

@Serializable
object Beranda

@Serializable
data class Detail(val kursusId: Int)

@Serializable
data class FormPendaftaran(val kursusId: Int)

@Serializable
data class DaftarPeserta(val kursusId: Int)

@Serializable
object Profil

@Serializable
object DaftarArtikel

@Serializable
data class DetailArtikel(val artikelId: Int)

// Sesi 4
@Serializable
object Pengaturan

@Serializable
object DaftarKontak

@Serializable
data class DetailKontak(val kontakId: Long)

@Serializable
object DaftarGrup

@Serializable
data class DetailGrup(val grupId: Long)

/** kontakId null = tambah kontak baru, selain itu edit (slide 92). */
@Serializable
data class FormKontak(val kontakId: Long? = null)
