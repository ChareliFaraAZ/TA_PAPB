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
                val result = storage.from("public").upload(
                    path = fileName,
                    data = bytes,
                    upsert = true
                )

                if (result != null) {
                    // bentuk public URL manual
                    "https://utxciocyiqjxvkdpxfxd.supabase.co/storage/v1/object/public/public/$fileName"
                } else null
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

            val result = storage.from("public").upload(
                path = fileName,
                data = data,
                upsert = true
            )

            if (result != null) {
                // bentuk public URL manual
                "https://utxciocyiqjxvkdpxfxd.supabase.co/storage/v1/object/public/public/$fileName"
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
