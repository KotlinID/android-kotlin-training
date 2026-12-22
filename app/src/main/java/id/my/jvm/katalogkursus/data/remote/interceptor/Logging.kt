package id.my.jvm.katalogkursus.data.remote.interceptor

import android.util.Log
import id.my.jvm.katalogkursus.BuildConfig
import okhttp3.logging.HttpLoggingInterceptor

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.20
 */

/** Nilai rahasia di body JSON (token & password), mis. `"access_token":"eyJ..."`. */
private val TOKEN_DI_BODY = Regex("(\"(?:access_token|refresh_token|password)\"\\s*:\\s*\")[^\"]+")

/**
 * Logging HTTP ke Logcat (tag `OkHttp`) hanya di build debug (slide 46).
 * Header Authorization serta token & password di body diganti ██ agar tidak pernah tercetak.
 */
fun loggingInterceptor(): HttpLoggingInterceptor =
    HttpLoggingInterceptor { pesan -> Log.d("OkHttp", redaksiToken(pesan)) }.apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        redactHeader("Authorization")
    }

fun redaksiToken(pesan: String): String = pesan.replace(TOKEN_DI_BODY, "$1██")
