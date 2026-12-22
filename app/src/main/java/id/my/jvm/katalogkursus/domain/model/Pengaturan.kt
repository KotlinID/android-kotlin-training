package id.my.jvm.katalogkursus.domain.model

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 06.48
 */
/** Pilihan tema aplikasi (slide 15). */
enum class Tema { SISTEM, TERANG, GELAP }

/** Urutan daftar kontak (slide 91: `nama` / `terbaru`). */
enum class UrutanKontak { NAMA, TERBARU }

/** Preferensi pengguna yang disimpan di DataStore — data kecil key-value, bukan tabel (slide 5). */
data class Pengaturan(
    val tema: Tema = Tema.SISTEM,
    val urutanKontak: UrutanKontak = UrutanKontak.NAMA,
)
