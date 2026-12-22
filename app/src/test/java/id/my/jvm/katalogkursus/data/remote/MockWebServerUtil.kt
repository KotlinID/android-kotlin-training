package id.my.jvm.katalogkursus.data.remote

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 03.34
 */

/** Retrofit yang mengarah ke MockWebServer dengan konfigurasi JSON yang sama seperti aplikasi. */
fun MockWebServer.retrofit(client: OkHttpClient = OkHttpClient()): Retrofit = Retrofit.Builder()
    .baseUrl(url("/"))
    .client(client)
    .addConverterFactory(NetworkJson.asConverterFactory("application/json".toMediaType()))
    .build()

fun json(body: String, code: Int = 200): MockResponse = MockResponse()
    .setResponseCode(code)
    .setHeader("Content-Type", "application/json")
    .setBody(body)
