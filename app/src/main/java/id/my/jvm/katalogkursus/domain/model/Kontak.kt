package id.my.jvm.katalogkursus.domain.model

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
/** Model bisnis kontak: Kotlin murni, tidak tahu Room. */
data class Kontak(
    val id: Long = 0,
    val nama: String,
    val telepon: String,
    val email: String? = null,
    val alamat: String? = null,
    val favorit: Boolean = false,
    val fotoPath: String? = null,
    val grupId: Long? = null,
    val dibuat: Long = 0,
)

/** Grup kontak beserta jumlah anggotanya (dari view RingkasanGrup). */
data class Grup(
    val id: Long,
    val nama: String,
    val jumlah: Int = 0,
)
