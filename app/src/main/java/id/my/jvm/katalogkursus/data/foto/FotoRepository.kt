package id.my.jvm.katalogkursus.data.foto

import android.content.Context
import android.net.Uri
import androidx.work.WorkInfo
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import id.my.jvm.katalogkursus.data.remote.api.FotoApi
import id.my.jvm.katalogkursus.data.util.safeCall
import id.my.jvm.katalogkursus.domain.model.AppError
import id.my.jvm.katalogkursus.domain.model.AppResult
import id.my.jvm.katalogkursus.util.KatalogLog
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 06.12
 */

@Singleton
class FotoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: FotoApi,
) {
    /** File hasil kompres menunggu diunggah. Di filesDir (bukan cache) agar tidak dihapus sistem saat antre. */
    val fileAntre: File get() = File(context.filesDir, "unggah/foto-profil.jpg")

    /** Uri dari Photo Picker / kamera → JPEG terkompres di [fileAntre]. */
    suspend fun siapkan(uri: Uri): AppResult<File> = withContext(Dispatchers.Default) {
        val resolver = context.contentResolver
        val bytes = runCatching { KompresFoto.kompres({ resolver.openInputStream(uri) }) }.getOrNull()
            ?: return@withContext AppResult.Err(AppError.DATA_TIDAK_VALID)
        val file = fileAntre.apply { parentFile?.mkdirs() }
        withContext(Dispatchers.IO) { file.writeBytes(bytes) }
        KatalogLog.berhasil(TAG, "Foto dikompres: ${bytes.size / 1024} KB")
        AppResult.Ok(file)
    }

    /** Antrekan [UploadFotoWorker] untuk file yang sudah disiapkan. */
    fun jadwalkanUnggah(file: File) = UploadFotoWorker.jadwalkan(WorkManager.getInstance(context), file)

    /** Status unggahan terakhir (null bila belum pernah); bertahan walau layar/proses dibuat ulang. */
    fun statusUnggah(): Flow<WorkInfo?> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(UploadFotoWorker.NAMA_UNIK).map { it.lastOrNull() }

    suspend fun unggah(file: File, onProgress: (Int) -> Unit): AppResult<Unit> {
        val body = ProgressRequestBody(file.asRequestBody(JPEG)) { terkirim, total ->
            if (total > 0) onProgress((terkirim * 100 / total).toInt())
        }
        return safeCall(TAG) { api.unggah(MultipartBody.Part.createFormData("foto", file.name, body)) }
            .also { if (it is AppResult.Ok) KatalogLog.berhasil(TAG, "Foto profil terunggah") }
    }

    private companion object {
        const val TAG = "Foto"
        val JPEG = "image/jpeg".toMediaType()
    }
}
