package com.example.sampahku.core.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Membaca gambar pilihan pengguna (Uri dari Photo Picker), memperkecilnya,
 * lalu mengubahnya menjadi JPEG siap diunggah ke Supabase Storage.
 * Dipakai fitur foto profil dan fitur Lapor Sampah Liar.
 */
object GambarUtils {

    suspend fun bacaSebagaiJpeg(
        context: Context,
        uri: Uri,
        sisiTerpanjang: Int = 1080,
        kualitas: Int = 80
    ): ByteArray = withContext(Dispatchers.IO) {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder otomatis memutar foto sesuai orientasi kamera (EXIF)
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val skala = hitungSkala(info.size.width, info.size.height, sisiTerpanjang)
                if (skala < 1f) {
                    decoder.setTargetSize(
                        (info.size.width * skala).toInt(),
                        (info.size.height * skala).toInt()
                    )
                }
            }
        } else {
            bacaDenganBitmapFactory(context, uri, sisiTerpanjang)
        }

        ByteArrayOutputStream().use { keluaran ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, kualitas, keluaran)
            keluaran.toByteArray()
        }
    }

    private fun hitungSkala(lebar: Int, tinggi: Int, sisiTerpanjang: Int): Float =
        minOf(1f, sisiTerpanjang.toFloat() / maxOf(lebar, tinggi))

    private fun bacaDenganBitmapFactory(context: Context, uri: Uri, sisiTerpanjang: Int): Bitmap {
        val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }

        var sampleSize = 1
        while (maxOf(ukuran.outWidth, ukuran.outHeight) / (sampleSize * 2) >= sisiTerpanjang) {
            sampleSize *= 2
        }
        val opsi = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val asli = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opsi)
        } ?: error("Gambar tidak bisa dibaca")

        val skala = hitungSkala(asli.width, asli.height, sisiTerpanjang)
        return if (skala < 1f) {
            Bitmap.createScaledBitmap(asli, (asli.width * skala).toInt(), (asli.height * skala).toInt(), true)
        } else {
            asli
        }
    }
}
