package id.my.jvm.katalogkursus.data.remote

import kotlinx.serialization.json.Json

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.15
 */

/**
 * Satu konfigurasi JSON untuk seluruh aplikasi (slide 22): toleran terhadap field baru,
 * null pada tipe non-null dipaksa ke default, dan null tidak dikirim saat encode.
 */
val NetworkJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    explicitNulls = false
}
