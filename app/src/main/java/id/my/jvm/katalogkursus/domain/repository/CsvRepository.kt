package id.my.jvm.katalogkursus.domain.repository

import id.my.jvm.katalogkursus.domain.model.AppResult

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.17
 */
data class HasilImpor(val diimpor: Int, val dilewati: Int)

/** Export/import kontak ke file pilihan pengguna. [uri] adalah content:// dari Storage Access Framework. */
interface CsvRepository {
    suspend fun ekspor(uri: String): AppResult<Int>

    suspend fun impor(uri: String): AppResult<HasilImpor>
}
