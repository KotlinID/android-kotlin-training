package id.my.jvm.katalogkursus.domain.model

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.17
 */

/** Profil pengguna yang sedang login. */
data class Profil(
    val id: Int,
    val nama: String,
    val email: String,
    /** URL absolut foto profil (berisi ?v=versi agar cache Coil berganti saat foto diganti); null = belum ada. */
    val avatarUrl: String? = null,
)
