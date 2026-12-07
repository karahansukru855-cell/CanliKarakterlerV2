
package com.example.canlikkarakterlerv2

import android.content.Context
import android.net.Uri
import java.io.File

object CharacterRepository {

    private const val PREFS = "character_repository"
    private const val IMAGE_NAME = "selected_character"

    fun saveImage(context: Context, source: Uri): Uri? {
        return try {
            val mimeType = context.contentResolver.getType(source)
            val extension = when (mimeType) {
                "image/gif" -> ".gif"
                "image/webp" -> ".webp"
                "image/png" -> ".png"
                "image/jpeg" -> ".jpg"
                else -> ".img"
            }

            val destination = File(
                context.filesDir,
                IMAGE_NAME + extension
            )

            context.contentResolver.openInputStream(source)?.use { input ->
                destination.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString("image_file", destination.name)
                .putString("image_type", mimeType ?: "")
                .apply()

            Uri.fromFile(destination)

        } catch (_: Exception) {
            null
        }
    }

    fun getImage(context: Context): Uri? {
        val prefs = context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        )

        val fileName = prefs.getString("image_file", null)
            ?: return null

        val file = File(context.filesDir, fileName)

        return if (file.exists()) Uri.fromFile(file) else null
    }

    fun getMimeType(context: Context): String {
        return context.getSharedPreferences(
            PREFS,
            Context.MODE_PRIVATE
        ).getString("image_type", "") ?: ""
    }

    fun hasImage(context: Context): Boolean {
        return getImage(context) != null
    }

    fun deleteImage(context: Context): Boolean {
        val image = getImage(context)
        val deleted = image?.path?.let { File(it).delete() } ?: true

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()

        return deleted
    }
}
