
package com.example.canlikkarakterlerv2

import android.content.Context
import android.net.Uri
import java.io.File

object CharacterRepository {

    private const val IMAGE_FILE = "selected_character"

    fun saveImage(context: Context, source: Uri): Uri? {
        return try {
            val destination = File(context.filesDir, IMAGE_FILE)

            context.contentResolver.openInputStream(source)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            Uri.fromFile(destination)
        } catch (_: Exception) {
            null
        }
    }

    fun getImage(context: Context): Uri? {
        val file = File(context.filesDir, IMAGE_FILE)
        return if (file.exists()) Uri.fromFile(file) else null
    }

    fun hasImage(context: Context): Boolean {
        return File(context.filesDir, IMAGE_FILE).exists()
    }

    fun deleteImage(context: Context): Boolean {
        val file = File(context.filesDir, IMAGE_FILE)
        return !file.exists() || file.delete()
    }
}
