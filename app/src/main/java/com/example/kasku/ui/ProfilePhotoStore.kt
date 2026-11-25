package com.example.kasku.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.File

object ProfilePhotoStore {

    private fun file(ctx: Context, uid: String) = File(ctx.filesDir, "profile_$uid.jpg")

    fun exists(ctx: Context, uid: String) = file(ctx, uid).exists()

    fun load(ctx: Context, uid: String): Bitmap? {
        val f = file(ctx, uid)
        return if (f.exists()) BitmapFactory.decodeFile(f.path) else null
    }

    fun delete(ctx: Context, uid: String) {
        file(ctx, uid).delete()
    }

    /** Menyimpan foto dari Uri (kamera/galeri): diperkecil, diputar sesuai EXIF, lalu disimpan sebagai JPEG. */
    fun save(ctx: Context, uid: String, uri: Uri): Boolean {
        return try {
            val resolver = ctx.contentResolver

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) sample *= 2

            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return false

            val degrees = resolver.openInputStream(uri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
                )) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val bmp = if (degrees != 0f) {
                Bitmap.createBitmap(
                    raw, 0, 0, raw.width, raw.height,
                    Matrix().apply { postRotate(degrees) }, true
                )
            } else raw

            file(ctx, uid).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            true
        } catch (e: Exception) {
            false
        }
    }
}