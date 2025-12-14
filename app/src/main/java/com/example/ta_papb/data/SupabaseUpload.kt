package com.example.ta_papb.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.*

suspend fun SupabaseManager.uploadImageFromUri(context: Context, uri: Uri): String? {
    return withContext(Dispatchers.IO) {
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()

            if (bytes != null) {
                val fileName = "images/${UUID.randomUUID()}.jpg"

                // gunakan bucket yang benar, misalnya "review-images"
                val bucket = storage.from("review-images")
                bucket.upload(
                    path = fileName,
                    data = bytes,
                    upsert = true
                )

                // gunakan helper publicUrl dari client Kotlin [web:276]
                bucket.publicUrl(fileName)
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

suspend fun SupabaseManager.uploadBitmapImage(bitmap: Bitmap): String? {
    return withContext(Dispatchers.IO) {
        try {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            val data = baos.toByteArray()
            val fileName = "images/${UUID.randomUUID()}.jpg"

            val bucket = storage.from("review-images")
            bucket.upload(
                path = fileName,
                data = data,
                upsert = true
            )

            bucket.publicUrl(fileName)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
