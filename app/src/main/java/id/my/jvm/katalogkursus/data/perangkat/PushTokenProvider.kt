package id.my.jvm.katalogkursus.data.perangkat

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.57
 */

/** Sumber token push. Firebase bila aktif, selain itu tidak ada token (aplikasi tetap jalan). */
interface PushTokenProvider {
    /** null bila push tidak tersedia (tanpa google-services.json / Play Services). */
    suspend fun token(): String?
}

class FirebasePushTokenProvider(private val messaging: FirebaseMessaging) : PushTokenProvider {
    /** Task Play Services → suspend lewat kotlinx-coroutines-play-services. */
    override suspend fun token(): String? = messaging.token.await()
}

object NoOpPushTokenProvider : PushTokenProvider {
    override suspend fun token(): String? = null
}
