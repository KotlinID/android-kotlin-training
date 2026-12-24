package id.my.jvm.katalogkursus.data.notifikasi

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 25/12/26
 * Time: 05.41
 */
@RunWith(RobolectricTestRunner::class)
class NotifierTest {

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val manager = app.getSystemService(NotificationManager::class.java)
    private val notifier = Notifier(app)

    @Test
    fun `tiga channel dibuat dengan importance sesuai`() {
        notifier.buatChannel()
        val channel = manager.notificationChannels.associateBy { it.id }
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.getValue("pengingat").importance)
        assertEquals(NotificationManager.IMPORTANCE_LOW, channel.getValue("upload").importance)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, channel.getValue("promo").importance)
    }

    @Test
    fun `tanpa izin POST_NOTIFICATIONS notifikasi tidak ditampilkan`() {
        notifier.buatChannel()
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertFalse(notifier.tampilkan(PesanPush("Judul", "Isi", 4)))
        assertTrue(shadowOf(manager).allNotifications.isEmpty())
    }

    @Test
    fun `dengan izin notifikasi tampil dan membawa deep link`() {
        notifier.buatChannel()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(notifier.tampilkan(PesanPush("Judul", "Isi", 4, KanalNotifikasi.PENGINGAT)))
        val n = shadowOf(manager).allNotifications.single()
        assertEquals("pengingat", n.channelId)
        val intent = shadowOf(n.contentIntent).savedIntent
        assertEquals("katalogkursus://kursus/4", intent.dataString)
        assertTrue(intent.getBooleanExtra(DeepLink.EXTRA_DARI_NOTIFIKASI, false))
    }
}
