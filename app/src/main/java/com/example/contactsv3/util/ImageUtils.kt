package com.example.contactsv3.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import android.widget.ImageView
import com.example.contactsv3.R
import java.io.File

object ImageUtils {

    private val cache = object : LruCache<String, Bitmap>(24) {}

    fun photosDir(context: Context): File =
        File(context.filesDir, "photos").apply { mkdirs() }

    fun newPhotoFile(context: Context, prefix: String): File =
        File(photosDir(context), "${prefix}_${System.currentTimeMillis()}.jpg")

    /** Copie une image (Uri de la galerie) dans le stockage de l'app, réduite. */
    fun importFromUri(context: Context, uri: Uri): File? {
        return try {
            val dest = newPhotoFile(context, "gal")
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { src -> dest.outputStream().use { src.copyTo(it) } }
            shrinkInPlace(dest, 1024)
            dest
        } catch (e: Exception) {
            null
        }
    }

    /** Réduit le fichier à maxSize px max (évite les OutOfMemory avec les photos caméra). */
    fun shrinkInPlace(file: File, maxSize: Int): Boolean {
        val bmp = decode(file.absolutePath, maxSize) ?: return false
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return true
    }

    private fun decode(path: String, maxSize: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxSize || bounds.outHeight / (sample * 2) >= maxSize) sample *= 2
        return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    /** Affiche la photo du contact, ou l'image par défaut si absente/illisible. */
    fun load(view: ImageView, path: String?, maxSize: Int = 256) {
        if (path == null || !File(path).exists()) {
            view.setImageResource(R.drawable.ic_person); return
        }
        val key = "$path@$maxSize@${File(path).lastModified()}"
        val bmp = cache.get(key) ?: decode(path, maxSize)?.also { cache.put(key, it) }
        if (bmp != null) view.setImageBitmap(bmp) else view.setImageResource(R.drawable.ic_person)
    }
}
