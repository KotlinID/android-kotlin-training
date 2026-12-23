package id.my.jvm.katalogkursus.data

import id.my.jvm.katalogkursus.data.file.KontakCsv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Created by IntelliJ IDEA.
 * Project : android-kotlin-training
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 23/12/26
 * Time: 07.18
 */
class KontakCsvTest {

    @Test
    fun `escape dan pecah bolak-balik untuk koma dan kutip`() {
        val nilai = listOf("Hendi", "0812345678", null, "Jl. Merdeka, No. \"17\"", "1", "Keluarga")
        val baris = KontakCsv.baris(nilai)
        assertEquals("Hendi,0812345678,,\"Jl. Merdeka, No. \"\"17\"\"\",1,Keluarga", baris)
        assertEquals(listOf("Hendi", "0812345678", "", "Jl. Merdeka, No. \"17\"", "1", "Keluarga"), KontakCsv.pecah(baris))
    }

    @Test
    fun `header dilewati dan baris tidak valid dihitung`() {
        val csv = """
            nama,telepon,email,alamat,favorit,grup
            Kenny,0812-3456-7801,kenny@yopmail.com,,1,Kantor
            ,081234567899,,,,
            Mawan,123,,,,
            Arafit,081234567804,bukan-email,,,

            Agil,081234567803,,"Bandung, Jawa Barat",0,
        """.trimIndent()
        val hasil = KontakCsv.baca(csv.lineSequence())
        assertEquals(3, hasil.dilewati)
        assertEquals(listOf("Kenny", "Agil"), hasil.valid.map { it.nama })
        assertEquals("081234567801", hasil.valid[0].telepon)
        assertTrue(hasil.valid[0].favorit)
        assertEquals("Kantor", hasil.valid[0].grup)
        assertEquals("Bandung, Jawa Barat", hasil.valid[1].alamat)
        assertNull(hasil.valid[1].grup)
    }
}
