package com.example.ta_papb.feature.wishlist

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.data.model.WishlistItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.ta_papb.data.uploadImageFromUri
import com.example.ta_papb.data.uploadBitmapImage

class WishlistViewModel : ViewModel() {

    private val _wishlist = MutableStateFlow<List<WishlistItem>>(emptyList())
    val wishlist: StateFlow<List<WishlistItem>> = _wishlist

    fun addWishlist(context: Context, bookTitle: String, note: String?, photoUri: Uri?, cameraBitmap: Bitmap?) {
        viewModelScope.launch {
            // Upload foto jika ada
            val photoUrl = when {
                photoUri != null -> SupabaseManager.uploadImageFromUri(context, photoUri)
                cameraBitmap != null -> SupabaseManager.uploadBitmapImage(cameraBitmap)
                else -> null
            }

            val item = WishlistItem(
                id = System.currentTimeMillis().toString(),
                book_title = bookTitle,
                note = note,
                photo_url = photoUrl
            )
            _wishlist.value = _wishlist.value + item

            // TODO: Simpan ke Supabase DB jika ingin persisten
        }
    }

    fun deleteWishlist(id: String) {
        _wishlist.value = _wishlist.value.filter { it.id != id }
        // TODO: Hapus dari Supabase DB jika ingin persisten
    }
}
