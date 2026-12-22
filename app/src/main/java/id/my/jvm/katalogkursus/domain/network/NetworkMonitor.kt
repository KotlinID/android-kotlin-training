package id.my.jvm.katalogkursus.domain.network

import kotlinx.coroutines.flow.Flow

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

/** Status koneksi perangkat. Interface di domain agar ViewModel bisa diuji dengan versi palsu. */
interface NetworkMonitor {
    /** true bila ada jaringan aktif. "Terhubung" belum menjamin internet bisa diakses — error request tetap ditangani. */
    val online: Flow<Boolean>
}
