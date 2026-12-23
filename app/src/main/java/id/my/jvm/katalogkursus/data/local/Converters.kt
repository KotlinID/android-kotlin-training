package id.my.jvm.katalogkursus.data.local

import androidx.room.TypeConverter
import java.time.Instant

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.26
 */
/**
 * TypeConverter (slide 89): SQLite hanya mengenal INTEGER/REAL/TEXT/BLOB, jadi tipe Kotlin lain
 * diubah dulu. Instant ↔ epoch millis, List<String> ↔ teks dipisah "\n" (tag tidak memuat baris baru).
 */
class Converters {
    @TypeConverter
    fun instantKeLong(i: Instant?): Long? = i?.toEpochMilli()

    @TypeConverter
    fun longKeInstant(ms: Long?): Instant? = ms?.let(Instant::ofEpochMilli)

    @TypeConverter
    fun listKeTeks(list: List<String>): String = list.joinToString(PEMISAH)

    @TypeConverter
    fun teksKeList(teks: String): List<String> = if (teks.isEmpty()) emptyList() else teks.split(PEMISAH)

    private companion object {
        const val PEMISAH = "\n"
    }
}
