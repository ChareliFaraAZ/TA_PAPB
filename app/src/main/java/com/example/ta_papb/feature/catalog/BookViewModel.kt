package com.example.ta_papb.feature.catalog

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.data.model.Book
import com.example.ta_papb.data.uploadBitmapImage
import com.example.ta_papb.data.uploadImageFromUri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookViewModel : ViewModel() {

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books

    fun loadBooks() {
        viewModelScope.launch {
            try {
                val result = SupabaseManager.postgrest
                    .from("books")
                    .select()
                    .decodeList<Book>()               // pola fetch Supabase Kotlin [web:25][web:80]
                _books.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addBook(
        context: Context,
        title: String,
        author: String,
        price: Double,
        stock: Int,
        description: String,
        coverUri: Uri?,
        coverBitmap: Bitmap?
    ) {
        viewModelScope.launch {
            try {
                val coverUrl = when {
                    coverUri != null -> SupabaseManager.uploadImageFromUri(context, coverUri)
                    coverBitmap != null -> SupabaseManager.uploadBitmapImage(coverBitmap)
                    else -> null
                }

                val book = Book(
                    title = title,
                    author = author,
                    price = price,
                    stock = stock,
                    description = description,
                    cover_url = coverUrl
                )

                SupabaseManager.postgrest
                    .from("books")
                    .insert(book)                     // insert data ke Supabase [web:25]

                loadBooks()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateBook(
        context: Context,
        existing: Book,
        title: String,
        author: String,
        price: Double,
        stock: Int,
        description: String,
        coverUri: Uri?,
        coverBitmap: Bitmap?
    ) {
        viewModelScope.launch {
            try {
                val newCoverUrl = when {
                    coverUri != null -> SupabaseManager.uploadImageFromUri(context, coverUri)
                    coverBitmap != null -> SupabaseManager.uploadBitmapImage(coverBitmap)
                    else -> existing.cover_url
                }

                SupabaseManager.postgrest
                    .from("books")
                    .update(
                        Book(
                            id = existing.id,
                            title = title,
                            author = author,
                            price = price,
                            stock = stock,
                            description = description,
                            cover_url = newCoverUrl
                        )
                    ) {
                        filter { eq("id", existing.id!!) }   // update baris sesuai id [web:87]
                    }

                loadBooks()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            try {
                SupabaseManager.postgrest
                    .from("books")
                    .delete {
                        filter { eq("id", bookId) }          // delete data by id [web:87]
                    }
                loadBooks()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
