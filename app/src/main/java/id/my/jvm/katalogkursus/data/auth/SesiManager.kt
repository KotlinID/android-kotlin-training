package id.my.jvm.katalogkursus.data.auth

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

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

/**
 * Memberi tahu seluruh aplikasi bahwa sesi berakhir (refresh token gagal) — slide 59.
 * Dikumpulkan sekali di level aplikasi → navigasi ke Login + satu Snackbar, bukan dialog di setiap layar.
 */
@Singleton
class SesiManager @Inject constructor() {
    private val _kedaluwarsa = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val kedaluwarsa: SharedFlow<Unit> = _kedaluwarsa.asSharedFlow()

    fun beritahuKedaluwarsa() {
        _kedaluwarsa.tryEmit(Unit)
    }
}
